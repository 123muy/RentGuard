import { createRouter, createWebHistory } from "vue-router"
import { useUserStore } from "@/stores/user"

const routes = [
  {
    path: "/",
    component: () => import("@/layouts/MainLayout.vue"),
    children: [
      { path: "", redirect: "/home" },
      { path: "home", name: "Home", component: () => import("@/views/home/HomeView.vue"), meta: { title: "首页" } },
      { path: "house", name: "HouseList", component: () => import("@/views/house/HouseListView.vue"), meta: { title: "房源列表" } },
      { path: "house/add", name: "HouseAdd", component: () => import("@/views/house/HouseAddView.vue"), meta: { title: "新增房源" } },
      { path: "house/edit/:id", name: "HouseEdit", component: () => import("@/views/house/HouseEditView.vue"), meta: { title: "编辑房源" } },
      { path: "house/detail/:id", name: "HouseDetail", component: () => import("@/views/house/HouseDetailView.vue"), meta: { title: "房源详情" } },
      { path: "ocr", name: "OcrCenter", component: () => import("@/views/ocr/OcrCenterView.vue"), meta: { title: "OCR识别中心" } },
      { path: "note", name: "NoteList", component: () => import("@/views/note/NoteListView.vue"), meta: { title: "看房笔记" } },
      { path: "note/add/:houseId?", name: "NoteAdd", component: () => import("@/views/note/NoteAddView.vue"), meta: { title: "新增笔记" } },
      { path: "note/detail/:id", name: "NoteDetail", component: () => import("@/views/note/NoteDetailView.vue"), meta: { title: "笔记详情" } },
      { path: "file", name: "FileCenter", component: () => import("@/views/file/FileCenterView.vue"), meta: { title: "文件中心" } },
      { path: "statistics", name: "Statistics", component: () => import("@/views/statistics/StatisticsView.vue"), meta: { title: "数据统计" } },
      { path: "log", name: "OperationLog", component: () => import("@/views/log/OperationLogView.vue"), meta: { title: "操作日志" } },
      { path: "profile", name: "Profile", component: () => import("@/views/login/ProfileView.vue"), meta: { title: "个人中心" } }
    ]
  },
  // 登录页面：免登录路由 meta.noAuth = true
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/login/LoginView.vue"),
    meta: { title: "登录", noAuth: true }
  },
  // 注册页面：免登录路由
  {
    path: "/register",
    name: "Register",
    component: () => import("@/views/register/RegisterView.vue"),
    meta: { title: "注册", noAuth: true }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(), // 使用HTML5历史模式，地址不带#哈希符号
  routes // 传入上面定义的路由规则
})

// 全局前置路由守卫：每次页面跳转前执行，鉴权核心逻辑
router.beforeEach((to, from, next) => {
  // 获取用户仓库，读取登录状态
  const userStore = useUserStore()
  // 情况1：目标页面需要登录 && 当前未登录 → 强制跳登录页
  if (!to.meta.noAuth && !userStore.isLoggedIn) {
    next("/login")
  }
  // 情况2：目标页面是登录/注册页（免登录页）&& 用户已经登录 → 直接跳首页，防止重复登录
  else if (to.meta.noAuth && userStore.isLoggedIn) {
    next("/home")
  }
  // 情况3：合法放行，正常跳转目标页面
  else {
    next()
  }
})

export default router