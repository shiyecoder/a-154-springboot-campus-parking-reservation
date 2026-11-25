import request from '@/utils/request'

/**
 * 车位管理相关接口
 */

/**
 * 获取车位列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, lotId, spaceCode, spaceType, status }
 * @returns {Promise} 车位列表数据
 */
export function getSpaceList(params) {
  return request({
    url: '/api/parkingSpace/list',
    method: 'get',
    params
  })
}

/**
 * 获取指定停车场的空闲车位列表
 * @param {Number} lotId - 停车场 ID
 * @returns {Promise} 可用车位列表
 */
export function getAvailableSpaces(lotId) {
  return request({
    url: '/api/parkingSpace/available',
    method: 'get',
    params: { lotId }
  })
}

/**
 * 添加车位
 * @param {Object} data - 车位信息
 * @returns {Promise} 操作结果
 */
export function addSpace(data) {
  return request({
    url: '/api/parkingSpace/add',
    method: 'post',
    data
  })
}

/**
 * 更新车位信息
 * @param {Object} data - 车位信息（包含 id）
 * @returns {Promise} 操作结果
 */
export function updateSpace(data) {
  return request({
    url: '/api/parkingSpace/update',
    method: 'put',
    data
  })
}

/**
 * 删除车位
 * @param {Number} id - 车位 ID
 * @returns {Promise} 操作结果
 */
export function deleteSpace(id) {
  return request({
    url: `/api/parkingSpace/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除车位
 * @param {Array} ids - 车位 ID 数组
 * @returns {Promise} 操作结果
 */
export function deleteBatchSpaces(ids) {
  return request({
    url: '/api/parkingSpace/deleteBatch',
    method: 'delete',
    data: ids
  })
}
