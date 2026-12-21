import request from './request'

const roleApi = {
  list: (params) => request.get('/role/list', { params }),
  all: () => request.get('/role/all'),
  add: (data) => request.post('/role/add', data),
  update: (data) => request.post('/role/update', data),
  remove: (id) => request.post('/role/delete', { id }),
  auth: (roleId, menuIds) => request.post('/role/auth', { roleId, menuIds })
}

export default roleApi