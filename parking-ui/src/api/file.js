import request from '@/utils/request'

/**
 * 文件上传相关接口
 */

/**
 * 上传文件
 * @param {File} file - 要上传的文件对象
 * @returns {Promise} 上传结果（包含文件访问地址）
 */
export function uploadFile(file) {
  // 构建 FormData 表单数据
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/api/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data' // 文件上传需要设置此请求头
    }
  })
}
