import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// 用于 Stylus additionalData 的绝对路径（正斜杠）
const stylusVars = resolve(__dirname, 'src/styles/variables.styl').replace(/\\/g, '/')
const stylusMixins = resolve(__dirname, 'src/styles/mixins.styl').replace(/\\/g, '/')

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  // CSS 预处理器配置：Stylus 全局注入变量和 mixins
  // 每个 <style lang="stylus"> 自动获得变量和 mixin 定义
  css: {
    preprocessorOptions: {
      stylus: {
        additionalData: `@require '${stylusVars}'
@require '${stylusMixins}'
`
      }
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8888',
        changeOrigin: true
      }
    },
    // 关闭 Vite 的 URI malformed 错误遮罩
    hmr: {
      overlay: false
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false
  }
})
