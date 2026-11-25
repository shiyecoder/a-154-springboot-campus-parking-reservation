import request from '@/utils/request'

/**
 * 订单管理相关接口
 */

/**
 * 获取订单列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, userId, orderCode, status }
 * @returns {Promise} 订单列表数据
 */
export function getOrderList(params) {
  return request({
    url: '/api/order/list',
    method: 'get',
    params
  })
}

/**
 * 获取订单详情
 * @param {Number} id - 订单 ID
 * @returns {Promise} 订单详情数据
 */
export function getOrderDetail(id) {
  return request({
    url: `/api/order/detail/${id}`,
    method: 'get'
  })
}

/**
 * 支付订单
 * @param {Number} id - 订单 ID
 * @param {String} payMethod - 支付方式（如：微信、支付宝、现金等）
 * @returns {Promise} 操作结果
 */
export function payOrder(id, payMethod) {
  return request({
    url: `/api/order/pay/${id}`,
    method: 'put',
    data: { payMethod }
  })
}
