<template>
  <div class="house-list">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="标题/地址" clearable style="width:180px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="区域">
          <el-input v-model="query.district" placeholder="区域" clearable style="width:130px" />
        </el-form-item>
        <el-form-item label="租金">
          <el-input v-model="query.minRent" placeholder="最低" clearable style="width:90px" />
          <span style="margin:0 4px">-</span>
          <el-input v-model="query.maxRent" placeholder="最高" clearable style="width:90px" />
        </el-form-item>
        <el-form-item label="户型">
          <el-input v-model="query.houseType" placeholder="如:2室1厅" clearable style="width:130px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:100px">
            <el-option label="上架" :value="1" /><el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" icon="Download" @click="handleExport">导出Excel</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" style="margin-top:16px">
      <template #header>
        <span style="font-weight:600">房源列表</span>
        <el-button type="primary" size="small" icon="Plus" style="float:right" @click="$router.push('/house/add')">新增房源</el-button>
      </template>
      <el-table :data="tableData" stripe v-loading="loading" empty-text="暂无数据">
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="district" label="区域" width="90" />
        <el-table-column prop="rent" label="月租金" width="100"><template #default="{ row }">{{ row.rent }}元</template></el-table-column>
        <el-table-column prop="area" label="面积" width="80"><template #default="{ row }">{{ row.area }}㎡</template></el-table-column>
        <el-table-column prop="houseType" label="户型" width="100" />
        <el-table-column prop="decoration" label="装修" width="70" />
        <el-table-column prop="viewCount" label="浏览" width="70" />
        <el-table-column label="状态" width="70"><template #default="{ row }"><el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'上架':'下架' }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="170"><template #default="{ row }">{{ formatDateTime(row.createTime) }}</template></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="$router.push(`/house/detail/${row.id}`)">详情</el-button>
            <el-button text type="warning" size="small" @click="$router.push(`/house/edit/${row.id}`)">编辑</el-button>
            <el-popconfirm title="确定删除?" @confirm="handleDelete(row.id)">
              <template #reference><el-button text type="danger" size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top:16px;text-align:right">
        <el-pagination
          v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next"
          @size-change="handleSearch" @current-change="handleSearch"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, Plus } from '@element-plus/icons-vue'
import houseApi from '@/api/house'
import { formatDateTime } from '@/utils/format'
import { safeEncode } from '@/utils/safeUrl'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', district: '', minRent: '', maxRent: '', houseType: '', status: '', sortField: 'create_time', sortOrder: 'desc' })

async function handleSearch() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.minRent) delete params.minRent
    if (!params.maxRent) delete params.maxRent
    if (!params.status && params.status !== 0) delete params.status
    const res = await houseApi.list(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {} finally { loading.value = false }
}

function handleReset() {
  Object.assign(query, { pageNum: 1, pageSize: 10, keyword: '', district: '', minRent: '', maxRent: '', houseType: '', status: '', sortField: 'create_time', sortOrder: 'desc' })
  handleSearch()
}

async function handleDelete(id) {
  try { await houseApi.delete(id); ElMessage.success('已删除'); handleSearch() } catch (e) {}
}

async function handleExport() {
  try {
    const params = { ...query }
    if (!params.minRent) delete params.minRent
    if (!params.maxRent) delete params.maxRent
    if (!params.status && params.status !== 0) delete params.status
    // P0修复：blob响应直接返回，不再需要new Blob([res])
    const blob = await houseApi.export(params)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a'); a.href = url; a.download = '房源导出.xlsx'; a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) { ElMessage.error('导出失败') }
}

onMounted(handleSearch)
</script>

<style scoped>
.house-list { max-width: 1400px; margin: 0 auto; }
.search-card :deep(.el-form-item) { margin-bottom: 0; }
</style>
