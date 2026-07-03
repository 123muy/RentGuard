<template>
  <div class="note-detail" v-loading="loading">
    <el-card v-if="note.id" shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span style="font-size:16px;font-weight:600">{{ note.title }}</span>
          <span style="color:#909399;font-size:13px">{{ formatDateTime(note.createTime) }}</span>
        </div>
      </template>

      <!-- 图片展示 -->
      <div v-if="imageList.length > 0" class="image-section">
        <el-image 
          v-for="(img, i) in imageList" 
          :key="i" 
          :src="imageSafeUrls[i]" 
          :preview-src-list="imageSafeUrls"
          fit="cover" 
          style="width:180px;height:130px;border-radius:6px;margin:0 8px 8px 0;cursor:pointer"
          @error="onImageError(i)"
        >
          <template #error>
            <div class="image-error-slot">
              <el-icon :size="28">
                <PictureFilled />
              </el-icon>
              <span>加载失败</span>
            </div>
          </template>
        </el-image>
      </div>

      <!-- 附件列表：点击直接下载 -->
      <div v-if="attachmentList.length > 0" class="attachment-section">
        <h4>附件</h4>
        <div v-for="(att, i) in attachmentList" :key="i" class="attachment-item">
          <el-icon>
            <Document />
          </el-icon>
          <span class="att-link" @click="handleDownloadAttachment(att)">
            {{ att.name || '附件' + (i + 1) }}
          </span>
        </div>
      </div>

      <!-- 富文本内容 -->
      <div class="note-content" v-html="note.content || '<p style=color:#c0c4cc>暂无内容</p>'"></div>

      <div class="action-bar">
        <el-button type="primary" @click="$router.push('/note/add?id=' + safeEncode(String(note.id)))">编辑</el-button>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document, PictureFilled } from '@element-plus/icons-vue'
import noteApi from '@/api/note'
import fileApi from '@/api/file'
import { formatDateTime } from '@/utils/format'
import { safeEncodeURI, safeEncode } from '@/utils/safeUrl'

const route = useRoute()
const loading = ref(false)
const note = ref({})
// 签名URL缓存（reactive 对象，更新时触发 computed 重算）
const signedUrlCache = reactive({})

// 解析图片列表：兼容字符串URL 和 {id,url} 对象两种格式
const imageList = computed(() => {
  if (!note.value.images) return []
  try {
    const raw = typeof note.value.images === 'string' ? JSON.parse(note.value.images) : note.value.images
    return raw.map(item => typeof item === 'string' ? { url: item } : item)
  } catch { return [] }
})

/**
 * 图片签名URL计算属性
 */
const imageSafeUrls = computed(() => {
  return imageList.value.map(img => {
    // 优先使用缓存的签名URL
    const key = getImgKey(img)
    if (signedUrlCache[key]) return signedUrlCache[key]
    // 异步触发签名URL加载（不阻塞渲染）
    if (img.id) {
      fileApi.signedUrl(img.id)
        .then(res => { signedUrlCache[key] = res.data || '' })
        .catch(() => { /* 静默降级 */ })
    }
    // 兜底：原始URL编码后返回
    return img.url || ''
  })
})

const attachmentList = computed(() => {
  if (!note.value.attachments) return []
  try { 
    return typeof note.value.attachments === 'string' ? JSON.parse(note.value.attachments) : note.value.attachments 
  } catch { 
    return [] 
  }
})

function isAbsoluteUrl(url) {
  if (!url) return false
  return url.startsWith('http://') || url.startsWith('https://') || url.startsWith('blob:') || url.startsWith('data:')
}

function getImgKey(img) {
  return img.id ? 'id_' + img.id : 'url_' + (img.url || '')
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await noteApi.detail(route.params.id)
    note.value = res.data
    // 预加载所有图片签名URL
    loadImageSignedUrls()
  } catch (e) {
    /* 静默处理 */
  } finally {
    loading.value = false
  }
})

// 批量加载图片签名URL，写入 reactive cache 触发 imageSafeUrls 重算
async function loadImageSignedUrls() {
  for (const img of imageList.value) {
    if (!img.id) continue
    const key = getImgKey(img)
    try {
      const res = await fileApi.signedUrl(img.id)
      signedUrlCache[key] = res.data || ''
    } catch (e) {
      // 签名URL获取失败：保留原始URL兜底
      if (!signedUrlCache[key]) {
        signedUrlCache[key] = img.url || ''
      }
    }
  }
}

// el-image error 回调：标记失败图片
function onImageError(index) {
  console.warn('[NoteDetail] 图片加载失败 index=' + index)
}

/**
 * 点击附件直接下载
 * @param {Object} att 附件对象
 */
async function handleDownloadAttachment(att) {
  if (!att.id) {
    ElMessage.warning('该附件无文件ID，无法下载')
    return
  }
  try {
    // 请求文件二进制流
    const blob = await fileApi.download(att.id)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = att.name || '附件'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载已开始')
  } catch (e) {
    ElMessage.error('附件下载失败，请稍后重试')
  }
}
</script>

<style scoped>
.note-detail {
  max-width: 800px;
  margin: 0 auto;
}

.image-section {
  margin-bottom: 16px;
  display: flex;
  flex-wrap: wrap;
}

.attachment-section {
  margin-bottom: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.attachment-section h4 {
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 0;
  font-size: 13px;
}

.att-link {
  color: #409EFF;
  cursor: pointer;
  text-decoration: underline;
}

.att-link:hover {
  color: #66b1ff;
}

.note-content {
  padding: 16px 0;
  line-height: 1.8;
  color: #303133;
}

.note-content :deep(img) {
  max-width: 100%;
  border-radius: 6px;
}

.action-bar {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.image-error-slot {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 12px;
  gap: 4px;
}
</style>