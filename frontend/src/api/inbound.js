import request from './request'

const inboundApi = {
  list: (params) => request.get('/inbound/list', { params }),
  get: (id) => request.get('/inbound/get', { params: { id } }),
  add: (data) => request.post('/inbound/add', data),
  update: (data) => request.post('/inbound/update', data),
  remove: (id) => request.post('/inbound/delete', { id }),
  audit: (id) => request.post('/inbound/audit', { id })
}

export default inboundApi