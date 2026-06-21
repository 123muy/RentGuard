import request from '@/utils/request'

export default {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  logout: () => request.post('/auth/logout'),
  getCurrentUser: () => request.get('/auth/me'),
  changePassword: (data) => request.put('/auth/password', data),
}
