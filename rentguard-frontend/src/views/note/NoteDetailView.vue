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
          v-for="(img, i) in imageList" :key="i"
          :src="imageSafeUrls[i]"
          :preview-src-list="imageSafeUrls"
          fit="cover"
          style="width:180px;height:130px;border-radius:6px;margin:0 8px 8px 0;cursor:pointer"
          @error="onImageError(i)"
        >
          <template #error>
            <div class="image-error-slot">
              <el-icon :size="28"><PictureFilled /></el-icon>
              <span>加载失败</span>
            </div>
          </template>
        </el-image>
      </div>

      <!-- 附件列表 -->
      <div v-if="attachmentList.length > 0" class="attachment-section">
        <h4>附件</h4>
        <div v-for="(att, i) in attachmentList" :key="i" class="attachment-item">
          <el-icon><Document /></el-icon>
          <span v-if="canPreview(att)" class="att-link" @click="openPreviewDialog(att)">{{ att.name || '附件'+(i+1) }}</span>
          <span v-else style="color:#909399;cursor:default">{{ att.name || '附件'+(i+1) }}（暂不支持预览，前往文件中心下载）</span>
        </div>
      </div>

      <!-- 富文本内容 -->
      <div class="note-content" v-html="note.content || '<p style=color:#c0c4cc>暂无内容</p>'"></div>

      <div class="action-bar">
        <el-button type="primary" @click="$router.push('/note/add?id=' + safeEncode(String(note.id)))">编辑</el-button>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </el-card>

    <!-- 附件内联预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      :title="previewTitle"
      width="80%"
      top="3vh"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;padding-right:40px">
          <span style="font-weight:600">{{ previewTitle }}</span>
          <el-button type="primary" size="small" :icon="Download" @click="handleDownload">下载文件</el-button>
        </div>
      </template>

      <div class="preview-body" v-loading="previewLoading">
        <div v-if="previewType === 'image'" style="text-align:center">
          <el-image
            :src="previewUrl"
            fit="contain"
            style="max-height:70vh"
            :preview-src-list="[previewUrl]"
          >
            <template #error>
              <div class="image-error-slot">
                <el-icon :size="40"><PictureFilled /></el-icon>
                <span>预览失败</span>
              </div>
            </template>
          </el-image>
        </div>

        <iframe
          v-else-if="previewType === 'pdf'"
          :src="previewUrl"
          style="width:100%;height:75vh;border:none;border-radius:6px"
        />

        <div v-else-if="previewType === 'office'" style="text-align:center;padding:40px">
          <el-icon :size="60" color="#909399"><Document /></el-icon>
          <p style="margin:16px 0;color:#606266;font-size:15px">该文档格式暂不支持在线预览</p>
          <p style="color:#909399;font-size:13px;margin-bottom:20px">请点击右上角「下载文件」按钮下载后查看</p>
          <el-button type="primary" :icon="Download" @click="handleDownload">下载文件</el-button>
        </div>

        <div v-else style="text-align:center;padding:40px">
          <p style="color:#909399">暂不支持预览此文件类型</p>
          <el-button type="primary" :icon="Download" @click="handleDownload" style="margin-top:16px">下载文件</el-button>
        </div>
      </div>

      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document, Download, PictureFilled } from '@element-plus/icons-vue'
import noteApi from '@/api/note'
import fileApi from '@/api/file'
import { formatDateTime } from '@/utils/format'
import { safeEncodeURI, safeEncode } from '@/utils/safeUrl'

const route = useRoute()
const loading = ref(false)
const note = ref({})
// 签名URL缓存（reactive 对象，更新时触发 computed 重算）
const signedUrlCache = reactive({})

// 预览弹窗状态
const previewVisible = ref(false)
const previewLoading = ref(false)
const previewTitle = ref('')
const previewUrl = ref('')
const previewType = ref('')
const previewFileId = ref(null)

// 解析图片列表：兼容字符串URL 和 {id,url} 对象两种格式
const imageList = computed(() => {
  if (!note.value.images) return []
  try {
    const raw = typeof note.value.images === 'string' ? JSON.parse(note.value.images) : note.value.images
    return raw.map(item => typeof item === 'string' ? { url: item } : item)
  } catch { return [] }
})

/**
 * 核心修复：所有图片URL由 reactive computed 统一驱动
 * signedUrlCache 更新 → imageSafeUrls 自动重算 → el-image :src 响应式刷新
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
  try { return typeof note.value.attachments === 'string' ? JSON.parse(note.value.attachments) : note.value.attachments } catch { return [] }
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

function canPreview(att) {
  if (!att || !att.name) return false
  const ext = att.name.split('.').pop().toLowerCase()
  return ['jpg', 'jpeg', 'png', 'pdf', 'doc', 'docx'].includes(ext)
}

function getPreviewType(att) {
  if (!att || !att.name) return ''
  const ext = att.name.split('.').pop().toLowerCase()
  if (['jpg', 'jpeg', 'png'].includes(ext)) return 'image'
  if (ext === 'pdf') return 'pdf'
  if (['doc', 'docx'].includes(ext)) return 'office'
  return ''
}

async function openPreviewDialog(att) {
  previewTitle.value = att.name || '文件预览'
  previewType.value = getPreviewType(att)
  previewFileId.value = att.id || null
  previewVisible.value = true
  previewLoading.value = true

  try {
    if (att.id) {
      const res = await fileApi.signedUrl(att.id)
      previewUrl.value = res.data || res || ''
    } else if (att.url && isAbsoluteUrl(att.url)) {
      previewUrl.value = att.url
    } else {
      previewUrl.value = ''
      ElMessage.warning('无法获取预览链接')
    }
  } catch (e) {
    previewUrl.value = ''
    ElMessage.warning('获取预览链接失败')
  } finally {
    previewLoading.value = false
  }
}

async function handleDownload() {
  if (!previewFileId.value) {
    ElMessage.warning('无法下载该文件')
    return
  }
  try {
    const blob = await fileApi.download(previewFileId.value)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = previewTitle.value || 'download'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('下载失败')
  }
}
</script>

<style scoped>
.note-detail { max-width: 800px; margin: 0 auto; }
.image-section { margin-bottom: 16px; display: flex; flex-wrap: wrap; }
.attachment-section { margin-bottom: 16px; padding: 12px; background: #f5f7fa; border-radius: 6px; }
.attachment-section h4 { margin-bottom: 8px; font-size: 13px; color: #606266; }
.attachment-item { display: flex; align-items: center; gap: 6px; padding: 4px 0; font-size: 13px; }
.att-link { color: #409EFF; cursor: pointer; text-decoration: underline; }
.att-link:hover { color: #66b1ff; }
.note-content { padding: 16px 0; line-height: 1.8; color: #303133; }
.note-content :deep(img) { max-width: 100%; border-radius: 6px; }
.action-bar { margin-top: 20px; padding-top: 16px; border-top: 1px solid #ebeef5; }
.preview-body { min-height: 200px; }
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
