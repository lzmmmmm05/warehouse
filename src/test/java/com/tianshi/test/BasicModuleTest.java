package com.tianshi.test;

import com.tianshi.common.BizException;
import com.tianshi.common.PageResult;
import com.tianshi.entity.Category;
import com.tianshi.entity.Goods;
import com.tianshi.entity.Supplier;
import com.tianshi.entity.vo.CategoryNode;
import com.tianshi.service.CategoryService;
import com.tianshi.service.GoodsService;
import com.tianshi.service.SupplierService;
import com.tianshi.service.impl.CategoryServiceImpl;
import com.tianshi.service.impl.GoodsServiceImpl;
import com.tianshi.service.impl.SupplierServiceImpl;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 基础资料模块（朱栗坤）测试：分类 / 供应商 / 商品 的增删改查、动态查询与引用检查。
 * 测试数据编码带时间戳后缀，执行完会删除自己创建的数据，可重复运行。
 */
public class BasicModuleTest {

    private final CategoryService categoryService = new CategoryServiceImpl();
    private final SupplierService supplierService = new SupplierServiceImpl();
    private final GoodsService goodsService = new GoodsServiceImpl();

    private String suffix() {
        return String.valueOf(System.currentTimeMillis() % 1000000);
    }

    @Test
    public void categoryCrudAndTree() {
        String s = suffix();
        Category parent = new Category();
        parent.setCategoryCode("T-CAT-P" + s);
        parent.setCategoryName("测试父分类" + s);
        Long parentId = categoryService.add(parent);
        assertNotNull(parentId);

        Category child = new Category();
        child.setCategoryCode("T-CAT-C" + s);
        child.setCategoryName("测试子分类" + s);
        child.setParentId(parentId);
        Long childId = categoryService.add(child);

        // 树：父节点下能找到子节点
        List<CategoryNode> tree = categoryService.tree();
        CategoryNode parentNode = tree.stream()
                .filter(n -> n.getId().equals(parentId)).findFirst().orElse(null);
        assertNotNull(parentNode);
        assertTrue(parentNode.getChildren().stream().anyMatch(n -> n.getId().equals(childId)));

        // 查询 + 修改
        PageResult<Category> page = categoryService.page("测试父分类" + s, 1, 10);
        assertEquals(1, page.getTotal());
        Category update = new Category();
        update.setId(childId);
        update.setCategoryName("测试子分类改" + s);
        update.setSort(20);
        categoryService.update(update);
        assertEquals("测试子分类改" + s, categoryService.getById(childId).getCategoryName());

        // 编码重复
        Category dup = new Category();
        dup.setCategoryCode("T-CAT-C" + s);
        dup.setCategoryName("重复编码");
        try {
            categoryService.add(dup);
            fail("重复编码应抛出异常");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("已存在"));
        }

        // 有子分类不能删
        try {
            categoryService.delete(parentId);
            fail("有子分类应抛出异常");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("子分类"));
        }

        // 先删子分类，再删父分类
        categoryService.delete(childId);
        categoryService.delete(parentId);
        try {
            categoryService.getById(parentId);
            fail("删除后应查不到");
        } catch (BizException e) {
            assertEquals(404, e.getCode());
        }
    }

    @Test
    public void supplierCrudAndGoodsReference() {
        String s = suffix();
        Supplier supplier = new Supplier();
        supplier.setSupplierCode("T-SUP" + s);
        supplier.setSupplierName("测试供应商" + s);
        supplier.setContactName("张三");
        supplier.setPhone("13800000000");
        supplier.setSupplierType("2");
        Long supplierId = supplierService.add(supplier);
        assertNotNull(supplierId);

        // 列表 + 关键字
        PageResult<Supplier> page = supplierService.page("测试供应商" + s, 1, 10);
        assertEquals(1, page.getTotal());
        assertNotNull(supplierService.getById(supplierId));

        // 编码重复
        Supplier dup = new Supplier();
        dup.setSupplierCode("T-SUP" + s);
        dup.setSupplierName("重复供应商");
        try {
            supplierService.add(dup);
            fail("重复编码应抛出异常");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("已存在"));
        }

        // 修改（编码不允许修改）
        Supplier update = new Supplier();
        update.setId(supplierId);
        update.setSupplierName("测试供应商改" + s);
        update.setContactName("李四");
        supplierService.update(update);
        Supplier loaded = supplierService.getById(supplierId);
        assertEquals("测试供应商改" + s, loaded.getSupplierName());
        assertEquals("李四", loaded.getContactName());
        assertEquals("T-SUP" + s, loaded.getSupplierCode());

        // 造一个使用它的商品，验证有商品时不能删供应商
        Category category = new Category();
        category.setCategoryCode("T-CAT-S" + s);
        category.setCategoryName("测试分类" + s);
        Long categoryId = categoryService.add(category);

        Goods goods = new Goods();
        goods.setGoodsNo("T-G-S" + s);
        goods.setGoodsName("测试商品" + s);
        goods.setCategoryId(categoryId);
        goods.setSupplierId(supplierId);
        goods.setUnit("1");
        goods.setUnitPrice(new BigDecimal("10.00"));
        goods.setSafetyQty(new BigDecimal("2.00"));
        Long goodsId = goodsService.add(goods);
        try {
            supplierService.delete(supplierId);
            fail("有商品引用时不能删供应商");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("商品"));
        }
        try {
            categoryService.delete(categoryId);
            fail("有商品引用时不能删分类");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("商品"));
        }

        // 清理：商品 → 分类 → 供应商
        goodsService.delete(goodsId);
        categoryService.delete(categoryId);
        supplierService.delete(supplierId);
        assertEquals(0, supplierService.page("测试供应商改" + s, 1, 10).getTotal());
    }

    @Test
    public void goodsCrudAndDynamicSearch() {
        String s = suffix();
        Category category = new Category();
        category.setCategoryCode("T-CAT-G" + s);
        category.setCategoryName("商品测试分类" + s);
        Long categoryId = categoryService.add(category);

        Supplier supplier = new Supplier();
        supplier.setSupplierCode("T-SUP-G" + s);
        supplier.setSupplierName("商品测试供应商" + s);
        Long supplierId = supplierService.add(supplier);

        Goods goods = new Goods();
        goods.setGoodsNo("T-GOODS" + s);
        goods.setGoodsName("动态查询测试商品" + s);
        goods.setCategoryId(categoryId);
        goods.setSupplierId(supplierId);
        goods.setSpec("规格 A");
        goods.setUnit("2");
        goods.setUnitPrice(new BigDecimal("59.90"));
        goods.setSafetyQty(new BigDecimal("5.00"));
        goods.setImageUrl("/upload/goods/test.png");
        goods.setRemark("单元测试");
        Long goodsId = goodsService.add(goods);
        assertNotNull(goodsId);

        Goods loaded = goodsService.getById(goodsId);
        assertEquals("59.90", loaded.getUnitPrice().toPlainString());
        assertEquals("/upload/goods/test.png", loaded.getImageUrl());
        assertEquals(categoryId, loaded.getCategoryId());

        // 动态查询：关键字 / 分类 / 供应商 / 条件组合
        assertTrue(goodsService.page("动态查询测试商品" + s, null, null, null, 1, 10)
                .getList().stream().anyMatch(g -> g.getId().equals(goodsId)));
        assertTrue(goodsService.page(null, categoryId, supplierId, null, 1, 10)
                .getList().stream().anyMatch(g -> g.getId().equals(goodsId)));
        assertEquals(0, goodsService.page(null, categoryId, supplierId, 0, 1, 10).getTotal());

        // 编号重复
        Goods dup = new Goods();
        dup.setGoodsNo("T-GOODS" + s);
        dup.setGoodsName("重复编号");
        try {
            goodsService.add(dup);
            fail("重复编号应抛出异常");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("已存在"));
        }

        // 修改单价、图片
        Goods update = new Goods();
        update.setId(goodsId);
        update.setUnitPrice(new BigDecimal("99.00"));
        update.setImageUrl("/upload/goods/new.png");
        update.setGoodsName("动态查询测试商品改" + s);
        goodsService.update(update);
        Goods after = goodsService.getById(goodsId);
        assertEquals("99.00", after.getUnitPrice().toPlainString());
        assertEquals("/upload/goods/new.png", after.getImageUrl());
        assertEquals("动态查询测试商品改" + s, after.getGoodsName());

        // 单价不能为负
        Goods bad = new Goods();
        bad.setId(goodsId);
        bad.setUnitPrice(new BigDecimal("-1"));
        try {
            goodsService.update(bad);
            fail("负单价应抛出异常");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("负数"));
        }

        // 清理
        goodsService.delete(goodsId);
        supplierService.delete(supplierId);
        categoryService.delete(categoryId);
    }
}
