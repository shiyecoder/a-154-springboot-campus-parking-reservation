import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

// 路由配置 - 校园安停车位预约管理系统
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'user-home',
        name: 'UserHome',
        component: () => import('@/views/UserHome.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      // 系统管理模块
      {
        path: 'system/user',
        name: 'UserManage',
        component: () => import('@/views/system/UserManage.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'system/role',
        name: 'RoleManage',
        component: () => import('@/views/system/RoleManage.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      {
        path: 'system/menu',
        name: 'MenuManage',
        component: () => import('@/views/system/MenuManage.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      // 停车场管理模块
      {
        path: 'parking/lot',
        name: 'LotManage',
        component: () => import('@/views/parking/LotManage.vue'),
        meta: { title: '停车场管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'parking/space',
        name: 'SpaceManage',
        component: () => import('@/views/parking/SpaceManage.vue'),
        meta: { title: '车位管理', icon: 'Grid' }
      },
      // 预约管理模块
      {
        path: 'reservation/list',
        name: 'ReservationManage',
        component: () => import('@/views/reservation/ReservationManage.vue'),
        meta: { title: '预约管理', icon: 'Calendar' }
      },
      {
        path: 'reservation/my',
        name: 'MyReservation',
        component: () => import('@/views/reservation/MyReservation.vue'),
        meta: { title: '我的预约', icon: 'Tickets' }
      },
      // 收费管理模块
      {
        path: 'charge/rule',
        name: 'ChargeRule',
        component: () => import('@/views/charge/ChargeRule.vue'),
        meta: { title: '收费规则', icon: 'PriceTag' }
      },
      {
        path: 'charge/order',
        name: 'OrderManage',
        component: () => import('@/views/charge/OrderManage.vue'),
        meta: { title: '订单管理', icon: 'List' }
      },
      {
        path: 'charge/myOrder',
        name: 'MyOrder',
        component: () => import('@/views/charge/MyOrder.vue'),
        meta: { title: '我的订单', icon: 'Wallet' }
      },
      // 违章管理模块
      {
        path: 'violation/list',
        name: 'ViolationManage',
        component: () => import('@/views/violation/ViolationManage.vue'),
        meta: { title: '违章管理', icon: 'Warning' }
      },
      // 公告管理模块
      {
        path: 'notice/list',
        name: 'NoticeManage',
        component: () => import('@/views/notice/NoticeManage.vue'),
        meta: { title: '公告管理', icon: 'Bell' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: { title: '个人中心', icon: 'Setting' }
      }
    ]
  },
  // 404 页面 - 未匹配到的路由重定向到登录
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

/** 根据 localStorage 中的用户信息判断是否为管理员 */
function isAdminUser() {
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const roles = userInfo.roles
    return roles ? roles.some(r => r.roleCode === 'admin') : false
  } catch {
    return false
  }
}

/** 获取当前用户的首页路径 */
function getUserHomePath() {
  return isAdminUser() ? '/home' : '/user-home'
}

// 全局前置守卫 - 路由鉴权
router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = `${to.meta.title} - 校园安停`
  }

  const token = localStorage.getItem('token')

  // 访问根路径时根据角色重定向到对应首页
  if (to.path === '/' && token) {
    next(getUserHomePath())
    return
  }

  if (to.meta.requiresAuth !== false) {
    if (!token) {
      ElMessage.warning('请先登录')
      next({ path: '/login', query: { redirect: to.fullPath } })
    } else {
      next()
    }
  } else {
    if (token && (to.path === '/login' || to.path === '/register')) {
      next(getUserHomePath())
    } else {
      next()
    }
  }
})

export default router
