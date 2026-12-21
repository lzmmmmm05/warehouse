import request from './request'

const menuApi = {
  tree: () => request.get('/menu/tree'),
  list: (params) => request.get('/menu/list', { params }),
  add: (data) => request.post('/menu/add', data),
  update: (data) => request.post('/menu/update', data),
  remove: (id) => request.post('/menu/delete', { id })
}

export default menuApi