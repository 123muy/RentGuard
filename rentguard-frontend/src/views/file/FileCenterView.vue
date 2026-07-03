<template>
  <div class="file-center">
    <el-card shadow="never">
      <template #header><span style="font-weight:600">文件中心</span></template>
      <!-- 上传 -->
      <el-upload drag :http-request="customUpload" :show-file-list="false" accept=".jpg,.jpeg,.png,.pdf,.doc,.docx">
        <el-icon :size="40" color="#409EFF">
          <UploadFilled />
        </el-icon>
        <div class="upload-text">点击或拖拽文件上传</div>
        <div class="upload-tip">支持 jpg/png/pdf/doc/docx，单文件最大5MB</div>
      </el-upload>

      <!-- 上传进度 -->
      <div v-if="uploading" style="margin-top:12px">
        <span>上传中...</span>
        <el-progress :percentage="uploadPercent" />
      </div>

      <!-- 文件列表 -->
      <el-table :data="fileList" stripe v-loading="loading" empty-text="暂无文件" style="margin-top:16px">
        <el-table-column prop="originalName" label="文件名" min-width="200" show-overflow-tooltip />
        <el-table-column prop="fileSizeFormatted" label="大小" width="100" />
        <el-table-column prop="fileType" label="类型" width="120" />
        <el-table-column prop="createTime" label="上传时间" width="170"><template #default="{ row }">{{
          formatDateTime(row.createTime) }}</template></el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="handlePreview(row)">预览</el-button>
            <el-button text type="success" size="small" @click="handleDownload(row)">下载</el-button>
            <el-popconfirm title="确定删除?" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button text type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top:16px;text-align:right">
        <el-pagination 
          v-model:current-page="pageNum" 
          :page-size="pageSize" 
          :total="total"
          layout="total,prev,pager,next" 
          @current-change="loadFiles" 
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import fileApi from '@/api/file'
import { formatDateTime } from '@/utils/format'
import { safeEncodeURI } from '@/utils/safeUrl'

// 表格加载loading遮罩
const loading = ref(false)
// 是否正在上传文件开关
const uploading = ref(false)
// 上传进度百分比 0~100
const uploadPercent = ref(0)
// 当前页文件列表数据
const fileList = ref([])
// 当前页码，默认第1页
const pageNum = ref(1)
// 每页展示10条文件
const pageSize = ref(10)
// 文件总条数，分页组件计算页数使用
const total = ref(0)

/**
 * 自定义上传请求逻辑（覆盖el-upload默认ajax）
 * @param {Object} { file } el-upload传入的原生文件对象
 */
async function customUpload({ file }) {
  if (file.size > 5 * 1024 * 1024) { 
    ElMessage.warning('文件超过5MB限制'); 
    return 
  }
  const formData = new FormData()
  formData.append('file', file)
  uploading.value = true
  uploadPercent.value = 0
  try {
    await fileApi.upload(formData, (e) => {
       // 计算上传百分比并更新进度条
      if (e.total) uploadPercent.value = Math.round((e.loaded / e.total) * 100)
    })
    ElMessage.success('上传成功')
    uploadPercent.value = 100
    loadFiles()
  } catch (e) {

   } finally {
     uploading.value = false 
    }
}

/**
 * 分页加载用户上传的文件列表
 */
async function loadFiles() {
  loading.value = true
  try {
     // 调用分页接口，携带当前页码、每页条数
    const res = await fileApi.list({ pageNum: pageNum.value, pageSize: pageSize.value })
    fileList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {

   } finally { 
    loading.value = false 
  }
}

/**
 * 新标签页预览文件（图片/PDF）
 * @param {Object} row 当前行文件记录
 */
function handlePreview(row) {
  if (row.previewUrl) {
    window.open(safeEncodeURI(row.previewUrl), '_blank')
  } else {
    ElMessage.warning('预览链接生成失败')
  }
}

/**
 * 浏览器下载文件
 * @param {Object} row 当前行文件记录
 */
async function handleDownload(row) {
  try {
    const blob = await fileApi.download(row.id)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    // 下载文件名编码防护
    a.download = row.originalName || 'download'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
  } catch (e) { 
    ElMessage.error('下载失败') 
  }
}

/**
 * 删除文件
 * @param {Number} id 文件主键ID
 */
async function handleDelete(id) {
  try { 
    await fileApi.delete(id); 
    ElMessage.success('已删除'); 
    loadFiles() 
  } catch (e) { }
}

onMounted(loadFiles)
</script>

<style scoped>
.file-center {
  max-width: 1100px;
  margin: 0 auto;
}

.upload-text {
  font-size: 14px;
  color: #606266;
  margin-top: 8px;
}

.upload-tip {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 4px;
}
</style>
