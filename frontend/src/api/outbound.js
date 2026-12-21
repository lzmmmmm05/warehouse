import request from './request'

const outboundApi = {
  list: (params) => request.get('/outbound/list', { params }),
  get: (id) => request.get('/outbound/get', { params: { id } }),
  add: (data) => request.post('/outbound/add', data),
  update: (data) => request.post('/outbound/update', data),
  remove: (id) => request.post('/outbound/delete', { id }),
  audit: (id) => request.post('/outbound/audit', { id })
}

export default outboundApi