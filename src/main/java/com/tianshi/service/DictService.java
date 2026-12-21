package com.tianshi.service;

import com.tianshi.entity.DictItem;

import java.util.List;

/** 数据字典（下拉框数据来源） */
public interface DictService {

    List<DictItem> listItems(String dictCode);
}