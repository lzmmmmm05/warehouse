package com.tianshi.entity;

import lombok.Data;

/** 表 dict_item：字典项 */
@Data
public class DictItem {

    private Long id;
    /** 所属字典类型编码，如 goods_unit */
    private String dictCode;
    private String itemText;
    private String itemValue;
    private Integer sort;
    /** 1 启用 0 停用 */
    private Integer status;
}