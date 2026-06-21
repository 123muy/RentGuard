import request from '@/utils/request'

export default {
  upload: (formData, onProgress) => request.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: onProgress,
    timeout: 60000
  }),
  list: (params) => request.get('/file', { params }),
  download: (id) => request.get(`/file/download/${id}`, { responseType: 'blob' }),
  delete: (id) => request.delete(`/file/${id}`),
  // 签名预览URL（免登，直接返回MinIO临时签名URL）
  signedUrl: (id) => request.get(`/file/signed-url/${id}`),
  previewUrl: (id) => request.get(`/file/preview/${id}`),
  progress: (uploadId) => request.get(`/file/progress/${uploadId}`),
}
