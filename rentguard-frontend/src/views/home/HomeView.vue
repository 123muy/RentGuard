<template>
  <div class="home-page">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-inner">
            <div class="stat-icon" :style="{ background: card.color }">
              <el-icon :size="24" color="#fff"><component :is="card.icon" /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-label">{{ card.label }}</div>
              <div class="stat-value">{{ card.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 最新房源 -->
      <el-col :span="14">
        <el-card shadow="never">
          <template #header><span style="font-weight:600">最新房源</span></template>
          <el-table :data="latestHouses" stripe v-loading="loading" empty-text="暂无房源" size="small">
            <el-table-column prop="title" label="标题" show-overflow-tooltip min-width="160" />
            <el-table-column prop="district" label="区域" width="90" />
            <el-table-column prop="rent" label="月租金" width="100">
              <template #default="{ row }">{{ row.rent }}元</template>
            </el-table-column>
            <el-table-column prop="houseType" label="户型" width="100" />
            <el-table-column prop="createTime" label="发布时间" width="170">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button text type="primary" size="small" @click="$router.push('/house/detail/' + row.id)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 热门区域 -->
      <el-col :span="10">
        <el-card shadow="never" class="hot-card">
          <template #header><span style="font-weight:600">热门区域 Top 8</span></template>
          <div v-if="hotDistricts.length === 0" class="empty-tip">暂无数据</div>
          <div v-for="(item, i) in hotDistricts" :key="item.district" class="hot-item">
            <span class="hot-rank" :class="'rank-' + (i + 1)">{{ i + 1 }}</span>
            <span class="hot-name">{{ item.district }}</span>
            <span class="hot-count">{{ item.houseCount }}套</span>
            <span class="hot-rent">均价{{ item.avgRent }}元</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { House, User, TrendCharts, Camera } from '@element-plus/icons-vue'
import statsApi from '@/api/statistics'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const statCards = ref([
  { label: '房源总数', value: 0, icon: House, color: '#409EFF' },
  { label: '用户总数', value: 0, icon: User, color: '#67C23A' },
  { label: '本月新增', value: 0, icon: TrendCharts, color: '#E6A23C' },
  { label: 'OCR次数', value: 0, icon: Camera, color: '#F56C6C' }
])
const latestHouses = ref([])
const hotDistricts = ref([])

async function loadData() {
  loading.value = true
  try {
    const res = await statsApi.home()
    const d = res.data
    if (d.stats) {
      statCards.value[0].value = d.stats.totalHouses || 0
      statCards.value[1].value = d.stats.totalUsers || 0
      statCards.value[2].value = d.stats.monthNewHouses || 0
      statCards.value[3].value = d.stats.totalOcrRecords || 0
    }
    latestHouses.value = d.latestHouses || []
    hotDistricts.value = d.hotDistricts || []
  } catch (e) {
    console.error('HomeView loadData failed:', e)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.home-page { max-width: 1400px; margin: 0 auto; }
.stats-row { margin-bottom: 16px; }
.stat-card :deep(.el-card__body) { padding: 18px; }
.stat-inner { display: flex; align-items: center; gap: 14px; }
.stat-icon { width: 48px; height: 48px; border-radius: 10px; display: flex; align-items: center; justify-content: center; }
.stat-label { font-size: 13px; color: #909399; }
.stat-value { font-size: 24px; font-weight: 700; color: #303133; margin-top: 2px; }
.hot-item { display: flex; align-items: center; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
.hot-rank { width: 22px; height: 22px; border-radius: 4px; text-align: center; line-height: 22px; font-size: 12px; font-weight: 700; color: #fff; background: #909399; margin-right: 10px; }
.hot-rank.rank-1 { background: #F56C6C; } .hot-rank.rank-2 { background: #E6A23C; } .hot-rank.rank-3 { background: #409EFF; }
.hot-name { flex: 1; font-size: 14px; color: #303133; }
.hot-count { font-size: 13px; color: #909399; margin-right: 10px; }
.hot-rent { font-size: 13px; color: #E6A23C; font-weight: 500; }
.empty-tip { text-align: center; color: #c0c4cc; padding: 40px 0; }
</style>