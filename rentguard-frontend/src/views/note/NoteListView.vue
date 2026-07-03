<template>
  <div class="note-list">
    <el-card shadow="never">
      <template #header>
        <span style="font-weight:600">看房笔记</span>
        <el-button 
          type="primary" 
          size="small" 
          icon="Plus" 
          style="float:right"
          @click="$router.push('/note/add')"
        >
          新增笔记
        </el-button>
      </template>

      <el-table :data="noteList" stripe v-loading="loading" empty-text="暂无笔记">
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        
        <!-- [问题2] 新增关联房源列 -->
        <el-table-column label="关联房源" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.houseTitle">
              {{ row.houseTitle }}
              <span v-if="row.houseDistrict"
                style="color:#909399;font-size:12px"> | {{ row.houseDistrict }}
              </span>
            </span>
            <span v-else style="color:#c0c4cc">未关联房源</span>
          </template>
        </el-table-column>

        <!-- [问题2] 内容摘要使用后端返回的summary字段 -->
        <el-table-column prop="summary" label="内容摘要" min-width="220" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="$router.push(`/note/detail/${row.id}`)">查看</el-button>
            <el-popconfirm title="确定删除?" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button text type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import noteApi from '@/api/note'
import { formatDateTime } from '@/utils/format'

const loading = ref(false), noteList = ref([]), pageNum = ref(1), pageSize = ref(10), total = ref(0)

function handleSizeChange() {
  pageNum.value = 1
  loadNotes()
}

function handleCurrentChange() {
  loadNotes()
}

async function loadNotes() {
  loading.value = true
  try { 
    const res = await noteApi.list({ pageNum: pageNum.value, pageSize: pageSize.value }); 
    noteList.value = res.data.records || []; 
    total.value = res.data.total || 0 
  } catch (e) {

   } finally { 
    loading.value = false 
  }
}

async function handleDelete(id) { 
  try { 
    await noteApi.delete(id); 
    loadNotes() 
  } catch (e) {

   } 
}
onMounted(loadNotes)
</script>

<style scoped>
.note-list {
  max-width: 1100px;
  margin: 0 auto;
}

.pagination-wrapper {
  margin-top: 1rem;
  display: flex;
  justify-content: flex-end;
}
</style>
