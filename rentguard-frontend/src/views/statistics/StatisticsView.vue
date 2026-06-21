<template>
  <div class="statistics-page">
    <h2 class="page-title">数据统计</h2>

    <!-- 仪表盘卡片 -->
    <el-row :gutter="16" class="dashboard-row">
      <el-col :span="6" v-for="card in dashboardCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="card-inner">
            <div class="card-icon" :style="{ background: card.color }">
              <el-icon :size="28" color="#fff"><component :is="card.icon" /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-label">{{ card.label }}</div>
              <div class="card-value">{{ card.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16">
      <!-- 近7天房源增长趋势 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>近7天房源增长趋势</template>
          <v-chart :option="houseTrendOption" autoresize style="height:350px" />
        </el-card>
      </el-col>

      <!-- OCR使用次数统计 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>OCR使用次数统计（近7天）</template>
          <v-chart :option="ocrUsageOption" autoresize style="height:350px" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <!-- 区域房租分析 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>区域房租分析（平均租金 Top 10）</template>
          <v-chart :option="districtRentOption" autoresize style="height:400px" />
        </el-card>
      </el-col>

      <!-- 房型占比 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>房型占比</template>
          <v-chart :option="houseTypeRatioOption" autoresize style="height:400px" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { House, User, TrendCharts, Camera } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import {
  TitleComponent, TooltipComponent, LegendComponent,
  GridComponent
} from 'echarts/components'
import statsApi from '@/api/statistics'

// Register ECharts components
use([CanvasRenderer, LineChart, BarChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

// ========== Dashboard Cards ==========
const dashboardCards = ref([
  { label: '房源总数', value: 0, icon: House, color: '#409EFF' },
  { label: '用户总数', value: 0, icon: User, color: '#67C23A' },
  { label: '今日新增', value: 0, icon: TrendCharts, color: '#E6A23C' },
  { label: 'OCR次数', value: 0, icon: Camera, color: '#F56C6C' }
])

// ========== Chart Configs ==========
const houseTrendOption = computed(() => buildTrendChart(houseTrendData.value, '房源数', '#409EFF'))
const ocrUsageOption = computed(() => buildTrendChart(ocrUsageData.value, '识别次数', '#67C23A'))
const districtRentOption = computed(() => buildDistrictChart(districtRentData.value))
const houseTypeRatioOption = computed(() => buildPieChart(houseTypeRatioData.value))

// ========== Raw Data ==========
const houseTrendData = ref([])
const ocrUsageData = ref([])
const districtRentData = ref([])
const houseTypeRatioData = ref([])

// ========== Load Data ==========
async function loadStats() {
  try {
    const res = await statsApi.all()
    const data = res.data

    // Dashboard: match backend DashboardVo field names
    if (data.dashboard) {
      dashboardCards.value[0].value = data.dashboard.houseCount || 0
      dashboardCards.value[1].value = data.dashboard.userCount || 0
      dashboardCards.value[2].value = data.dashboard.todayHouseCount || 0
      dashboardCards.value[3].value = data.dashboard.ocrCount || 0
    }

    // Trend data: match backend keys
    houseTrendData.value = data.trend || []
    ocrUsageData.value = data.ocrUsage || []
    districtRentData.value = data.districtRent || []
    houseTypeRatioData.value = data.houseTypeRatio || []

  } catch (error) {
    console.error('Failed to load statistics:', error)
  }
}

// ========== Chart Builders ==========

/** Line trend chart */
function buildTrendChart(data, seriesName, color) {
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(d => d.date),
      axisLine: { lineStyle: { color: '#ccc' } }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false }
    },
    series: [{
      name: seriesName,
      type: 'line',
      data: data.map(d => d.count),
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      itemStyle: { color },
      areaStyle: { color: toRgba(color, 0.15) }
    }]
  }
}

/** District rent bar chart */
function buildDistrictChart(data) {
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(d => d.district),
      axisLabel: { rotate: 30 }
    },
    yAxis: {
      type: 'value',
      name: '租金（元）',
      axisLabel: { formatter: '{value}' }
    },
    series: [
      {
        name: '平均租金',
        type: 'bar',
        data: data.map(d => d.avgRent),
        itemStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#409EFF' },
              { offset: 1, color: '#79bbff' }
            ]
          },
          borderRadius: [6, 6, 0, 0]
        },
        barWidth: '50%'
      },
      {
        name: '最低租金',
        type: 'bar',
        data: data.map(d => d.minRent || 0),
        itemStyle: { color: '#a0cfff' },
        barWidth: '50%'
      }
    ],
    legend: { data: ['平均租金', '最低租金'], bottom: 0 }
  }
}

/** House type ratio pie chart */
function buildPieChart(data) {
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} 套 ({d}%)' },
    legend: { type: 'scroll', orient: 'vertical', right: 10, top: 20 },
    series: [{
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      data: data.map(d => ({ name: d.houseType, value: d.count }))
    }]
  }
}

/** Hex to rgba */
function toRgba(hex, alpha) {
  const r = parseInt(hex.slice(1, 3), 16)
  const g = parseInt(hex.slice(3, 5), 16)
  const b = parseInt(hex.slice(5, 7), 16)
  return 'rgba(' + r + ',' + g + ',' + b + ',' + alpha + ')'
}

onMounted(() => {
  loadStats()
  // Auto-refresh every 5 minutes
  setInterval(loadStats, 5 * 60 * 1000)
})
</script>

<style scoped>
.statistics-page {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #409EFF;
}

.dashboard-row {
  margin-bottom: 16px;
}

.stat-card {
  cursor: default;
}

.stat-card :deep(.el-card__body) {
  padding: 18px 20px;
}

.card-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.card-info {
  flex: 1;
}

.card-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.card-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

.chart-card {
  height: 100%;
}

.chart-card :deep(.el-card__header) {
  font-weight: 600;
  font-size: 14px;
  padding: 12px 16px;
}

.chart-card :deep(.el-card__body) {
  padding: 8px;
}
</style>