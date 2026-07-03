<template>
  <div class="note-form">
    <el-card shadow="never">
      <template #header><span style="font-weight:600">{{ isEdit ? '编辑笔记' : '新增看房笔记' }}</span></template>
      <el-form 
        :model="form" 
        ref="formRef" 
        label-width="90px" 
        style="max-width:900px" 
        :disabled="loading"
      >
        <!-- 关联房源 -->
        <el-form-item label="关联房源" prop="houseId" v-if="!isEdit">
          <el-select 
            v-model="form.houseId" 
            placeholder="请选择关联房源（选填）" 
            clearable 
            filterable
            :disabled="!!route.params.houseId" 
            style="width:100%"
          >
            <el-option 
              v-for="h in houses" 
              :key="h.id"
              :label="h.id + ' - ' + h.title + ' | ' + (h.district || '未知区域') + ' | ¥' + h.rent" 
              :value="h.id" 
            />
          </el-select>
        </el-form-item>

        <el-form-item label="笔记标题" prop="title">
          <el-input v-model="form.title" placeholder="给看房笔记起个标题" />
        </el-form-item>

        <el-form-item label="笔记内容">
          <div class="editor-wrapper">
            <ckeditor 
              v-if="editorLoaded" 
              :editor="editor" 
              v-model="form.content" 
              :config="editorConfig"
              @ready="onEditorReady" 
            />
            <div v-else class="editor-loading">
              <el-icon class="is-loading" :size="24"><Loading /></el-icon>
              <span>正在加载富文本编辑器...</span>
            </div>
          </div>
        </el-form-item>

        <!-- 图片上传 -->
        <el-form-item label="笔记图片">
          <div class="image-upload">
            <el-upload 
              :http-request="handleImageUpload" 
              :show-file-list="false" 
              accept="image/*"
            >
              <el-button type="primary" plain :icon="Picture" :loading="imageUploading">
                {{ imageUploading ? '上传中...' : '上传图片' }}
              </el-button>
            </el-upload>
            <div v-if="form.images && imageList.length > 0" class="image-preview-list">
              <div v-for="(img, i) in imageList" :key="i" class="image-preview-item">
                <el-image 
                  :src="safeEncodeURI(getImgUrl(img))" 
                  fit="cover"
                  style="width:100px;height:80px;border-radius:4px" 
                  @error="() => { }" 
                />
                <el-icon class="remove-btn" @click="removeImage(i)"><CircleClose /></el-icon>
              </div>
            </div>
          </div>
        </el-form-item>

        <!-- 附件上传 -->
        <el-form-item label="附件">
          <div class="attachment-upload">
            <el-upload 
              :http-request="handleAttachmentUpload" 
              :show-file-list="false"
              accept=".pdf,.doc,.docx,.jpg,.png"
            >
              <el-button type="success" plain :icon="Upload" :loading="attachmentUploading">
                {{ attachmentUploading ? '上传中...' : '上传附件' }}
              </el-button>
            </el-upload>
            <div v-if="attachmentList.length > 0" class="attachment-list">
              <el-tag 
                v-for="(att, i) in attachmentList" 
                :key="i" 
                closable 
                @close="removeAttachment(i)"
                style="margin:4px"
              >
                {{ att.name || '附件' + (i + 1) }}
              </el-tag>
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSubmit">保存笔记</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading, Picture, Upload, CircleClose } from '@element-plus/icons-vue'
import noteApi from '@/api/note'
import fileApi from '@/api/file'
import houseApi from '@/api/house'
import ClassicEditor from '@ckeditor/ckeditor5-build-classic'
import { safeEncodeURI, safeEncode } from '@/utils/safeUrl'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)
const saving = ref(false)
const imageUploading = ref(false)
const attachmentUploading = ref(false)
const editorLoaded = ref(false)
const editor = ClassicEditor
const isEdit = ref(false)
const houses = ref([])

const form = reactive({
  houseId: route.params.houseId || '',
  title: '',
  content: '',
  images: '[]',
  attachments: '[]'
})

const editorConfig = {
  language: 'zh-cn',
  toolbar: [
    'heading', '|', 'bold', 'italic', 'underline', 'strikethrough', '|',
    'bulletedList', 'numberedList', '|',
    'blockQuote', 'insertTable', '|',
    'undo', 'redo'
  ],
  placeholder: '在这里记录看房心得...'
}

// 【修改】图片列表：增加ID去重，过滤空/重复元素，杜绝嵌套数组重复渲染
const imageList = computed(() => {
  try {
    const raw = JSON.parse(form.images || '[]')
    if (!Array.isArray(raw)) return []
    const idSet = new Set()
    // 去重，仅保留唯一文件ID
    return raw.filter(item => {
      if (!item?.id || idSet.has(item.id)) return false
      idSet.add(item.id)
      return true
    })
  } catch { return [] }
})

// 【修改】附件列表：增加ID去重
const attachmentList = computed(() => {
  try {
    const raw = JSON.parse(form.attachments || '[]')
    if (!Array.isArray(raw)) return []
    const idSet = new Set()
    return raw.filter(item => {
      if (!item?.id || idSet.has(item.id)) return false
      idSet.add(item.id)
      return true
    })
  } catch { return [] }
})

// 兼容两种图片存储格式：纯URL字符串 / {id,url} 对象
function getImgUrl(img) {
  if (!img) return ''
  if (typeof img === 'string') return img
  return img.url || ''
}

// 编辑器初始化完成回调
function onEditorReady() {
  editorLoaded.value = true
}

// 加载所有上架房源，用于新增页面下拉选择
async function loadHouses() {
  try {
    const res = await houseApi.list({ status: 1, pageSize: 999 })
    houses.value = res.data.records || []
  } catch (e) { console.error('加载房源列表失败', e) }
}

// 【新增】批量刷新所有图片MinIO临时签名URL，解决图片加载失败
async function refreshAllImageSign() {
  const imgArr = JSON.parse(form.images || '[]')
  const uniqueImgs = []
  const idSet = new Set()
  for (const img of imgArr) {
    if (!img.id || idSet.has(img.id)) continue
    idSet.add(img.id)
    try {
      // 请求后端获取全新未过期预览签名
      const signRes = await fileApi.signedUrl(img.id)
      img.url = signRes.data
    } catch (err) {
      console.warn('图片签名刷新失败 id:', img.id)
    }
    uniqueImgs.push(img)
  }
  // 覆盖表单图片数组（纯净一维去重数组）
  form.images = JSON.stringify(uniqueImgs)
}

onMounted(async () => {
  // 无query.id = 新增页面，加载房源下拉列表
  if (!route.query.id) { loadHouses() }
  // 存在query.id = 编辑页面，回填笔记数据
  if (route.query.id) {
    isEdit.value = true
    loading.value = true
    try {
      // 根据笔记ID查询详情
      const res = await noteApi.detail(route.query.id)
      // 每次回填强制覆盖，清空旧残留数据
      form.houseId = res.data.houseId ?? ''
      form.title = res.data.title ?? ''
      form.content = res.data.content ?? ''
      // 纯净一维数组赋值，避免嵌套
      const rawImg = Array.isArray(res.data.images) ? res.data.images : []
      form.images = JSON.stringify([...rawImg])

      const rawAtt = Array.isArray(res.data.attachments) ? res.data.attachments : []
      form.attachments = JSON.stringify([...rawAtt])

      // 编辑页加载完成后，批量刷新所有图片签名
      await refreshAllImageSign()
    } catch (e) {
      console.error('编辑笔记回填失败', e)
    } finally {
      loading.value = false
    }
  }
  // DOM渲染完成后标记编辑器加载完成
  nextTick(() => { editorLoaded.value = true })
})

// 自定义上传图片接口
async function handleImageUpload({ file }) {
  imageUploading.value = true
  try {
    // 构造后端接收的FormData表单
    const formData = new FormData()
    formData.append('file', file)
    // 调用公共文件上传接口，上传至MinIO
    const res = await fileApi.upload(formData)
    // 解析原有图片数组
    const current = JSON.parse(form.images || '[]')
    // 新增图片对象：文件ID、预览地址
    current.push({
      id: res.data.id,
      url: res.data.previewUrl || res.data.filePath || ''
    })
    // 转回JSON字符串存回form
    form.images = JSON.stringify(current)
    ElMessage.success('图片上传成功')
  } catch (e) { } finally {
    imageUploading.value = false
  }
}

// 根据下标删除图片
function removeImage(index) {
  const current = JSON.parse(form.images || '[]')
  current.splice(index, 1) // 删除指定下标元素
  form.images = JSON.stringify(current)
}

async function handleAttachmentUpload({ file }) {
  attachmentUploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await fileApi.upload(formData)
    const current = JSON.parse(form.attachments || '[]')
    current.push({
      name: file.name,
      url: res.data.previewUrl || res.data.filePath || '',
      id: res.data.id
    })
    form.attachments = JSON.stringify(current)
    ElMessage.success('附件上传成功')
  } catch (e) { } finally {
    attachmentUploading.value = false
  }
}

function removeAttachment(index) {
  const current = JSON.parse(form.attachments || '[]')
  current.splice(index, 1)
  form.attachments = JSON.stringify(current)
}

async function handleSubmit() {
  // 前端简单校验：标题不能为空
  if (!form.title) { ElMessage.warning('请输入标题'); return }
  saving.value = true
  try {
    // 空字符串转null，传给后端
    const houseId = form.houseId && form.houseId !== '' ? form.houseId : null
    // 分支：编辑 / 新增
    if (isEdit.value) {
      // 编辑笔记接口
      await noteApi.update({ 
        id: route.query.id, 
        title: form.title, 
        content: form.content, 
        images: form.images, 
        attachments: form.attachments 
      })
      ElMessage.success('笔记更新成功')
    } else {
      // 新增笔记接口（核心流程入口）
      await noteApi.add({ 
        houseId, 
        title: form.title, 
        content: form.content, 
        images: form.images, 
        attachments: form.attachments 
      })
      ElMessage.success('笔记创建成功')
    }
    // 提交完成跳转到笔记列表页
    router.push('/note')
  } catch (e) { } finally { 
    saving.value = false 
  }
}
</script>

<style scoped>
.note-form {
  max-width: 960px;
  margin: 0 auto;
}

.editor-wrapper {
  width: 100%;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
}

.editor-wrapper :deep(.ck-editor__editable) {
  min-height: 300px;
  max-height: 500px;
}

.editor-loading {
  text-align: center;
  padding: 40px;
  color: #909399;
}

.image-upload {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: flex-start;
}

.image-preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.image-preview-item {
  position: relative;
  display: inline-block;
}

.image-preview-item .remove-btn {
  position: absolute;
  top: -6px;
  right: -6px;
  color: #F56C6C;
  cursor: pointer;
  font-size: 18px;
  background: #fff;
  border-radius: 50%;
}

.attachment-list {
  display: flex;
  flex-wrap: wrap;
}
</style>