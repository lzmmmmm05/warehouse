package com.tianshi.entity;

import lombok.Data;

/** 表 dict_type：字典类型 */
@Data
public class DictType {

    private Long id;
    private String dictName;
    /** 如 goods_unit */
    private String dictCode;
    private String remark;
}