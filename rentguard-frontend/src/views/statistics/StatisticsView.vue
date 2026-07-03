<template>
  <!-- 统计页面外层容器 -->
  <div class="statistics-page">
    <h2 class="page-title">数据统计</h2>

    <!-- 顶部数字仪表盘卡片行，栅格间距16px -->
    <el-row :gutter="16" class="dashboard-row">
      <!-- 循环渲染4个统计卡片，每行4列 -->
      <el-col :span="6" v-for="card in dashboardCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="card-inner">
            <!-- 左侧彩色图标容器 -->
            <div class="card-icon" :style="{ background: card.color }">
              <el-icon :size="28" color="#fff">
                <!-- 动态渲染图标组件 -->
                <component :is="card.icon" />
              </el-icon>
            </div>
            <!-- 右侧标题+数值 -->
            <div class="card-info">
              <div class="card-label">{{ card.label }}</div>
              <div class="card-value">{{ card.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第一行图表：折线图双列布局 -->
    <el-row :gutter="16">
      <!-- 近7天房源增长趋势折线图 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>近7天房源增长趋势</template>
          <!-- 自适应ECharts图表，高度350px -->
          <v-chart :option="houseTrendOption" autoresize style="height:350px" />
        </el-card>
      </el-col>

      <!-- OCR识别次数折线图 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>OCR使用次数统计（近7天）</template>
          <v-chart :option="ocrUsageOption" autoresize style="height:350px" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行图表：柱状图+饼图 -->
    <el-row :gutter="16" style="margin-top:16px">
      <!-- 区域平均租金柱状图 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>区域房租分析（平均租金 Top 10）</template>
          <v-chart :option="districtRentOption" autoresize style="height:400px" />
        </el-card>
      </el-col>

      <!-- 房型占比环形饼图 -->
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

// 全局注册ECharts必须使用的渲染器、图表、组件
use([CanvasRenderer, LineChart, BarChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

// ========== 顶部4个仪表盘卡片配置 ==========
const dashboardCards = ref([
  { label: '房源总数', value: 0, icon: House, color: '#409EFF' },
  { label: '用户总数', value: 0, icon: User, color: '#67C23A' },
  { label: '今日新增', value: 0, icon: TrendCharts, color: '#E6A23C' },
  { label: 'OCR次数', value: 0, icon: Camera, color: '#F56C6C' }
])

// ========== 图表配置计算属性（数据变化自动重渲染图表） ==========
// 房源趋势折线图配置
const houseTrendOption = computed(() => buildTrendChart(houseTrendData.value, '房源数', '#409EFF'))
// OCR使用趋势折线图配置
const ocrUsageOption = computed(() => buildTrendChart(ocrUsageData.value, '识别次数', '#67C23A'))
// 区域租金柱状图配置
const districtRentOption = computed(() => buildDistrictChart(districtRentData.value))
// 房型占比饼图配置
const houseTypeRatioOption = computed(() => buildPieChart(houseTypeRatioData.value))

// ========== 后端原始响应数据（默认空数组） ==========
const houseTrendData = ref([])       // 近7天房源每日增量
const ocrUsageData = ref([])         // 近7天OCR每日识别次数
const districtRentData = ref([])     // 各区域租金统计
const houseTypeRatioData = ref([])   // 各房型房源数量占比

// ========== 加载全部统计数据主函数 ==========
async function loadStats() {
  try {
    // 调用统计接口，一次性获取全部统计数据
    const res = await statsApi.all()
    const data = res.data

    // 赋值顶部数字卡片
    if (data.dashboard) {
      dashboardCards.value[0].value = data.dashboard.houseCount || 0       // 总房源
      dashboardCards.value[1].value = data.dashboard.userCount || 0       // 总用户
      dashboardCards.value[2].value = data.dashboard.todayHouseCount || 0  // 今日新增房源
      dashboardCards.value[3].value = data.dashboard.ocrCount || 0        // 累计OCR识别次数
    }

    // 赋值各类图表原始数据
    houseTrendData.value = data.trend || []
    ocrUsageData.value = data.ocrUsage || []
    districtRentData.value = data.districtRent || []
    houseTypeRatioData.value = data.houseTypeRatio || []

  } catch (error) {
    // 捕获接口请求失败，打印控制台日志
    console.error('Failed to load statistics:', error)
  }
}

// ========== 图表配置生成工具函数 ==========

/**
 * 生成折线趋势图通用配置
 * @param {Array} data 后端日期+数量数组
 * @param {String} seriesName 图例名称
 * @param {String} color 线条主题色
 * @returns ECharts完整option配置
 */
function buildTrendChart(data, seriesName, color) {
  return {
    tooltip: { trigger: 'axis' }, // 鼠标悬浮坐标轴触发提示框
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }, // 图表边距自适应
    xAxis: {
      type: 'category',
      data: data.map(d => d.date), // X轴：日期
      axisLine: { lineStyle: { color: '#ccc' } }
    },
    yAxis: {
      type: 'value',
      minInterval: 1, // Y轴最小刻度间隔1，保证整数
      axisLine: { show: false }
    },
    series: [{
      name: seriesName,
      type: 'line',
      data: data.map(d => d.count), // Y轴：每日数量
      smooth: true, // 平滑曲线
      symbol: 'circle', // 数据点圆点
      symbolSize: 8,
      itemStyle: { color },
      areaStyle: { color: toRgba(color, 0.15) } // 线下渐变填充
    }]
  }
}

/**
 * 生成区域租金双柱状图配置
 * @param {Array} data 区域、平均租金、最低租金数组
 * @returns ECharts完整option
 */
function buildDistrictChart(data) {
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(d => d.district), // X轴：区域名称
      axisLabel: { rotate: 30 } // 文字旋转防止重叠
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
          borderRadius: [6, 6, 0, 0] // 柱状顶部圆角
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

/**
 * 生成房型占比环形饼图配置
 * @param {Array} data 房型、数量数组
 * @returns ECharts完整option
 */
function buildPieChart(data) {
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} 套 ({d}%)' }, // 悬浮显示名称、数量、百分比
    legend: { type: 'scroll', orient: 'vertical', right: 10, top: 20 }, // 右侧垂直图例
    series: [{
      type: 'pie',
      radius: ['45%', '75%'], // 环形内外半径，做成空心饼图
      center: ['40%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' } // 选中块放大文字
      },
      data: data.map(d => ({ name: d.houseType, value: d.count }))
    }]
  }
}

/**
 * 十六进制颜色转RGBA透明色（用于折线图填充渐变）
 * @param {String} hex #xxxxxx 颜色值
 * @param {Number} alpha 透明度 0~1
 * @returns rgba字符串
 */
function toRgba(hex, alpha) {
  const r = parseInt(hex.slice(1, 3), 16)
  const g = parseInt(hex.slice(3, 5), 16)
  const b = parseInt(hex.slice(5, 7), 16)
  return 'rgba(' + r + ',' + g + ',' + b + ',' + alpha + ')'
}

// 页面挂载完成后加载统计数据
onMounted(() => {
  loadStats()
  // 定时任务：每5分钟自动刷新一次统计数据
  setInterval(loadStats, 5 * 60 * 1000)
})
</script>

<style scoped>
/* 页面整体容器 */
.statistics-page {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

/* 页面标题样式 */
.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #409EFF;
}

/* 仪表盘卡片行下边距 */
.dashboard-row {
  margin-bottom: 16px;
}

.stat-card {
  cursor: default;
}
/* 穿透scoped修改卡片内部内边距 */
.stat-card :deep(.el-card__body) {
  padding: 18px 20px;
}

/* 卡片内部弹性布局：图标+文字左右排列 */
.card-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 左侧彩色图标方块 */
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
/* 卡片小标题 */
.card-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}
/* 卡片核心大数字 */
.card-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

/* 图表卡片高度自适应 */
.chart-card {
  height: 100%;
}
/* 图表卡片头部标题样式 */
.chart-card :deep(.el-card__header) {
  font-weight: 600;
  font-size: 14px;
  padding: 12px 16px;
}
/* 图表区域内边距缩小 */
.chart-card :deep(.el-card__body) {
  padding: 8px;
}
</style>