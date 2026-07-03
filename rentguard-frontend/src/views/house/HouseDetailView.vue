<template>
  <div class="house-detail" v-loading="loading">
    <el-card v-if="house.id" shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span style="font-size:18px;font-weight:600">{{ house.title }}</span>
          <el-tag :type="house.status === 1 ? 'success' : 'info'">{{ house.status === 1 ? '上架' : '下架' }}</el-tag>
        </div>
      </template>

      <!-- 图片轮播 -->
      <div v-if="house.images && house.images.length" class="image-gallery">
        <el-image v-for="(url, i) in house.images" 
          :key="i" 
          :src="safeEncodeURI(url)"
          :preview-src-list="house.images.map(u => safeEncodeURI(u))" 
          fit="cover"
          style="width:280px;height:200px;border-radius:8px;margin:0 8px 8px 0" 
          @error="() => { }" 
        />
      </div>

      <!-- 基本信息 -->
      <el-descriptions :column="3" border size="large" style="margin-top:16px">
        <el-descriptions-item label="月租金">
          <span style="color:#E6A23C;font-size:20px;font-weight:700">
            {{ house.rent}}
          </span>
          元/月
        </el-descriptions-item>
        <el-descriptions-item label="面积">{{ house.area }} ㎡</el-descriptions-item>
        <el-descriptions-item label="户型">{{ house.houseType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="所属区域">{{ house.district || '-' }}</el-descriptions-item>
        <el-descriptions-item label="详细地址" :span="2">{{ house.address }}</el-descriptions-item>
        <el-descriptions-item label="楼层">{{ house.floorInfo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="装修">{{ house.decoration || '-' }}</el-descriptions-item>
        <el-descriptions-item label="朝向">{{ house.orientation || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ house.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="浏览次数">{{ house.viewCount }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ formatDateTime(house.createTime) }}</el-descriptions-item>
      </el-descriptions>

      <!-- 描述 -->
      <div v-if="house.description" class="desc-section">
        <h4>房源描述</h4>
        <p>{{ house.description }}</p>
      </div>

      <div class="action-bar">
        <el-button type="primary" @click="$router.push('/house/edit/' + safeEncode(String(house.id)))">编辑房源</el-button>
        <el-button type="success" @click="$router.push('/note/add/' + safeEncode(String(house.id)))">写看房笔记</el-button>
        <el-button type="warning" @click="openNotesDialog">查看看房笔记</el-button>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </el-card>

    <!-- 看房笔记弹窗 -->
    <el-dialog v-model="notesVisible" title="看房笔记" width="800px" top="5vh" destroy-on-close>
      <el-table :data="notesList" stripe v-loading="notesLoading" empty-text="暂无看房笔记" max-height="400">
        <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />

        <el-table-column label="内容预览" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ stripHtml(row.content).substring(0, 60) || '-' }}</template>
        </el-table-column>

        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-image v-if="getFirstImage(row.images)" :src="safeEncodeURI(getFirstImageUrl(row.images))" fit="cover"
              style="width:50px;height:40px;border-radius:4px" @error="() => { }" />
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small"
              @click="$router.push('/note/detail/' + safeEncode(String(row.id)))">详情</el-button>
            <el-popconfirm title="确定删除该笔记?" @confirm="handleDeleteNote(row.id)">
              <template #reference><el-button text type="danger" size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:12px;text-align:right" v-if="notesTotal > notesPageSize">
        <el-pagination 
          v-model:current-page="notesPageNum" 
          :page-size="notesPageSize" 
          :total="notesTotal"
          layout="prev,pager,next" size="small" 
          @current-change="loadNotes" 
        />
      </div>

      <template #footer>
        <el-button @click="notesVisible = false">关闭</el-button>
        <el-button type="primary" @click="$router.push('/note/add/' + safeEncode(String(house.id)))">新增笔记</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import houseApi from '@/api/house'
import noteApi from '@/api/note'
import { formatDateTime } from '@/utils/format'
import { safeEncodeURI, safeEncode } from '@/utils/safeUrl'

const route = useRoute()
const loading = ref(false)
const house = ref({})

const notesVisible = ref(false)
const notesLoading = ref(false)
const notesList = ref([])
const notesPageNum = ref(1)
const notesPageSize = ref(10)
const notesTotal = ref(0)

//页面挂载自动加载房源详情
onMounted(async () => {
  loading.value = true
  try { 
    const res = await houseApi.detail(route.params.id); 
    house.value = res.data 
  } catch (e) {

   } finally { 
    loading.value = false 
  }
})

//打开笔记弹窗 openNotesDialog
async function openNotesDialog() {
  notesVisible.value = true
  notesPageNum.value = 1
  await loadNotes()
}

//加载当前房源关联笔记 loadNotes
async function loadNotes() {
  notesLoading.value = true
  try {
    const res = await noteApi.list({ houseId: house.value.id, pageNum: notesPageNum.value, pageSize: notesPageSize.value })
    notesList.value = res.data.records || []
    notesTotal.value = res.data.total || 0
  } catch (e) { } finally { notesLoading.value = false }
}

// 删除笔记 handleDeleteNote
async function handleDeleteNote(id) {
  try { await noteApi.delete(id); ElMessage.success('已删除'); loadNotes() } catch (e) { }
}

function getFirstImage(images) {
  const list = parseImages(images)
  return list.length > 0 ? list[0] : null
}

function getFirstImageUrl(images) {
  const first = getFirstImage(images)
  if (!first) return null
  if (typeof first === 'string') return first
  return first.url || ''
}

function parseImages(images) {
  if (!images) return []
  try { return typeof images === 'string' ? JSON.parse(images) : images } catch { return [] }
}

function stripHtml(html) {
  if (!html) return ''
  return html.replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim()
}
</script>

<style scoped>
.house-detail {
  max-width: 1000px;
  margin: 0 auto;
}

.image-gallery {
  display: flex;
  flex-wrap: wrap;
}

.desc-section {
  margin-top: 20px;
}

.desc-section h4 {
  font-weight: 600;
  margin-bottom: 8px;
  color: #303133;
}

.desc-section p {
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

.action-bar {
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 12px;
}
</style>
