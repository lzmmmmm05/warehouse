import request from './request'

const categoryApi = {
  list: (params) => request.get('/category/list', { params }),
  tree: () => request.get('/category/tree'),
  get: (id) => request.get('/category/get', { params: { id } }),
  add: (data) => request.post('/category/add', data),
  update: (data) => request.post('/category/update', data),
  remove: (id) => request.post('/category/delete', { id })
}

export default categoryApi