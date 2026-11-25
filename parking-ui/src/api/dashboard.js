import request from '@/utils/request'

/**
 * 仪表盘统计相关接口
 */

/**
 * 获取首页统计数据
 * 包含停车场总数、车位总数、今日预约数、收入统计等
 * @returns {Promise} 统计数据
 */
export function getStatistics() {
  return request({
    url: '/api/dashboard/statistics',
    method: 'get'
  })
}
