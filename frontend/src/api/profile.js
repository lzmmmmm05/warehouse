import request from './request'

const profileApi = {
  info: () => request.get('/profile/info'),
  update: (data) => request.post('/profile/update', data),
  password: (data) => request.post('/profile/password', data)
}

export default profileApi