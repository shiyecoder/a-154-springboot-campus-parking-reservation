import request from '@/utils/request'

/**
 * 个人中心相关接口
 */

/**
 * 获取个人信息
 * @returns {Promise} 用户个人信息数据
 */
export function getProfile() {
  return request({
    url: '/api/profile/info',
    method: 'get'
  })
}

/**
 * 更新个人信息
 * @param {Object} data - 个人信息（realName, phone, email 等）
 * @returns {Promise} 操作结果
 */
export function updateProfile(data) {
  return request({
    url: '/api/profile/update',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 * @param {Object} data - 密码信息 { oldPassword, newPassword }
 * @returns {Promise} 操作结果
 */
export function updatePassword(data) {
  return request({
    url: '/api/profile/updatePassword',
    method: 'put',
    data
  })
}

/**
 * 上传头像
 * @param {File} file - 头像文件
 * @returns {Promise} 上传结果（包含头像访问地址）
 */
export function uploadAvatar(file) {
  // 构建 FormData 表单数据
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/api/profile/uploadAvatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data' // 头像上传需要设置此请求头
    }
  })
}
