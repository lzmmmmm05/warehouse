import request from './request'

const dictApi = {
  /** 已实现：GET /api/dict/items?dictCode=goods_unit → [{itemText,itemValue}] */
  items: (dictCode) => request.get('/dict/items', { params: { dictCode } }),
  /** 字典类型列表（未实现时前端用内置常量兜底） */
  types: () => request.get('/dict/types'),
  addType: (data) => request.post('/dict/addType', data),
  addItem: (data) => request.post('/dict/add', data),
  removeItem: (id) => request.post('/dict/delete', { id })
}

export default dictApi