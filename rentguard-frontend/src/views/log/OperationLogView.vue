<template>
  <div class="log-page">
    <el-card shadow="never">
      <template #header><span style="font-weight:600">操作日志</span></template>
      <el-table :data="logList" stripe v-loading="loading" empty-text="暂无日志">
        <el-table-column type="index" label="#" width="55" />
        <el-table-column prop="username" label="用户" width="100" />
        <el-table-column prop="operation" label="操作类型" width="140"><template #default="{ row }"><el-tag size="small">{{ row.operation }}</el-tag></template></el-table-column>
        <el-table-column prop="method" label="请求方法" width="180" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="130" />
        <el-table-column prop="duration" label="耗时" width="80"><template #default="{ row }">{{ row.duration }}ms</template></el-table-column>
        <el-table-column prop="result" label="结果" width="80"><template #default="{ row }"><el-tag :type="row.result==='成功'?'success':'danger'" size="small">{{ row.result }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="时间" width="170"><template #default="{ row }">{{ formatDateTime(row.createTime) }}</template></el-table-column>
      </el-table>
      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="pageNum" :page-size="pageSize" :total="total" layout="total,prev,pager,next" @current-change="loadLogs" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import logApi from '@/api/log'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const logList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

async function loadLogs() {
  loading.value = true
  try {
    const res = await logApi.list({ pageNum: pageNum.value, pageSize: pageSize.value })
    logList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {} finally { loading.value = false }
}

onMounted(loadLogs)
</script>

<style scoped>.log-page { max-width: 1200px; margin: 0 auto; }</style>
