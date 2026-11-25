import request from '@/utils/request'

/**
 * 违章管理相关接口
 */

/**
 * 获取违章记录列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, userId, plateNumber, status }
 * @returns {Promise} 违章记录列表数据
 */
export function getViolationList(params) {
  return request({
    url: '/api/violation/list',
    method: 'get',
    params
  })
}

/**
 * 添加违章记录
 * @param {Object} data - 违章信息
 * @returns {Promise} 操作结果
 */
export function addViolation(data) {
  return request({
    url: '/api/violation/add',
    method: 'post',
    data
  })
}

/**
 * 处理违章记录
 * @param {Number} id - 违章记录 ID
 * @param {Object} data - 处理信息 { handleResult }
 * @returns {Promise} 操作结果
 */
export function handleViolation(id, data) {
  return request({
    url: `/api/violation/handle/${id}`,
    method: 'put',
    data
  })
}
