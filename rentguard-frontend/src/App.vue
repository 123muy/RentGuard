<template>
  <router-view />
</template>

<script setup>
// App 根组件：路由视图容器
// WebSocket 连接由 MainLayout 统一管理
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
html, body, #app { height: 100%; font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Microsoft YaHei", Arial, sans-serif; }
.el-container { min-height: 100vh; }
</style>
