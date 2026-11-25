import request from '@/utils/request'

/**
 * 菜单管理相关接口
 */

/**
 * 获取菜单列表
 * @returns {Promise} 菜单列表数据
 */
export function getMenuList() {
  return request({
    url: '/api/menu/list',
    method: 'get'
  })
}

/**
 * 获取菜单树形结构（用于角色分配菜单时的树形选择）
 * @returns {Promise} 菜单树数据
 */
export function getMenuTree() {
  return request({
    url: '/api/menu/tree',
    method: 'get'
  })
}

/**
 * 添加菜单
 * @param {Object} data - 菜单信息
 * @returns {Promise} 操作结果
 */
export function addMenu(data) {
  return request({
    url: '/api/menu/add',
    method: 'post',
    data
  })
}

/**
 * 更新菜单信息
 * @param {Object} data - 菜单信息（包含 id）
 * @returns {Promise} 操作结果
 */
export function updateMenu(data) {
  return request({
    url: '/api/menu/update',
    method: 'put',
    data
  })
}

/**
 * 删除菜单
 * @param {Number} id - 菜单 ID
 * @returns {Promise} 操作结果
 */
export function deleteMenu(id) {
  return request({
    url: `/api/menu/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 获取当前用户的菜单权限列表
 * @returns {Promise} 用户菜单数据
 */
export function getUserMenus() {
  return request({
    url: '/api/menu/user',
    method: 'get'
  })
}
