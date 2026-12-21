import request from './request'

const inventoryApi = {
  list: (params) => request.get('/inventory/list', { params })
}

export default inventoryApi
