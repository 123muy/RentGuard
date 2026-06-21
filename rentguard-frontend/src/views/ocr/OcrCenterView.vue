<template>
  <div class="ocr-center">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title">OCR 识别中心</span>
          <span class="subtitle">上传房源截图，自动识别地址、电话、租金信息</span>
        </div>
      </template>

      <div class="upload-section">
        <el-upload
          class="upload-area"
          drag
          :auto-upload="false"
          :show-file-list="false"
          :on-change="handleFileChange"
          accept="image/*"
        >
          <div v-if="!previewUrl" class="upload-placeholder">
            <el-icon :size="60" color="#409EFF"><UploadFilled /></el-icon>
            <div class="upload-text">将房源截图拖拽到此处，或点击上传</div>
            <div class="upload-tip">支持 JPG、PNG 格式，建议清晰截图，图片将自动同步到云端</div>
          </div>
          <img v-else :src="safeEncodeURI(previewUrl)" class="preview-image" />
        </el-upload>

        <div class="upload-actions">
          <el-button type="primary" :icon="Search" :loading="recognizing" :disabled="!selectedFile" @click="startRecognize">
            {{ recognizing ? '正在识别...' : '开始识别' }}
          </el-button>
          <el-button :icon="Upload" :loading="uploading" :disabled="!selectedFile" @click="uploadToCloud">
            {{ uploading ? '上传中...' : '上传到云端' }}
          </el-button>
          <el-button :disabled="!selectedFile" @click="clearImage">清除图片</el-button>
        </div>
        <div v-if="minioPath" style="margin-top:8px;color:#67C23A;font-size:13px">
          ✅ 已上传到云端：{{ minioPath }}
        </div>
      </div>
    </el-card>

    <el-card v-if="recognizing" shadow="never" class="progress-card">
      <template #header>识别进度</template>
      <el-progress :percentage="progressPercent" :status="progressStatus" :stroke-width="20">
        <template #default="{ percentage }">
          <span class="progress-text">{{ progressMessage }} ({{ percentage }}%)</span>
        </template>
      </el-progress>
    </el-card>

    <el-card v-if="showResult" shadow="never" class="result-card">
      <template #header>
        <div class="card-header">
          <span>识别结果</span>
          <el-tag v-if="ocrResult.confidence" type="success" effect="dark">置信度：{{ ocrResult.confidence }}%</el-tag>
        </div>
      </template>

      <div class="result-section">
        <h4>原始识别文本</h4>
        <div class="recognized-text">{{ ocrResult.recognizedText || '无识别内容' }}</div>
      </div>

      <div class="result-section">
        <h4>提取的关键信息</h4>
        <el-form :model="extractedFields" label-width="80px" label-position="left">
          <el-form-item label="地址">
            <el-input v-model="extractedFields.address" placeholder="未识别到地址">
              <template #append><el-button :icon="CopyDocument" @click="copyText(extractedFields.address)" /></template>
            </el-input>
          </el-form-item>
          <el-form-item label="电话">
            <el-input v-model="extractedFields.phone" placeholder="未识别到电话">
              <template #append><el-button :icon="CopyDocument" @click="copyText(extractedFields.phone)" /></template>
            </el-input>
          </el-form-item>
          <el-form-item label="租金">
            <el-input v-model="extractedFields.rent" placeholder="未识别到租金"><template #append>元/月</template></el-input>
          </el-form-item>
        </el-form>
      </div>

      <div class="result-actions">
        <el-button type="primary" :icon="Check" :loading="saving" @click="saveOcrResult">保存识别结果</el-button>
        <el-button type="success" :icon="House" :loading="saving" @click="autoFillHouseForm">一键创建房源</el-button>
        <el-button @click="resetResult">重新识别</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="history-card">
      <template #header>
        <span>识别历史</span>
        <el-button type="danger" text size="small" @click="clearAllHistory" style="float:right">清空</el-button>
      </template>
      <el-table :data="historyList" stripe v-loading="historyLoading" empty-text="暂无识别记录">
        <el-table-column type="index" label="#" width="55" />
        <el-table-column label="预览图" width="100">
          <template #default="{ row }">
            <el-image v-if="row.originalImageUrl" :src="safeEncodeURI(row.originalImageUrl)" :preview-src-list="[row.originalImageUrl]" fit="cover" style="width:70px;height:50px;border-radius:4px" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="extractedAddress" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="extractedPhone" label="电话" width="130" />
        <el-table-column prop="extractedRent" label="租金" width="90"><template #default="{ row }">{{ row.extractedRent ? row.extractedRent + '元' : '-' }}</template></el-table-column>
        <el-table-column prop="confidence" label="置信度" width="90"><template #default="{ row }"><el-tag :type="getConfidenceType(row.confidence)" size="small">{{ row.confidence ? row.confidence + '%' : '-' }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="时间" width="170"><template #default="{ row }">{{ formatDateTime(row.createTime) }}</template></el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="viewOcrDetail(row)">详情</el-button>
            <el-popconfirm title="确定删除?" @confirm="deleteOcrRecord(row.id)">
              <template #reference><el-button text type="danger" size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="historyPageNum" :page-size="historyPageSize" :total="historyTotal" layout="prev,pager,next,total" @current-change="loadHistory" />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="OCR识别详情" width="650px">
      <div v-if="detailRecord" class="ocr-detail">
        <el-image v-if="detailRecord.originalImageUrl" :src="safeEncodeURI(detailRecord.originalImageUrl)" fit="contain" style="width:100%;max-height:300px;border-radius:6px;margin-bottom:16px" />
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="地址">{{ detailRecord.extractedAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ detailRecord.extractedPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="租金">{{ detailRecord.extractedRent ? detailRecord.extractedRent + '元' : '-' }}</el-descriptions-item>
          <el-descriptions-item label="置信度"><el-tag :type="getConfidenceType(detailRecord.confidence)" size="small">{{ detailRecord.confidence ? detailRecord.confidence + '%' : '-' }}</el-tag></el-descriptions-item>
          <el-descriptions-item label="时间" :span="2">{{ formatDateTime(detailRecord.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="原始文本" :span="2"><pre class="raw-text">{{ detailRecord.recognizedText }}</pre></el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Check, House, CopyDocument, UploadFilled, Upload } from '@element-plus/icons-vue'
import ocrApi from '@/api/ocr'
import fileApi from '@/api/file'
import { formatDateTime } from '@/utils/format'
import { safeEncodeURI } from '@/utils/safeUrl'
import Tesseract from 'tesseract.js'

const selectedFile = ref(null)
const previewUrl = ref('')
const minioPath = ref('')
const uploading = ref(false)
const recognizing = ref(false)
const saving = ref(false)
const progressPercent = ref(0)
const progressMessage = ref('')
const progressStatus = ref('')
const showResult = ref(false)
const ocrResult = ref({})
const extractedFields = reactive({ address: '', phone: '', rent: '' })
const historyList = ref([])
const historyLoading = ref(false)
const historyPageNum = ref(1)
const historyPageSize = ref(10)
const historyTotal = ref(0)
const detailVisible = ref(false)
const detailRecord = ref(null)

function handleFileChange(file) {
  const rawFile = file.raw
  if (!rawFile) return
  if (!rawFile.type.startsWith('image/')) { ElMessage.warning('仅支持图片格式'); return }
  if (rawFile.size > 10 * 1024 * 1024) { ElMessage.warning('图片大小不超过10MB'); return }
  selectedFile.value = rawFile
  minioPath.value = ''
  const reader = new FileReader()
  reader.onload = (e) => { previewUrl.value = e.target.result }
  reader.readAsDataURL(rawFile)
  resetResult()
}

function clearImage() { selectedFile.value = null; previewUrl.value = ''; minioPath.value = ''; resetResult() }

// 上传图片到MinIO云端
async function uploadToCloud() {
  if (!selectedFile.value) { ElMessage.warning('请先选择图片'); return }
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    const res = await fileApi.upload(formData)
    minioPath.value = res.data.filePath || res.data.previewUrl
    ElMessage.success('图片已上传到云端')
  } catch (e) {} finally { uploading.value = false }
}

async function startRecognize() {
  if (!selectedFile.value) { ElMessage.warning('请先选择图片'); return }
  recognizing.value = true; showResult.value = false; progressPercent.value = 0; progressMessage.value = '正在初始化OCR引擎...'; progressStatus.value = ''
  try {
    const { data } = await Tesseract.recognize(selectedFile.value, 'chi_sim+eng', {
      logger: (m) => {
        if (m.status === 'recognizing text') { progressPercent.value = Math.round(m.progress * 100); progressMessage.value = '正在识别文字...' }
        else { progressMessage.value = getStatusText(m.status) }
      }
    })
    progressPercent.value = 100; progressMessage.value = '识别完成'; progressStatus.value = 'success'
    ocrResult.value = { recognizedText: data.text || '', confidence: data.confidence ? (data.confidence).toFixed(2) : null }
    extractedFields.address = extractAddress(data.text)
    extractedFields.phone = extractPhone(data.text)
    extractedFields.rent = extractRent(data.text)
    showResult.value = true; ElMessage.success('识别完成')
  } catch (error) { progressStatus.value = 'exception'; progressMessage.value = '识别失败'; ElMessage.error('OCR识别失败') } finally { recognizing.value = false }
}

function getStatusText(status) {
  const map = { 'loading tesseract core': '正在加载OCR核心引擎...', 'initializing tesseract': '正在初始化...', 'loading language traineddata': '正在加载中文语言包...', 'initializing api': '正在初始化API...', 'recognizing text': '正在识别文字...' }
  return map[status] || status
}

function extractAddress(text) {
  for (const p of [/地址[：:]\s*(.+?)(?:\n|$)/, /([\u4e00-\u9fa5]{2,}[市区县][\u4e00-\u9fa5]+(?:路|街|道|巷|小区|花园|公寓|大厦)[\u4e00-\u9fa5\d]*)/, /([\u4e00-\u9fa5]+(?:区|街道)[\u4e00-\u9fa5]+(?:小区|花园|公寓|大厦|新城|花苑))/, /([\u4e00-\u9fa5]{2,}(?:市|区)[\u4e00-\u9fa5]{2,}(?:路|街|道)[\u4e00-\u9fa5\d]*号?)/]) { const m = text.match(p); if (m) return m[1].trim() }
  return ''
}

function extractPhone(text) {
  const m = text.match(/1[3-9]\d{9}/); if (m) return m[0]
  const t = text.match(/0\d{2,3}[-]?\d{7,8}/); if (t) return t[0]
  const l = text.match(/(?:电话|手机|联系)[：:]\s*([\d-]+)/); if (l) return l[1].trim()
  return ''
}

function extractRent(text) {
  for (const p of [/(\d{3,5})\s*元?\s*[\/／]\s*(?:月|month)/i, /租金[：:]\s*(\d{3,5})/, /(\d{3,5})\s*元?\s*(?:每月|月租)/]) { const m = text.match(p); if (m) return m[1] }
  return ''
}

async function saveOcrResult() {
  if (!ocrResult.value.recognizedText) { ElMessage.warning('没有可保存的识别结果'); return }
  saving.value = true
  try {
    // 未上传到MinIO则先自动上传，避免base64数据过长撑爆数据库
    if (!minioPath.value && selectedFile.value) {
      uploading.value = true
      try {
        const formData = new FormData()
        formData.append('file', selectedFile.value)
        const uploadRes = await fileApi.upload(formData)
        minioPath.value = uploadRes.data.filePath || uploadRes.data.objectName || ''
        ElMessage.success('图片已自动上传到云端')
      } catch (e) {
        ElMessage.error('图片上传失败，请重试')
        return
      } finally { uploading.value = false }
    }
    if (!minioPath.value) { ElMessage.warning('请先上传图片到云端'); return }

    await ocrApi.save({
      originalImage: minioPath.value,
      recognizedText: ocrResult.value.recognizedText,
      extractedAddress: extractedFields.address || null,
      extractedPhone: extractedFields.phone || null,
      extractedRent: extractedFields.rent || null,
      confidence: ocrResult.value.confidence ? parseFloat(ocrResult.value.confidence) : null,
      houseId: null
    })
    ElMessage.success('OCR识别结果已保存')
    loadHistory()
  } catch (error) { ElMessage.error('保存失败') } finally { saving.value = false }
}

function autoFillHouseForm() {
  const query = new URLSearchParams()
  if (extractedFields.address) query.set('address', extractedFields.address)
  if (extractedFields.phone) query.set('contactPhone', extractedFields.phone)
  if (extractedFields.rent) query.set('rent', extractedFields.rent)
  saveOcrResult().then(() => { window.location.href = `/house/add?${query.toString()}` })
}

function resetResult() { showResult.value = false; ocrResult.value = {}; extractedFields.address = ''; extractedFields.phone = ''; extractedFields.rent = ''; progressPercent.value = 0; progressMessage.value = ''; progressStatus.value = '' }

async function loadHistory() {
  historyLoading.value = true
  try { const res = await ocrApi.list({ pageNum: historyPageNum.value, pageSize: historyPageSize.value }); historyList.value = res.data.records || []; historyTotal.value = res.data.total || 0 } catch (e) {} finally { historyLoading.value = false }
}

function viewOcrDetail(row) { detailRecord.value = row; detailVisible.value = true }
async function deleteOcrRecord(id) { try { await ocrApi.delete(id); ElMessage.success('已删除'); loadHistory() } catch (e) {} }

async function clearAllHistory() {
  try { await ElMessageBox.confirm('确定清空所有识别历史？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    for (const item of historyList.value) { await ocrApi.delete(item.id) }
    ElMessage.success('已清空'); loadHistory()
  } catch {}
}

function getConfidenceType(c) { if (!c) return 'info'; if (c >= 80) return 'success'; if (c >= 60) return 'warning'; return 'danger' }
function copyText(text) { if (!text) { ElMessage.warning('无内容'); return }; navigator.clipboard.writeText(text).then(() => ElMessage.success('已复制')).catch(() => ElMessage.error('复制失败')) }

onMounted(() => { loadHistory() })
</script>

<style scoped>
.ocr-center { padding: 20px; max-width: 1100px; margin: 0 auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header .title { font-size: 18px; font-weight: 600; }
.card-header .subtitle { font-size: 13px; color: #909399; }
.el-card { margin-bottom: 16px; }
.upload-section { text-align: center; }
.upload-area { width: 100%; }
.upload-area :deep(.el-upload-dragger) { width: 100%; padding: 40px; }
.upload-placeholder { padding: 20px; }
.upload-text { font-size: 15px; color: #606266; margin-top: 12px; }
.upload-tip { font-size: 12px; color: #c0c4cc; margin-top: 8px; }
.preview-image { max-width: 100%; max-height: 350px; border-radius: 6px; }
.upload-actions { margin-top: 16px; display: flex; gap: 12px; justify-content: center; }
.progress-card .progress-text { font-size: 13px; color: #606266; }
.result-section { margin-bottom: 20px; }
.result-section h4 { font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 10px; padding-bottom: 6px; border-bottom: 1px solid #ebeef5; }
.recognized-text { background: #f5f7fa; border: 1px solid #e4e7ed; border-radius: 6px; padding: 14px; font-size: 13px; line-height: 1.8; white-space: pre-wrap; word-break: break-all; max-height: 200px; overflow-y: auto; color: #606266; font-family: 'Courier New', monospace; }
.result-actions { display: flex; gap: 12px; margin-top: 16px; padding-top: 16px; border-top: 1px solid #ebeef5; }
.history-card .pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
.ocr-detail .raw-text { background: #f5f7fa; padding: 10px; border-radius: 4px; font-size: 12px; line-height: 1.6; white-space: pre-wrap; word-break: break-all; max-height: 200px; overflow-y: auto; margin: 0; }
</style>
