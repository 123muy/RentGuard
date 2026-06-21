import request from "@/utils/request"

export default {
  home: () => request.get("/home"),
  all: () => request.get("/statistics"),
  dashboard: () => request.get("/statistics/dashboard"),
  trend: () => request.get("/statistics/trend"),
  districtRent: () => request.get("/statistics/district-rent"),
  houseTypeRatio: () => request.get("/statistics/house-type-ratio"),
  ocrUsage: () => request.get("/statistics/ocr-usage")
}