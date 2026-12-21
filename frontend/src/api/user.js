import request from './request'

const userApi = {
  list: (params) => request.get('/user/list', { params }),
  get: (id) => request.get('/user/get', { params: { id } }),
  // 以下接口后端待实现（公共层模板见 docs/组员接入指南.md §2）
  add: (data) => request.post('/user/add', data),
  update: (data) => request.post('/user/update', data),
  remove: (id) => request.post('/user/delete', { id }),
  resetPwd: (id, password) => request.post('/user/resetPwd', { id, password }),
  assignRole: (id, roleIds) => request.post('/user/role', { id, roleIds })
}

export default userApi