import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

/**
 * Axios 请求实例
 * 统一配置基础地址、超时时间、请求/响应拦截器
 */
const request = axios.create({
  baseURL: '', // 通过 vite proxy 代理，无需设置 baseURL
  timeout: 15000, // 请求超时时间：15秒
})

/**
 * 请求拦截器
 * 在每个请求发送前，自动从 localStorage 读取 token 并添加到请求头
 */
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      // 将 token 添加到 Authorization 请求头
      config.headers['Authorization'] = token
    }
    return config
  },
  (error) => {
    console.error('请求发送失败:', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理响应状态码和错误信息
 */
request.interceptors.response.use(
  (response) => {
    // 请求成功，直接返回响应对象
    return response
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response
      switch (status) {
        case 401:
          // 未认证或 token 过期，清除本地信息并跳转到登录页
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          localStorage.removeItem('avatar')
          localStorage.removeItem('menus')
          router.push('/login')
          break
        case 403:
          ElMessage.error('没有权限访问该资源')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error(data?.message || '服务器内部错误')
          break
        default:
          ElMessage.error(data?.message || `请求失败 (${status})`)
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请稍后重试')
    } else {
      ElMessage.error('网络连接异常，请检查网络')
    }
    return Promise.reject(error)
  }
)

export default request
