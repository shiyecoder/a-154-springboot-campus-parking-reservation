import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Vite 配置文件 - 校园安停车位预约管理系统
export default defineConfig({
  plugins: [vue()],
  // 开发服务器配置
  server: {
    port: 5176, // 前端开发端口
    open: true, // 启动时自动打开浏览器
    // 代理配置 - 将 /api 请求转发到后端服务
    proxy: {
      '/api': {
        target: 'http://localhost:8082',
        changeOrigin: true,
      },
      '/uploads': {
        target: 'http://localhost:8082',
        changeOrigin: true,
      }
    }
  },
  // 路径别名配置
  resolve: {
    alias: {
      '@': '/src'
    }
  }
})
