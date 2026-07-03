// === RentGuard 前端入口 ===
// 技术栈：Vue3 + Element Plus + Pinia + Vue Router + Axios
// 样式方案：Stylus 预编译 + 部分 REM 单位
import '@/styles/common.styl'                     // Stylus 全局公共样式

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import CKEditor from '@ckeditor/ckeditor5-vue'

import App from './App.vue'
import router from './router'

// 创建 Vue 应用
const app = createApp(App)

// 注册 Pinia（状态管理）
app.use(createPinia())

// 注册 Element Plus（UI组件库，中文语言）
app.use(ElementPlus, { locale: zhCn })

// 注册 CKEditor5 富文本编辑器组件
app.use(CKEditor)

// 注册所有 Element Plus 图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册路由
app.use(router)

app.mount('#app')
