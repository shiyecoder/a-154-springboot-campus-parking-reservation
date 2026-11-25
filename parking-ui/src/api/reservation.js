import request from '@/utils/request'

/**
 * 预约管理相关接口
 */

/**
 * 获取预约列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, userId, status, plateNumber }
 * @returns {Promise} 预约列表数据
 */
export function getReservationList(params) {
  return request({
    url: '/api/reservation/list',
    method: 'get',
    params
  })
}

/**
 * 获取预约详情
 * @param {Number} id - 预约 ID
 * @returns {Promise} 预约详情数据
 */
export function getReservationDetail(id) {
  return request({
    url: `/api/reservation/detail/${id}`,
    method: 'get'
  })
}

/**
 * 新增预约
 * @param {Object} data - 预约信息（停车场、车位、时间、车牌号等）
 * @returns {Promise} 操作结果
 */
export function addReservation(data) {
  return request({
    url: '/api/reservation/add',
    method: 'post',
    data
  })
}

/**
 * 审批通过预约
 * @param {Number} id - 预约 ID
 * @returns {Promise} 操作结果
 */
export function approveReservation(id) {
  return request({
    url: `/api/reservation/approve/${id}`,
    method: 'put'
  })
}

/**
 * 驳回预约
 * @param {Number} id - 预约 ID
 * @returns {Promise} 操作结果
 */
export function rejectReservation(id) {
  return request({
    url: `/api/reservation/reject/${id}`,
    method: 'put'
  })
}

/**
 * 取消预约
 * @param {Number} id - 预约 ID
 * @returns {Promise} 操作结果
 */
export function cancelReservation(id) {
  return request({
    url: `/api/reservation/cancel/${id}`,
    method: 'put'
  })
}

/**
 * 入场签到
 * @param {Number} id - 预约 ID
 * @returns {Promise} 操作结果
 */
export function checkIn(id) {
  return request({
    url: `/api/reservation/checkIn/${id}`,
    method: 'put'
  })
}

/**
 * 出场签退
 * @param {Number} id - 预约 ID
 * @returns {Promise} 操作结果
 */
export function checkOut(id) {
  return request({
    url: `/api/reservation/checkOut/${id}`,
    method: 'put'
  })
}
