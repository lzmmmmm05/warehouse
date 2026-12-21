import request from './request'

const supplierApi = {
  list: (params) => request.get('/supplier/list', { params }),
  all: () => request.get('/supplier/all'),
  get: (id) => request.get('/supplier/get', { params: { id } }),
  add: (data) => request.post('/supplier/add', data),
  update: (data) => request.post('/supplier/update', data),
  remove: (id) => request.post('/supplier/delete', { id })
}

export default supplierApi