import request from './request'

const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  logout: () => request.post('/auth/logout'),
  current: () => request.get('/user/current')
}

export default authApi