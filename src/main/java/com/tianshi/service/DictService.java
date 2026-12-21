package com.tianshi.service;

import com.tianshi.entity.DictItem;
import com.tianshi.entity.DictType;

import java.util.List;

/** 数据字典（下拉框数据来源） */
public interface DictService {

    List<DictItem> listItems(String dictCode);

    List<DictType> listTypes();

    Long addType(DictType type);

    Long addItem(DictItem item);

    void updateItem(DictItem item);

    void deleteItem(Long id);
}