import request from '@/utils/request'

export default {
  list: (params) => request.get('/house', { params }),
  detail: (id) => request.get(`/house/${id}`),
  add: (data) => request.post('/house', data),
  update: (data) => request.put('/house', data),
  delete: (id) => request.delete(`/house/${id}`),
  export: (params) => request.get('/house/export', { params, responseType: 'blob' }),
}
