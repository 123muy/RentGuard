/**
 * OCR识别 API 模块
 */
import request from '@/utils/request'

export default {
  // 保存OCR识别结果
  save: (data) => request.post('/ocr', data),

  // 分页查询OCR历史
  list: (params) => request.get('/ocr', { params }),

  // 查看OCR详情
  detail: (id) => request.get(`/ocr/${id}`),

  // 删除OCR记录
  delete: (id) => request.delete(`/ocr/${id}`),
}
