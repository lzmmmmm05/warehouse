import request from './request'

const dictApi = {
  /** 已实现：GET /api/dict/items?dictCode=goods_unit → [{itemText,itemValue}] */
  items: (dictCode) => request.get('/dict/items', { params: { dictCode } }),
  types: () => request.get('/dict/types'),
  addItem: (data) => request.post('/dict/add', data)
}

export default dictApi