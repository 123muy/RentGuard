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
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/login/LoginView.vue"),
    meta: { title: "登录", noAuth: true }
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("@/views/register/RegisterView.vue"),
    meta: { title: "注册", noAuth: true }
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (!to.meta.noAuth && !userStore.isLoggedIn) {
    next("/login")
  } else if (to.meta.noAuth && userStore.isLoggedIn) {
    next("/home")
  } else {
    next()
  }
})

export default router