// 导入全局axios请求实例（带请求/响应拦截器、自动携带token）
import request from "@/utils/request"

// 默认导出一个对象，包含所有统计相关接口方法
export default {
  // 首页聚合数据接口（HomeView首页使用）
  home: () => request.get("/home"),
  // 全量统计总数据
  all: () => request.get("/statistics"),
  // 仪表盘看板数据
  dashboard: () => request.get("/statistics/dashboard"),
  // 房源增长趋势接口（折线图）
  trend: () => request.get("/statistics/trend"),
  // 各区域平均租金接口（柱状图）
  districtRent: () => request.get("/statistics/district-rent"),
  // 户型占比接口（饼图）
  houseTypeRatio: () => request.get("/statistics/house-type-ratio"),
  // OCR识别使用次数统计
  ocrUsage: () => request.get("/statistics/ocr-usage")
}