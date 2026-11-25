/**
 * 全局日期时间格式化工具函数
 * 将日期对象或日期字符串格式化为指定格式的字符串
 *
 * 支持的占位符：
 *   YYYY - 四位年份
 *   MM   - 两位月份 (01-12)
 *   DD   - 两位日期 (01-31)
 *   HH   - 两位小时 (00-23)
 *   mm   - 两位分钟 (00-59)
 *   ss   - 两位秒数 (00-59)
 *
 * @param {Date|String|Number} date - 要格式化的日期（Date 对象、日期字符串或时间戳）
 * @param {String} format - 目标格式，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {String} 格式化后的日期字符串，无效日期返回空字符串
 */
export function formatDate(date, format = 'YYYY-MM-DD HH:mm:ss') {
  // 空值校验
  if (!date) return ''

  // 将输入转换为 Date 对象
  const d = new Date(date)

  // 验证日期是否有效
  if (isNaN(d.getTime())) return ''

  // 获取各个时间分量
  const year = d.getFullYear()
  const month = d.getMonth() + 1  // getMonth() 返回 0-11
  const day = d.getDate()
  const hours = d.getHours()
  const minutes = d.getMinutes()
  const seconds = d.getSeconds()

  // 补零函数 - 将单位数补为两位
  const padZero = (num) => String(num).padStart(2, '0')

  // 替换格式字符串中的占位符
  const result = format
    .replace('YYYY', year)
    .replace('MM', padZero(month))
    .replace('DD', padZero(day))
    .replace('HH', padZero(hours))
    .replace('mm', padZero(minutes))
    .replace('ss', padZero(seconds))

  return result
}

/**
 * 格式化为日期（不含时间）
 * @param {Date|String|Number} date - 要格式化的日期
 * @returns {String} 格式化后的日期字符串 (YYYY-MM-DD)
 */
export function formatDateOnly(date) {
  return formatDate(date, 'YYYY-MM-DD')
}

/**
 * 格式化为时间（不含日期）
 * @param {Date|String|Number} date - 要格式化的日期
 * @returns {String} 格式化后的时间字符串 (HH:mm:ss)
 */
export function formatTimeOnly(date) {
  return formatDate(date, 'HH:mm:ss')
}
