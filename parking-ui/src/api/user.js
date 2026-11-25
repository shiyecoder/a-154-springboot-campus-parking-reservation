import request from '@/utils/request'

/**
 * 用户管理相关接口
 */

/**
 * 获取用户列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, username, realName, phone }
 * @returns {Promise} 用户列表数据
 */
export function getUserList(params) {
  return request({
    url: '/api/user/list',
    method: 'get',
    params
  })
}

/**
 * 添加用户
 * @param {Object} data - 用户信息
 * @returns {Promise} 操作结果
 */
export function addUser(data) {
  return request({
    url: '/api/user/add',
    method: 'post',
    data
  })
}

/**
 * 更新用户信息
 * @param {Object} data - 用户信息（包含 id）
 * @returns {Promise} 操作结果
 */
export function updateUser(data) {
  return request({
    url: '/api/user/update',
    method: 'put',
    data
  })
}

/**
 * 删除用户
 * @param {Number} id - 用户 ID
 * @returns {Promise} 操作结果
 */
export function deleteUser(id) {
  return request({
    url: `/api/user/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 重置用户密码
 * @param {Number} id - 用户 ID
 * @returns {Promise} 操作结果
 */
export function resetPassword(id) {
  return request({
    url: `/api/user/resetPassword/${id}`,
    method: 'put'
  })
}

/**
 * 修改用户启用/禁用状态
 * @param {Number} id - 用户 ID
 * @param {Number} status - 状态（1-启用，0-禁用）
 * @returns {Promise} 操作结果
 */
export function updateUserStatus(id, status) {
  return request({
    url: `/api/user/updateStatus/${id}`,
    method: 'put',
    params: { status }
  })
}
