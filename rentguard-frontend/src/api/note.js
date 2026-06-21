import request from '@/utils/request'

export default {
  list: (params) => request.get('/note', { params }),
  detail: (id) => request.get(`/note/${id}`),
  add: (data) => request.post('/note', data),
  update: (data) => request.put('/note', data),
  delete: (id) => request.delete(`/note/${id}`),
}
