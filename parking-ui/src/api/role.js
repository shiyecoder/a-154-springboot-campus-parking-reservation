import request from '@/utils/request'

/**
 * 角色管理相关接口
 */

/**
 * 获取角色列表（分页）
 * @param {Object} params - 查询参数 { pageNum, pageSize, roleName }
 * @returns {Promise} 角色列表数据
 */
export function getRoleList(params) {
  return request({
    url: '/api/role/list',
    method: 'get',
    params
  })
}

/**
 * 获取所有角色（不分页，用于下拉选择）
 * @returns {Promise} 所有角色列表
 */
export function getAllRoles() {
  return request({
    url: '/api/role/all',
    method: 'get'
  })
}

/**
 * 添加角色
 * @param {Object} data - 角色信息
 * @returns {Promise} 操作结果
 */
export function addRole(data) {
  return request({
    url: '/api/role/add',
    method: 'post',
    data
  })
}

/**
 * 更新角色信息
 * @param {Object} data - 角色信息（包含 id）
 * @returns {Promise} 操作结果
 */
export function updateRole(data) {
  return request({
    url: '/api/role/update',
    method: 'put',
    data
  })
}

/**
 * 删除角色
 * @param {Number} id - 角色 ID
 * @returns {Promise} 操作结果
 */
export function deleteRole(id) {
  return request({
    url: `/api/role/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 为角色分配菜单权限
 * @param {Object} data - 分配数据 { roleId, menuIds[] }
 * @returns {Promise} 操作结果
 */
export function assignMenus(data) {
  return request({
    url: '/api/role/assignMenus',
    method: 'post',
    data
  })
}
