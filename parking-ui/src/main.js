import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import { formatDate } from './utils/dateFormat'
import './styles/global.css'

// 创建 Vue 应用实例
const app = createApp(App)

// 创建 Pinia 状态管理实例
const pinia = createPinia()

// 注册 Element Plus 所有图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册全局时间格式化方法，可在模板中通过 $formatDate 调用
app.config.globalProperties.$formatDate = formatDate

// 使用插件
app.use(pinia)       // 状态管理
app.use(router)      // 路由
app.use(ElementPlus, {
  locale: zhCn,      // Element Plus 中文语言包
})

// 挂载应用到 #app 节点
app.mount('#app')
