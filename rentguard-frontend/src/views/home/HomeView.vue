<template>
  <div class="home-page">
    <!-- 1. Swiper轮播：平台四大功能介绍（静态前端数据） -->
    <div class="swiper-container">
      <!-- swiper核心配置：自动轮播、分页圆点、左右切换箭头、循环播放 -->
      <swiper
        :modules="modules"
        :slides-per-view="1"
        :loop="true"
        :autoplay="{ delay: 3500, disableOnInteraction: false }"
        :pagination="{ clickable: true, dynamicBullets: true }"
        :navigation="true"
        class="home-swiper"
      >
        <!-- 循环渲染轮播项，slides为前端写死静态数组 -->
        <swiper-slide v-for="slide in slides" :key="slide.title">
          <div class="swiper-slide-content" :style="{ background: slide.bg }">
            <!-- 文字介绍区域 -->
            <div class="slide-text">
              <h2>{{ slide.title }}</h2>
              <p>{{ slide.desc }}</p>
            </div>
            <!-- 动态图标组件 -->
            <div class="slide-icon">
              <el-icon :size="64" color="rgba(255,255,255,0.5)">
                <!-- :is动态渲染图标组件名称 -->
                <component :is="slide.icon" />
              </el-icon>
            </div>
          </div>
        </swiper-slide>
      </swiper>
    </div>

    <!-- 2. 数据统计卡片行：4个指标总览 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-inner">
            <!-- 彩色图标圆块 -->
            <div class="stat-icon" :style="{ background: card.color }">
              <el-icon :size="28" color="#fff">
                <component :is="card.icon" />
              </el-icon>
            </div>
            <!-- 指标名称+数值 -->
            <div class="stat-text">
              <div class="stat-label">{{ card.label }}</div>
              <div class="stat-value">{{ card.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 3. 双栏布局：左=最新房源表格  右=热门区域TOP8排行 -->
    <el-row :gutter="20">
      <!-- 左侧 14栅格：最新房源表格 -->
      <el-col :span="14">
        <el-card shadow="never" class="section-card">
          <template #header>
            <span class="card-header-title">最新房源</span>
          </template>
          <!-- 房源表格，loading加载遮罩、文本溢出省略 -->
          <el-table
            :data="latestHouses"
            stripe
            v-loading="loading" 
            empty-text="暂无房源"
            size="small"
          >
            <el-table-column prop="title" label="标题" show-overflow-tooltip min-width="160" />
            <el-table-column prop="district" label="区域" width="90" />
            <el-table-column prop="rent" label="月租金" width="100">
              <!-- 自定义单元格模板，拼接单位元 -->
              <template #default="{ row }">{{ row.rent }}元</template>
            </el-table-column>
            <el-table-column prop="houseType" label="户型" width="100" />
            <el-table-column prop="createTime" label="发布时间" width="170">
              <!-- 时间格式化工具渲染后端时间字段 -->
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <!-- 跳转房源详情动态路由 /house/detail/:id -->
                <el-button text type="primary" size="small" @click="$router.push('/house/detail/' + row.id)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右侧10栅格：热门区域排行 -->
      <el-col :span="10">
        <el-card shadow="never" class="section-card hot-card">
          <template #header><span class="card-header-title">热门区域 Top 8</span></template>
          <!-- 空数据提示 -->
          <div v-if="hotDistricts.length === 0" class="empty-tip">暂无数据</div>
          <!-- 循环排行条目 -->
          <div v-for="(item, i) in hotDistricts" :key="item.district" class="hot-item">
            <!-- 排名标签，前三名区分颜色 -->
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
// Element Plus内置图标
import { House, User, TrendCharts, Camera } from '@element-plus/icons-vue'
// 统计模块接口API
import statsApi from '@/api/statistics'
// 全局时间格式化工具
import { formatDateTime } from '@/utils/format'

// 引入swiper轮播组件与功能模块
import { Swiper, SwiperSlide } from 'swiper/vue'
import { Autoplay, Pagination, Navigation } from 'swiper/modules'
// 引入swiper基础样式、分页、箭头样式
import 'swiper/css'
import 'swiper/css/pagination'
import 'swiper/css/navigation'

// 注册swiper需要启用的功能模块
const modules = [Autoplay, Pagination, Navigation]

// ========== 静态轮播配置（前端写死，无需后端接口） ==========
const slides = [
  {
    title: 'RentGuard 租房避坑管理平台',
    desc: '一站式管理租房信息，智能识别房源截图，看房笔记随手记',
    icon: 'House',
    bg: 'linear-gradient(135deg, #409EFF 0%, #304156 100%)'
  },
  {
    title: 'OCR 智能识别中心',
    desc: '上传房源截图，自动提取地址、电话、租金信息，快速录入',
    icon: 'Camera',
    bg: 'linear-gradient(135deg, #67C23A 0%, #304156 100%)'
  },
  {
    title: '房源管理',
    desc: '新增、编辑、删除房源，分页查询、条件筛选、Excel 一键导出',
    icon: 'House',
    bg: 'linear-gradient(135deg, #E6A23C 0%, #304156 100%)'
  },
  {
    title: '数据统计分析',
    desc: '近7天房源增长趋势、区域房租分析、房型占比、OCR使用统计',
    icon: 'TrendCharts',
    bg: 'linear-gradient(135deg, #F56C6C 0%, #304156 100%)'
  }
]

// ========== 页面响应式数据（后端接口回填） ==========
// 表格加载状态
const loading = ref(false)
// 四大统计指标卡片，默认数值0
const statCards = ref([
  { label: '房源总数', value: 0, icon: House, color: '#409EFF' },
  { label: '用户总数', value: 0, icon: User, color: '#67C23A' },
  { label: '本月新增', value: 0, icon: TrendCharts, color: '#E6A23C' },
  { label: 'OCR次数', value: 0, icon: Camera, color: '#F56C6C' }
])
// 最新房源列表
const latestHouses = ref([])
// 热门区域排行数据
const hotDistricts = ref([])

/**
 * 加载首页全部统计数据
 */
async function loadData() {
  loading.value = true
  try {
    // 调用首页统计接口，axios自动携带token鉴权
    const res = await statsApi.home()
    const d = res.data
    // 回填四大统计数字
    if (d.stats) {
      statCards.value[0].value = d.stats.totalHouses || 0
      statCards.value[1].value = d.stats.totalUsers || 0
      statCards.value[2].value = d.stats.monthNewHouses || 0
      statCards.value[3].value = d.stats.totalOcrRecords || 0
    }
    // 回填房源表格、区域排行
    latestHouses.value = d.latestHouses || []
    hotDistricts.value = d.hotDistricts || []
  } catch (e) {
    // 接口异常控制台打印日志，axios拦截器全局弹窗报错
    console.error('HomeView loadData failed:', e)
  } finally {
    // 无论成功失败关闭表格loading
    loading.value = false
  }
}

// 页面挂载完成自动拉取首页数据
onMounted(loadData)
</script>

<style lang="stylus" scoped>
// 全局页面内边距混合宏
.home-page
  section-padding()

// ====================== 轮播样式 ======================
.swiper-container
  margin-bottom $spacing-lg   // 1.5rem

.home-swiper
  border-radius $radius-lg
  overflow hidden
  box-shadow $shadow-base

  .swiper-slide-content
    display flex
    align-items center
    justify-content space-between
    padding 2.5rem 3rem
    min-height 180px
    color #fff

  .slide-text
    h2
      font-size 1.375rem
      font-weight 700
      margin-bottom $spacing-sm
    p
      font-size $font-size-base
      opacity 0.85
      line-height 1.6

  .slide-icon
    opacity 0.5

// ====================== 统计卡片区域 ======================
.stats-row
  margin-bottom $spacing-lg

.stat-card
  hover-lift() // hover上浮动画混合宏
  cursor default

  :deep(.el-card__body)
    padding 1.25rem

.stat-inner
  display flex
  align-items center
  gap $spacing-md

.stat-icon
  width 3.5rem
  height 3.5rem
  border-radius $radius-base
  flex-center() // 水平垂直居中混合宏
  flex-shrink 0

.stat-label
  font-size $font-size-sm
  color $text-secondary
  margin-bottom 0.25rem

.stat-value
  font-size 1.75rem
  font-weight 700
  color $text-primary

// ====================== 内容通用卡片 ======================
.section-card
  .card-header-title
    font-weight 600
    font-size $font-size-lg
    color $text-primary

.hot-card
  height 100%

// ====================== 热门区域排行条目 ======================
.hot-item
  display flex
  align-items center
  padding 0.75rem 0
  border-bottom 1px solid $border-lighter
  transition $transition-base

  &:last-child
    border-bottom none

  &:hover
    background $border-extra-light
    margin 0 -1.25rem
    padding-left 1.25rem
    padding-right 1.25rem
    border-radius $radius-sm

// 排名标签基础样式
.hot-rank
  width 1.5rem
  height 1.5rem
  border-radius $radius-sm
  text-align center
  line-height 1.5rem
  font-size $font-size-xs
  font-weight 700
  color #fff
  background $info
  margin-right 0.75rem
  flex-shrink 0

  // 前三名特殊颜色
  &.rank-1
    background $danger
  &.rank-2
    background $warning
  &.rank-3
    background $primary

.hot-name
  flex 1 // 自动占满剩余宽度
  font-size $font-size-base
  color $text-primary
  text-ellipsis() // 文字超出省略混合宏

.hot-count
  font-size $font-size-sm
  color $text-secondary
  margin-right 0.75rem

.hot-rent
  font-size $font-size-sm
  color $warning
  font-weight 600

// 空数据占位提示
.empty-tip
  text-align center
  color $text-placeholder
  padding 3rem 0
</style>