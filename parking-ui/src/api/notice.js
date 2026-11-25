import request from '@/utils/request'

/**
 * 公告管理相关接口
 */

/**
 * 获取公告列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, title, status }
 * @returns {Promise} 公告列表数据
 */
export function getNoticeList(params) {
  return request({
    url: '/api/notice/list',
    method: 'get',
    params
  })
}

/**
 * 获取已发布的公告列表（前台展示用）
 * @returns {Promise} 已发布公告列表
 */
export function getPublishedNotices() {
  return request({
    url: '/api/notice/published',
    method: 'get'
  })
}

/**
 * 添加公告
 * @param {Object} data - 公告信息
 * @returns {Promise} 操作结果
 */
export function addNotice(data) {
  return request({
    url: '/api/notice/add',
    method: 'post',
    data
  })
}

/**
 * 更新公告信息
 * @param {Object} data - 公告信息（包含 id）
 * @returns {Promise} 操作结果
 */
export function updateNotice(data) {
  return request({
    url: '/api/notice/update',
    method: 'put',
    data
  })
}

/**
 * 删除公告
 * @param {Number} id - 公告 ID
 * @returns {Promise} 操作结果
 */
export function deleteNotice(id) {
  return request({
    url: `/api/notice/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 发布公告
 * @param {Number} id - 公告 ID
 * @returns {Promise} 操作结果
 */
export function publishNotice(id) {
  return request({
    url: `/api/notice/publish/${id}`,
    method: 'put'
  })
}

/**
 * 撤销公告发布
 * @param {Number} id - 公告 ID
 * @returns {Promise} 操作结果
 */
export function revokeNotice(id) {
  return request({
    url: `/api/notice/revoke/${id}`,
    method: 'put'
  })
}
