package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.CategoryDao;
import com.tianshi.entity.Category;
import com.tianshi.entity.vo.CategoryNode;
import com.tianshi.service.CategoryService;
import com.tianshi.util.MybatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 商品分类：增删改查 + 分类树 + 删除前引用检查 */
public class CategoryServiceImpl implements CategoryService {

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public PageResult<Category> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            CategoryDao dao = session.getMapper(CategoryDao.class);
            long total = dao.countByKeyword(kw);
            List<Category> list = total == 0 ? java.util.Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }

    @Override
    public List<CategoryNode> tree() {
        try (SqlSession session = MybatisUtil.getSession()) {
            List<Category> all = session.getMapper(CategoryDao.class).selectAll();
            Map<Long, CategoryNode> map = new LinkedHashMap<>();
            for (Category c : all) {
                map.put(c.getId(), toNode(c));
            }
            List<CategoryNode> roots = new ArrayList<>();
            for (CategoryNode node : map.values()) {
                Long pid = node.getParentId();
                CategoryNode parent = pid == null ? null : map.get(pid);
                if (pid == null || pid == 0L || parent == null) {
                    roots.add(node);
                } else {
                    parent.getChildren().add(node);
                }
            }
            return roots;
        }
    }

    @Override
    public List<Category> listAll() {
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(CategoryDao.class).selectAll();
        }
    }

    @Override
    public Category getById(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            Category category = session.getMapper(CategoryDao.class).selectById(id);
            if (category == null) {
                throw new BizException(Code.NOT_FOUND, "分类不存在");
            }
            return category;
        }
    }

    @Override
    public Long add(Category category) {
        if (category == null || isBlank(category.getCategoryCode())) {
            throw new BizException(Code.BAD_REQUEST, "分类编码不能为空");
        }
        if (isBlank(category.getCategoryName())) {
            throw new BizException(Code.BAD_REQUEST, "分类名称不能为空");
        }
        category.setCategoryCode(category.getCategoryCode().trim());
        category.setCategoryName(category.getCategoryName().trim());
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSort() == null) {
            category.setSort(10);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            CategoryDao dao = session.getMapper(CategoryDao.class);
            if (dao.countByCode(category.getCategoryCode(), null) > 0) {
                throw new BizException(Code.BAD_REQUEST, "分类编码已存在：" + category.getCategoryCode());
            }
            checkParent(dao, null, category.getParentId());
            Date now = new Date();
            category.setCreateTime(now);
            category.setUpdateTime(now);
            dao.insert(category);
            session.commit();
            return category.getId();
        }
    }

    @Override
    public void update(Category category) {
        if (category == null || category.getId() == null) {
            throw new BizException(Code.BAD_REQUEST, "缺少分类 id");
        }
        if (category.getCategoryCode() != null) {
            if (isBlank(category.getCategoryCode())) {
                throw new BizException(Code.BAD_REQUEST, "分类编码不能为空");
            }
            category.setCategoryCode(category.getCategoryCode().trim());
        }
        if (category.getCategoryName() != null) {
            if (isBlank(category.getCategoryName())) {
                throw new BizException(Code.BAD_REQUEST, "分类名称不能为空");
            }
            category.setCategoryName(category.getCategoryName().trim());
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            CategoryDao dao = session.getMapper(CategoryDao.class);
            Category old = dao.selectById(category.getId());
            if (old == null) {
                throw new BizException(Code.NOT_FOUND, "分类不存在");
            }
            if (category.getCategoryCode() != null
                    && dao.countByCode(category.getCategoryCode(), category.getId()) > 0) {
                throw new BizException(Code.BAD_REQUEST, "分类编码已存在：" + category.getCategoryCode());
            }
            if (category.getParentId() != null) {
                checkParent(dao, category.getId(), category.getParentId());
            }
            category.setUpdateTime(new Date());
            dao.updateById(category);
            session.commit();
        }
    }

    @Override
    public void delete(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            CategoryDao dao = session.getMapper(CategoryDao.class);
            if (dao.selectById(id) == null) {
                throw new BizException(Code.NOT_FOUND, "分类不存在");
            }
            if (dao.countChildren(id) > 0) {
                throw new BizException(Code.BAD_REQUEST, "该分类下还有子分类，不能删除");
            }
            if (dao.countGoods(id) > 0) {
                throw new BizException(Code.BAD_REQUEST, "该分类下还有商品，不能删除");
            }
            dao.deleteById(id);
            session.commit();
        }
    }

    /** 上级分类校验：存在、不是自己、不是自己的子孙（防止树成环） */
    private void checkParent(CategoryDao dao, Long selfId, Long parentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (parentId.equals(selfId)) {
            throw new BizException(Code.BAD_REQUEST, "上级分类不能是自己");
        }
        Category parent = dao.selectById(parentId);
        if (parent == null) {
            throw new BizException(Code.BAD_REQUEST, "上级分类不存在");
        }
        Set<Long> visited = new HashSet<>();
        Long cursor = parent.getParentId();
        while (cursor != null && cursor != 0L && visited.add(cursor)) {
            if (cursor.equals(selfId)) {
                throw new BizException(Code.BAD_REQUEST, "不能把分类移动到自己的子分类下");
            }
            Category c = dao.selectById(cursor);
            if (c == null) {
                break;
            }
            cursor = c.getParentId();
        }
    }

    private CategoryNode toNode(Category c) {
        CategoryNode node = new CategoryNode();
        node.setId(c.getId());
        node.setCategoryCode(c.getCategoryCode());
        node.setCategoryName(c.getCategoryName());
        node.setParentId(c.getParentId());
        node.setSort(c.getSort());
        node.setStatus(c.getStatus());
        node.setRemark(c.getRemark());
        node.setCreateTime(c.getCreateTime());
        node.setUpdateTime(c.getUpdateTime());
        return node;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
