package com.tianshi.entity.vo;

import com.tianshi.entity.Category;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类树节点：GET /api/category/tree 返回。
 * 前端页面当前用 list 自行建树，这个接口留给菜单/下拉树复用。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CategoryNode extends Category {

    private static final long serialVersionUID = 1L;

    private List<CategoryNode> children = new ArrayList<>();
}
