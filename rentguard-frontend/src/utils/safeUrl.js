/**
 * 安全URL编码工具
 * 防止 Vite dev server decodeURI 因特殊字符/中文抛出 URI malformed 错误
 */

/**
 * 安全 encodeURIComponent：对 URL 路径片段编码，捕获解码异常返回空串
 * @param {string} str 原始字符串
 * @returns {string} 编码后字符串，异常时返回空串
 */
export function safeEncode(str) {
  if (!str) return ''
  try {
    return encodeURIComponent(String(str))
  } catch (e) {
    console.warn('[safeUrl] encodeURIComponent failed:', e.message, 'input:', str)
    return ''
  }
}

/**
 * 安全 encodeURI：编码完整URL保留协议/域名结构，捕获异常返回原始值
 * 重要：如果URL已包含百分号编码（如 MinIO 预签名 URL 中的 %2F、%3A），
 * 直接返回原始URL，避免 encodeURI 将 % 二次编码为 %25 导致签名失效
 * @param {string} url 完整URL或路径
 * @returns {string} 编码后URL，异常时返回原始值
 */
export function safeEncodeURI(url) {
  if (!url) return ''
  try {
    // 如果 URL 已包含百分号编码（如 MinIO 预签名 URL 中的 %2F），
    // 直接返回；避免 encodeURI 将 % 二次编码为 %25 导致签名失效
    if (/%[0-9A-Fa-f]{2}/.test(url)) {
      return url
    }
    return encodeURI(url)
  } catch (e) {
    console.warn('[safeUrl] encodeURI failed:', e.message, 'input:', url)
    return url
  }
}

/**
 * 安全拼接文件预览URL：对路径片段分段编码后拼接
 * @param {string} baseUrl 基础URL（如 import.meta.env.VITE_API_BASE_URL）
 * @param {string} path 文件路径或ID
 * @returns {string} 完整安全URL
 */
export function safeFileUrl(baseUrl, path) {
  if (!path) return ''
  // 按 / 分割路径，逐段编码
  const segments = String(path).split('/')
  const encoded = segments.map(seg => safeEncode(seg)).join('/')
  const full = baseUrl + '/' + encoded
  return safeEncodeURI(full)
}

/**
 * 安全构建带查询参数的URL
 * @param {string} base 基础路径
 * @param {object} params 查询参数对象
 * @returns {string} 完整编码URL
 */
export function safeQueryUrl(base, params) {
  if (!params || Object.keys(params).length === 0) return base
  const query = Object.entries(params)
    .filter(([, v]) => v !== undefined && v !== null && v !== '')
    .map(([k, v]) => safeEncode(k) + '=' + safeEncode(v))
    .join('&')
  return query ? base + '?' + query : base
}

/**
 * 安全 decodeURI：带异常捕获，失败返回原始字符串
 * @param {string} str 待解码字符串
 * @returns {string} 解码后字符串，异常时返回原始值
 */
export function safeDecodeURI(str) {
  if (!str) return ''
  try {
    return decodeURIComponent(str)
  } catch (e) {
    console.warn('[safeUrl] decodeURIComponent failed:', e.message)
    return str
  }
}

/**
 * 检查URL是否已是完整HTTP(S)链接，是则直接返回，否则按路径处理
 * @param {string} url 待检查URL
 * @returns {boolean}
 */
export function isAbsoluteUrl(url) {
  if (!url) return false
  return /^(https?:\/\/|blob:|data:)/i.test(url)
}

export default {
  safeEncode,
  safeEncodeURI,
  safeFileUrl,
  safeQueryUrl,
  safeDecodeURI,
  isAbsoluteUrl
}
