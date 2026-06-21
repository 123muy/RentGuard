import request from '@/utils/request'

export default {
  list: (params) => request.get('/log', { params }),
}
