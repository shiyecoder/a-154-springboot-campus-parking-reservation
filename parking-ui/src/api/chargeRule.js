import request from '@/utils/request'

/**
 * 收费规则管理相关接口
 */

/**
 * 获取收费规则列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, ruleName }
 * @returns {Promise} 收费规则列表数据
 */
export function getRuleList(params) {
  return request({
    url: '/api/chargeRule/list',
    method: 'get',
    params
  })
}

/**
 * 添加收费规则
 * @param {Object} data - 收费规则信息
 * @returns {Promise} 操作结果
 */
export function addRule(data) {
  return request({
    url: '/api/chargeRule/add',
    method: 'post',
    data
  })
}

/**
 * 更新收费规则
 * @param {Object} data - 收费规则信息（包含 id）
 * @returns {Promise} 操作结果
 */
export function updateRule(data) {
  return request({
    url: '/api/chargeRule/update',
    method: 'put',
    data
  })
}

/**
 * 删除收费规则
 * @param {Number} id - 规则 ID
 * @returns {Promise} 操作结果
 */
export function deleteRule(id) {
  return request({
    url: `/api/chargeRule/delete/${id}`,
    method: 'delete'
  })
}
