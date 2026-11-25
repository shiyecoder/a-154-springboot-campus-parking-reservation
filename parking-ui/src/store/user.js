import { defineStore } from 'pinia'
import { nextTick } from 'vue'
import { login as loginApi, logout as logoutApi } from '@/api/auth'
import { getUserMenus } from '@/api/menu'
import { ElMessage } from 'element-plus'
import router from '@/router'

/**
 * 用户状态管理 Store
 * 管理用户信息、token、菜单权限、头像等状态
 * 通过 localStorage 持久化 token 和用户信息
 */
export const useUserStore = defineStore('user', {
  // 状态定义
  state: () => ({
    // 用户认证 token
    token: localStorage.getItem('token') || '',
    // 用户基本信息
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    // 用户头像地址
    avatar: localStorage.getItem('avatar') || '',
    // 用户菜单权限列表
    menus: JSON.parse(localStorage.getItem('menus') || '[]'),
  }),

  // 计算属性
  getters: {
    // 是否已登录
    isLoggedIn: (state) => !!state.token,
    // 获取用户名
    username: (state) => state.userInfo.username || '',
    // 获取真实姓名
    realName: (state) => state.userInfo.realName || '',
    // 获取用户角色编码（取第一个角色）
    role: (state) => {
      const roles = state.userInfo.roles
      return (roles && roles.length > 0) ? roles[0].roleCode : ''
    },
    // 是否为管理员
    isAdmin: (state) => {
      const roles = state.userInfo.roles
      return roles ? roles.some(r => r.roleCode === 'admin') : false
    },
  },

  // 操作方法
  actions: {
    /**
     * 用户登录
     * @param {Object} loginData - 登录表单数据 {username, password}
     */
    async login(loginData) {
      try {
        const res = await loginApi(loginData)
        if (res.data.code === 200) {
          const { token, user, menus } = res.data.data
          // 保存 token 到 state 和 localStorage
          this.token = token
          localStorage.setItem('token', token)
          // 保存用户信息
          this.setUser(user)
          // 保存菜单权限
          if (menus) {
            this.menus = menus
            localStorage.setItem('menus', JSON.stringify(menus))
          }
          ElMessage.success('登录成功')
          const isAdminUser = user.roles && user.roles.some(r => r.roleCode === 'admin')
          const defaultHome = isAdminUser ? '/home' : '/user-home'
          const redirect = router.currentRoute.value.query.redirect || defaultHome
          await nextTick()
          router.replace(redirect)
        } else {
          ElMessage.error(res.data.message || '登录失败')
        }
        return res
      } catch (error) {
        ElMessage.error('登录失败，请检查网络连接')
        throw error
      }
    },

    /**
     * 用户登出
     * 清除所有本地状态和 localStorage 数据
     */
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // 即使后端登出接口失败也清除本地状态
      }
      // 重置状态
      this.token = ''
      this.userInfo = {}
      this.avatar = ''
      this.menus = []
      // 清除 localStorage
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('avatar')
      localStorage.removeItem('menus')
      // 跳转到登录页
      router.push('/login')
      ElMessage.success('已退出登录')
    },

    /**
     * 设置用户信息
     * @param {Object} user - 用户信息对象
     */
    setUser(user) {
      this.userInfo = user
      localStorage.setItem('userInfo', JSON.stringify(user))
      // 同步头像信息
      if (user.avatar) {
        this.avatar = user.avatar
        localStorage.setItem('avatar', user.avatar)
      }
    },

    /**
     * 更新用户头像
     * @param {String} avatarUrl - 新头像地址
     */
    updateAvatar(avatarUrl) {
      this.avatar = avatarUrl
      localStorage.setItem('avatar', avatarUrl)
      // 同步更新 userInfo 中的头像字段
      this.userInfo = { ...this.userInfo, avatar: avatarUrl }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },

    /**
     * 加载用户菜单权限
     */
    async loadMenus() {
      try {
        const res = await getUserMenus()
        if (res.data.code === 200) {
          this.menus = res.data.data
          localStorage.setItem('menus', JSON.stringify(res.data.data))
        }
      } catch (e) {
        console.error('加载菜单失败:', e)
      }
    }
  }
})
