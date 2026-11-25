import request from '@/utils/request'

/**
 * 停车场管理相关接口
 */

/**
 * 获取停车场列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, name, status }
 * @returns {Promise} 停车场列表数据
 */
export function getLotList(params) {
  return request({
    url: '/api/parkingLot/list',
    method: 'get',
    params
  })
}

/**
 * 获取所有停车场（不分页，用于下拉选择）
 * @returns {Promise} 所有停车场列表
 */
export function getAllLots() {
  return request({
    url: '/api/parkingLot/all',
    method: 'get'
  })
}

/**
 * 添加停车场
 * @param {Object} data - 停车场信息
 * @returns {Promise} 操作结果
 */
export function addLot(data) {
  return request({
    url: '/api/parkingLot/add',
    method: 'post',
    data
  })
}

/**
 * 更新停车场信息
 * @param {Object} data - 停车场信息（包含 id）
 * @returns {Promise} 操作结果
 */
export function updateLot(data) {
  return request({
    url: '/api/parkingLot/update',
    method: 'put',
    data
  })
}

/**
 * 删除停车场
 * @param {Number} id - 停车场 ID
 * @returns {Promise} 操作结果
 */
export function deleteLot(id) {
  return request({
    url: `/api/parkingLot/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 更新停车场状态（启用/禁用）
 * @param {Number} id - 停车场 ID
 * @param {Number} status - 状态值
 * @returns {Promise} 操作结果
 */
export function updateLotStatus(id, status) {
  return request({
    url: '/api/parkingLot/updateStatus',
    method: 'put',
    data: { id, status }
  })
}
