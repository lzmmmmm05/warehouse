import request from './request'

const inventoryApi = {
  list: (params) => request.get('/inventory/list', { params }),
  detail: (goodsId) => request.get('/inventory/detail', { params: { goodsId } }),
  logs: (params) => request.get('/inventory/logs', { params })
}

export default inventoryApi