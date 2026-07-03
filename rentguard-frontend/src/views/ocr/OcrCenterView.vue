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
          <!-- 未选图 v-if="!previewUrl"：上传占位提示（上传图标 + 文字说明）； -->
          <div v-if="!previewUrl" class="upload-placeholder">
            <el-icon :size="60" color="#409EFF">
              <UploadFilled />
            </el-icon>
            <div class="upload-text">将房源截图拖拽到此处，或点击上传</div>
            <div class="upload-tip">支持 JPG、PNG 格式，建议清晰截图，图片将自动同步到云端</div>
          </div>
          <!-- 已选图 v-else：展示图片预览大图 -->
          <img v-else :src="safeEncodeURI(previewUrl)" class="preview-image" />
        </el-upload>

        <div class="upload-actions">
          <el-button 
            type="primary" 
            :icon="Search" 
            :loading="recognizing" 
            :disabled="!selectedFile" 
            @click="startRecognize"
          >
            {{ recognizing ? '正在识别...' : '开始识别' }}
          </el-button>
          <el-button 
            :icon="Upload" 
            :loading="uploading" 
            :disabled="!selectedFile" 
            @click="uploadToCloud"
          >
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
          <el-tag v-if="ocrResult.confidence" type="success" effect="dark">
            置信度：{{ ocrResult.confidence }}%
          </el-tag>
        </div>
      </template>

      <div class="result-section">
        <h4>原始识别文本</h4>
        <div class="recognized-text">
          {{ ocrResult.recognizedText || '无识别内容' }}
        </div>
      </div>

      <div class="result-section">
        <h4>提取的关键信息</h4>

        <el-form :model="extractedFields" label-width="80px" label-position="left">
          <el-form-item label="地址">
            <el-input v-model="extractedFields.address" placeholder="未识别到地址">
              <template #append>
                <el-button :icon="CopyDocument" @click="copyText(extractedFields.address)" />
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="电话">
            <el-input v-model="extractedFields.phone" placeholder="未识别到电话">
              <template #append>
                <el-button :icon="CopyDocument" @click="copyText(extractedFields.phone)" />
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="租金">
            <el-input v-model="extractedFields.rent" placeholder="未识别到租金">
              <template #append>
                元/月
              </template>
            </el-input>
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
        <el-button type="danger" text size="small" @click="clearAllHistory" style="float:right">
          清空
        </el-button>
      </template>

      <el-table :data="historyList" stripe v-loading="historyLoading" empty-text="暂无识别记录">
        <el-table-column type="index" label="#" width="55" />

        <el-table-column label="预览图" width="100">
          <template #default="{ row }">
            <el-image 
              v-if="row.originalImageUrl" 
              :src="safeEncodeURI(row.originalImageUrl)"
              :preview-src-list="[row.originalImageUrl]" 
              fit="cover" 
              style="width:70px;height:50px;border-radius:4px" 
            />
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column prop="extractedAddress" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="extractedPhone" label="电话" width="130" />
        <el-table-column prop="extractedRent" label="租金" width="90">
          <template #default="{ row }">
            {{ row.extractedRent ? row.extractedRent + '元' : '-' }}
          </template>
        </el-table-column>

        <el-table-column prop="confidence" label="置信度" width="90">
          <template #default="{ row }">
            <el-tag
              :type="getConfidenceType(row.confidence)" 
              size="small"
            >
              {{ row.confidence ? row.confidence + '%' : '-'}}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="时间" width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <div style="display:flex;gap:8px;align-items:center">
              <el-button text type="primary" size="small" @click="viewOcrDetail(row)">详情</el-button>
              <el-popconfirm title="确定删除?" @confirm="deleteOcrRecord(row.id)">
                <template #reference>
                  <el-button text type="danger" size="small">删除</el-button>
                </template>
              </el-popconfirm>
            </div>
          </template>
      </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="historyPageNum"
          v-model:page-size="historyPageSize"
          :total="historyTotal"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleOcrSizeChange"
          @current-change="handleOcrCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="OCR识别详情" width="650px">
      <div v-if="detailRecord" class="ocr-detail">
        <el-image 
          v-if="detailRecord.originalImageUrl" 
          :src="safeEncodeURI(detailRecord.originalImageUrl)" 
          fit="contain"
          style="width:100%;max-height:300px;border-radius:6px;margin-bottom:16px" 
        />
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="地址">{{ detailRecord.extractedAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ detailRecord.extractedPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="租金">
            {{ detailRecord.extractedRent ? detailRecord.extractedRent + '元' : '-' }}
          </el-descriptions-item>

          <el-descriptions-item label="置信度">
            <el-tag 
            :type="getConfidenceType(detailRecord.confidence)" 
            size="small">{{ detailRecord.confidence ? detailRecord.confidence + '%' : '-' }}
          </el-tag>
        </el-descriptions-item>

          <el-descriptions-item label="时间" :span="2">
            {{ formatDateTime(detailRecord.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="原始文本" :span="2">
            <pre class="raw-text">{{ detailRecord.recognizedText }}</pre>
          </el-descriptions-item>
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

// ========== 图片上传相关响应式变量 ==========
const selectedFile = ref(null) // 选中图片原生File二进制对象
const previewUrl = ref('') // 图片base64预览地址
const minioPath = ref('') // 图片上传MinIO后的云端存储路径
const uploading = ref(false) // 上传按钮loading锁，防止重复上传

// ========== OCR识别进度相关变量 ==========
const recognizing = ref(false) // 全局识别加载锁
const saving = ref(false) // 保存识别记录loading锁
const progressPercent = ref(0) // 识别进度百分比
const progressMessage = ref('') // 进度条文字提示
const progressStatus = ref('') // 进度条状态（成功/异常）

// ========== 识别结果存储变量 ==========
const showResult = ref(false) // 控制识别结果卡片显示/隐藏
const ocrResult = ref({}) // 完整识别数据：原文、置信度
const extractedFields = reactive({ address: '', phone: '', rent: '' }) // 正则提取的关键字段

// ========== 识别历史分页变量 ==========
const historyList = ref([]) // 历史表格数据源
const historyLoading = ref(false) // 表格加载遮罩
const historyPageNum = ref(1) // 当前页码，默认第一页
const historyPageSize = ref(10) // 每页展示10条记录
const historyTotal = ref(0) // 识别记录总条数，分页组件使用

// ========== 识别详情弹窗变量 ==========
const detailVisible = ref(false) // 弹窗开关
const detailRecord = ref(null) // 当前查看的单条识别记录完整数据

/**
 * 图片选中回调函数 el-upload on-change
 * @param {Object} file 上传组件封装的文件对象
 */
function handleFileChange(file) {
  const rawFile = file.raw // 取出原生File二进制文件
  if (!rawFile) return
  // 校验文件类型：仅允许图片
  if (!rawFile.type.startsWith('image/')) { ElMessage.warning('仅支持图片格式'); return }
  // 限制图片最大10MB
  if (rawFile.size > 10 * 1024 * 1024) { ElMessage.warning('图片大小不超过10MB'); return }
  selectedFile.value = rawFile
  minioPath.value = '' // 切换图片清空旧云端路径
  // FileReader读取图片，生成base64预览图
  const reader = new FileReader()
  reader.onload = (e) => { previewUrl.value = e.target.result }
  reader.readAsDataURL(rawFile)
  resetResult() // 清空上一次识别结果
}

/**
 * 清除当前选中图片、预览、识别数据
 */
function clearImage() { 
  selectedFile.value = null; 
  previewUrl.value = ''; 
  minioPath.value = ''; 
  resetResult() 
}

/**
 * 上传图片到MinIO对象存储云端
 */
async function uploadToCloud() {
  if (!selectedFile.value) { ElMessage.warning('请先选择图片'); return }
  uploading.value = true // 开启上传加载锁
  try {
    // 构造表单数据，后端文件上传接口要求FormData格式
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    const res = await fileApi.upload(formData)
    minioPath.value = res.data.filePath || res.data.previewUrl // 保存云端文件路径
    ElMessage.success('图片已上传到云端')
  } catch (e) { } finally { uploading.value = false } // 无论成功失败，关闭加载锁
}

/**
 * 核心识别函数：调用前端Tesseract本地OCR引擎解析图片文字
 */
async function startRecognize() {
  if (!selectedFile.value) { ElMessage.warning('请先选择图片'); return }
  // 初始化识别状态
  recognizing.value = true; 
  showResult.value = false; 
  progressPercent.value = 0; 
  progressMessage.value = '正在初始化OCR引擎...'; 
  progressStatus.value = ''
  try {
    // 加载中英文字库，识别图片
    const { data } = await Tesseract.recognize(selectedFile.value, 'chi_sim+eng', {
      logger: (m) => { // 实时监听识别进度，更新进度条
        if (m.status === 'recognizing text') { 
          progressPercent.value = Math.round(m.progress * 100); 
          progressMessage.value = '正在识别文字...' 
        }
        else { 
          progressMessage.value = getStatusText(m.status) 
        }
      }
    })
    // 识别完成，进度拉满
    progressPercent.value = 100; 
    progressMessage.value = '识别完成';
    progressStatus.value = 'success'
    // 存储完整识别文本、置信度
    ocrResult.value = { 
      recognizedText: data.text || '', 
      confidence: data.confidence ? (data.confidence).toFixed(2) : null 
    }
    // 正则提取三大关键字段
    extractedFields.address = extractAddress(data.text)
    extractedFields.phone = extractPhone(data.text)
    extractedFields.rent = extractRent(data.text)
    showResult.value = true; 
    ElMessage.success('识别完成')
  } catch (error) { 
    // 识别异常处理
    progressStatus.value = 'exception'; 
    progressMessage.value = '识别失败'; 
    ElMessage.error('OCR识别失败') 
  } finally { 
    recognizing.value = false // 关闭识别加载锁
  }
}

/**
 * 转换Tesseract原生状态码为中文提示文字
 * @param {string} status 引擎原生状态标识
 * @returns {string} 中文提示
 */
function getStatusText(status) {
  const map = { 
    'loading tesseract core': '正在加载OCR核心引擎...', 
    'initializing tesseract': '正在初始化...', 
    'loading language traineddata': '正在加载中文语言包...', 
    'initializing api': '正在初始化API...', 
    'recognizing text': '正在识别文字...' 
  }
  return map[status] || status
}

/**
 * 正则提取地址信息
 * @param {string} text OCR识别全部原文
 * @returns {string} 匹配到的地址，无匹配返回空字符串
 */
function extractAddress(text) {
  // 多组正则按优先级依次匹配，匹配成功直接返回
  for (const p of [
    /地址[：:]\s*(.+?)(?:\n|$)/, 
    /([\u4e00-\u9fa5]{2,}[市区县][\u4e00-\u9fa5]+(?:路|街|道|巷|小区|花园|公寓|大厦)[\u4e00-\u9fa5\d]*)/, 
    /([\u4e00-\u9fa5]+(?:区|街道)[\u4e00-\u9fa5]+(?:小区|花园|公寓|大厦|新城|花苑))/, 
    /([\u4e00-\u9fa5]{2,}(?:市|区)[\u4e00-\u9fa5]{2,}(?:路|街|道)[\u4e00-\u9fa5\d]*号?)/
  ]) { 
    const m = text.match(p); 
    if (m) return m[1].trim() 
  }
  return ''
}

/**
 * 正则提取手机号/座机号码
 * @param {string} text OCR识别全部原文
 * @returns {string} 匹配到的电话，无匹配返回空字符串
 */
function extractPhone(text) {
  // 11位手机号优先匹配
  const m = text.match(/1[3-9]\d{9}/); 
  if (m) return m[0]
  // 固定座机匹配
  const t = text.match(/0\d{2,3}[-]?\d{7,8}/); 
  if (t) return t[0]
  // 带“电话/手机”前缀匹配
  const l = text.match(/(?:电话|手机|联系)[：:]\s*([\d-]+)/); 
  if (l) return l[1].trim()
  return ''
}

/**
 * 正则提取租金数字
 * @param {string} text OCR识别全部原文
 * @returns {string} 租金纯数字字符串
 */
function extractRent(text) {
  // 多组租金正则依次匹配
  for (const p of [
    /(\d{3,5})\s*元?\s*[\/／]\s*(?:月|month)/i, 
    /租金[：:]\s*(\d{3,5})/, 
    /(\d{3,5})\s*元?\s*(?:每月|月租)/
  ]) { 
    const m = text.match(p); 
    if (m) return m[1] 
  }
  return ''
}

/**
 * 保存当前识别记录到后端数据库
 */
async function saveOcrResult() {
  if (!ocrResult.value.recognizedText) { 
    ElMessage.warning('没有可保存的识别结果'); 
    return 
  }
  saving.value = true
  try {
    // 兜底逻辑：未上传云端则自动先上传图片，防止base64长文本存入数据库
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
    // 校验：必须有云端图片路径才能保存记录
    if (!minioPath.value) { 
      ElMessage.warning('请先上传图片到云端'); 
      return 
    }
    // 调用后端保存接口，提交完整识别数据
    await ocrApi.save({
      originalImage: minioPath.value, // 云端图片地址
      recognizedText: ocrResult.value.recognizedText, // 完整原始识别文本
      extractedAddress: extractedFields.address || null, // 提取地址
      extractedPhone: extractedFields.phone || null, // 提取电话
      extractedRent: extractedFields.rent || null, // 提取租金
      confidence: ocrResult.value.confidence ? parseFloat(ocrResult.value.confidence) : null, // 识别置信度
      houseId: null // 未关联房源，置空
    })
    ElMessage.success('OCR识别结果已保存')
    loadHistory() // 保存成功刷新历史记录表格
  } catch (error) { 
    ElMessage.error('保存失败') 
  } finally { 
    saving.value = false 
  }
}

/**
 * 一键跳转新增房源页面，路由携带识别信息自动回填表单
 */
function autoFillHouseForm() {
  // 构造URL查询参数
  const query = new URLSearchParams()
  if (extractedFields.address) query.set('address', extractedFields.address)
  if (extractedFields.phone) query.set('contactPhone', extractedFields.phone)
  if (extractedFields.rent) query.set('rent', extractedFields.rent)
  // 先保存识别记录，再跳转页面
  saveOcrResult().then(() => { 
    window.location.href = `/house/add?${query.toString()}` 
  })
}

/**
 * 清空全部识别结果、进度数据，重置识别区域状态
 */
function resetResult() { 
  showResult.value = false; 
  ocrResult.value = {}; 
  extractedFields.address = ''; 
  extractedFields.phone = ''; 
  extractedFields.rent = ''; 
  progressPercent.value = 0; 
  progressMessage.value = ''; 
  progressStatus.value = '' 
}

/**
 * 分页加载全部OCR识别历史记录
 */
function handleOcrSizeChange() {
  historyPageNum.value = 1
  loadHistory()
}

function handleOcrCurrentChange() {
  loadHistory()
}

async function loadHistory() {
  historyLoading.value = true
  try { 
    // 请求后端分页接口，传入当前页码、每页条数
    const res = await ocrApi.list({ pageNum: historyPageNum.value, pageSize: historyPageSize.value }); 
    historyList.value = res.data.records || []; // 当前页记录数组
    historyTotal.value = res.data.total || 0 // 总记录数，分页组件使用
  } catch (e) { } finally { 
    historyLoading.value = false 
  }
}

/**
 * 打开单条识别记录详情弹窗
 * @param {Object} row 表格当前行完整识别记录对象
 */
function viewOcrDetail(row) { 
  detailRecord.value = row; 
  detailVisible.value = true 
}

/**
 * 删除单条识别记录
 * @param {number} id 识别记录主键ID
 */
async function deleteOcrRecord(id) { 
  try { 
    await ocrApi.delete(id); 
    ElMessage.success('已删除'); 
    loadHistory() // 删除成功刷新表格
  } catch (e) { } 
}

/**
 * 弹窗确认，批量清空所有识别历史记录
 */
async function clearAllHistory() {
  try {
    // 二次确认弹窗，防止误清空全部数据
    await ElMessageBox.confirm('确定清空所有识别历史？', '提示', { 
      confirmButtonText: '确定', 
      cancelButtonText: '取消', 
      type: 'warning' 
    })
    // 循环删除当前页面所有记录
    for (const item of historyList.value) { 
      await ocrApi.delete(item.id) 
    }
    ElMessage.success('已清空'); 
    loadHistory()
  } catch { }
}

/**
 * 根据置信度数值返回el-tag标签颜色类型
 * @param {number} c 置信度百分比数值
 * @returns {string} tag类型 success/warning/danger/info
 */
function getConfidenceType(c) { 
  if (!c) return 'info'; 
  if (c >= 80) return 'success'; // 高可信度绿色
  if (c >= 60) return 'warning'; // 中等可信度黄色
  return 'danger' // 低可信度红色
}

/**
 * 复制文本到系统剪贴板
 * @param {string} text 需要复制的内容
 */
function copyText(text) { 
  if (!text) { 
    ElMessage.warning('无内容'); 
    return 
  }; 
  // 浏览器剪贴板API
  navigator.clipboard.writeText(text)
    .then(() => ElMessage.success('已复制'))
    .catch(() => ElMessage.error('复制失败')) 
}

// 页面挂载生命周期钩子：页面打开自动加载识别历史记录
onMounted(() => { loadHistory() })
</script>

<style scoped>
.ocr-center {
  padding: 20px;
  max-width: 1100px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .title {
  font-size: 18px;
  font-weight: 600;
}

.card-header .subtitle {
  font-size: 13px;
  color: #909399;
}

.el-card {
  margin-bottom: 16px;
}

.upload-section {
  text-align: center;
}

.upload-area {
  width: 100%;
}

.upload-area :deep(.el-upload-dragger) {
  width: 100%;
  padding: 40px;
}

.upload-placeholder {
  padding: 20px;
}

.upload-text {
  font-size: 15px;
  color: #606266;
  margin-top: 12px;
}

.upload-tip {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 8px;
}

.preview-image {
  max-width: 100%;
  max-height: 350px;
  border-radius: 6px;
}

.upload-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
  justify-content: center;
}

.progress-card .progress-text {
  font-size: 13px;
  color: #606266;
}

.result-section {
  margin-bottom: 20px;
}

.result-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
  padding-bottom: 6px;
  border-bottom: 1px solid #ebeef5;
}

.recognized-text {
  background: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 14px;
  font-size: 13px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 200px;
  overflow-y: auto;
  color: #606266;
  font-family: 'Courier New', monospace;
}

.result-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.history-card .pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.ocr-detail .raw-text {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 200px;
  overflow-y: auto;
  margin: 0;
}
</style>
