import request from './request'

const logApi = {
  list: (params) => request.get('/log/list', { params }),
  remove: (id) => request.post('/log/delete', { id })
}

export default logApi