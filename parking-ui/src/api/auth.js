import request from '@/utils/request'

/**
 * 认证相关接口
 */

/**
 * 用户登录
 * @param {Object} data - 登录信息 { username, password }
 * @returns {Promise} 响应结果（包含 token 和用户信息）
 */
export function login(data) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data
  })
}

/**
 * 用户注册
 * @param {Object} data - 注册信息 { username, password, realName, phone, email 等 }
 * @returns {Promise} 响应结果
 */
export function register(data) {
  return request({
    url: '/api/auth/register',
    method: 'post',
    data
  })
}

/**
 * 用户登出
 * @returns {Promise} 响应结果
 */
export function logout() {
  return request({
    url: '/api/auth/logout',
    method: 'post'
  })
}
