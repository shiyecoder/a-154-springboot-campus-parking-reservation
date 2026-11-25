<template>
  <!-- ====== 管理员布局：左侧边栏 ====== -->
  <div v-if="isAdmin" class="layout-container">
    <div class="sidebar" :class="{ 'sidebar-collapsed': isCollapsed }">
      <div class="logo-area" @click="$router.push('/home')">
        <el-icon :size="isCollapsed ? 24 : 28"><Van /></el-icon>
        <span v-show="!isCollapsed" class="logo-text">校园安停</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        :collapse-transition="false"
        background-color="#1a2332"
        text-color="#a0aec0"
        active-text-color="#2c7be5"
        class="sidebar-menu"
        unique-opened
        @select="handleMenuSelect"
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <template v-for="menu in filteredMenus" :key="menu.id">
          <el-sub-menu
            v-if="menu.children && menu.children.length > 0"
            :index="menu.path || String(menu.id)"
          >
            <template #title>
              <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children.filter(c => c.path !== '/system/menu')"
              :key="child.id"
              :index="child.path"
            >
              <el-icon><component :is="getIconComponent(child.icon)" /></el-icon>
              <span>{{ child.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>

    <div class="main-area">
      <div class="header-bar">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbList" :key="item.path">
              {{ item.meta?.title || item.name }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleDropdownCommand">
            <div class="user-info">
              <el-avatar :size="34" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.realName || userStore.username }}</span>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      <div class="content-area">
        <router-view :key="$route.fullPath" />
      </div>
    </div>
  </div>

  <!-- ====== 普通用户布局：顶部导航 ====== -->
  <div v-else class="user-layout">
    <div class="user-header">
      <div class="user-header-inner">
        <!-- Logo -->
        <div class="user-logo" @click="$router.push('/user-home')">
          <el-icon :size="26"><Van /></el-icon>
          <span class="user-logo-text">校园安停</span>
        </div>

        <!-- 水平菜单 -->
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          :ellipsis="false"
          class="user-top-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/user-home">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <template v-for="menu in flatUserMenus" :key="menu.id">
            <el-menu-item :index="menu.path">
              <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>

        <!-- 用户信息 -->
        <div class="user-header-right">
          <el-dropdown trigger="click" @command="handleDropdownCommand">
            <div class="user-info user-info-light">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                <el-icon :size="16"><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.realName || userStore.username }}</span>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- 页面内容 -->
    <div class="user-content-area">
      <router-view :key="$route.fullPath" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Fold, Expand, ArrowDown, SwitchButton,
  User, UserFilled, Van,
  House, HomeFilled, Setting, Menu as MenuIcon,
  OfficeBuilding, Grid, Calendar, Tickets,
  PriceTag, List, Wallet, Warning, Bell, Search,
  Document, Edit, Delete, Plus, Refresh,
  Location, Clock, Monitor, DataAnalysis, Odometer, Phone, Message
} from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapsed = ref(false)

const isAdmin = computed(() => userStore.isAdmin)

const iconMap = {
  House, HomeFilled, Setting, User, UserFilled,
  Menu: MenuIcon,
  OfficeBuilding, Grid, Calendar, Tickets,
  PriceTag, List, Wallet, Warning, Bell, Search,
  Document, Edit, Delete, Plus, Refresh, Van,
  Fold, Expand, ArrowDown, SwitchButton,
  Location, Clock, Monitor, DataAnalysis, Odometer, Phone, Message
}

const getIconComponent = (iconName) => {
  if (!iconName) return Document
  return iconMap[iconName] || Document
}

const activeMenu = computed(() => route.path)

/** 管理员侧边栏菜单（排除首页） */
const filteredMenus = computed(() =>
  userStore.menus.filter(m => m.path !== '/home')
)

/** 普通用户顶部菜单：将树形菜单展平为一级列表（只取叶子节点，排除首页） */
const flatUserMenus = computed(() => {
  const result = []
  for (const menu of userStore.menus) {
    if (menu.path === '/home') continue
    if (menu.children && menu.children.length > 0) {
      for (const child of menu.children) {
        result.push(child)
      }
    } else {
      result.push(menu)
    }
  }
  return result
})

const avatarUrl = computed(() => {
  if (userStore.avatar) {
    if (userStore.avatar.startsWith('http')) return userStore.avatar
    return userStore.avatar
  }
  return ''
})

const breadcrumbList = computed(() => {
  return route.matched.filter(
    (item) => item.meta?.title && item.name !== 'Layout'
  )
})

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleMenuSelect = (index) => {
  if (index && index !== route.path) {
    router.push(index)
  }
}

const handleDropdownCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
    }).catch(() => {})
  }
}
</script>

<style scoped>
/* ===================================
   管理员布局（左侧边栏）
   =================================== */
.layout-container {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 220px;
  height: 100vh;
  background-color: #1a2332;
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  flex-shrink: 0;
  overflow: hidden;
}

.sidebar-collapsed {
  width: 64px;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
  color: #ffffff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 2px;
  white-space: nowrap;
}

.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  border-right: none !important;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background-color: rgba(44, 123, 229, 0.2) !important;
  color: #2c7be5 !important;
  border-right: 3px solid #2c7be5;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.05) !important;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.05) !important;
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: #f0f2f5;
}

.header-bar {
  height: 60px;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid #e4e7ed;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
  transition: color 0.2s;
}

.collapse-btn:hover {
  color: #2c7be5;
}

.content-area {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

/* ===================================
   通用用户信息组件
   =================================== */
.header-right,
.user-header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background-color 0.2s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.user-info-light:hover {
  background-color: rgba(255, 255, 255, 0.15);
}

.user-avatar {
  background-color: #2c7be5;
}

.username {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-arrow {
  font-size: 12px;
  color: #909399;
}

/* ===================================
   普通用户布局（顶部导航）
   =================================== */
.user-layout {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background-color: #f0f2f5;
}

.user-header {
  background: linear-gradient(135deg, #1a3c6e 0%, #2c5f9e 100%);
  flex-shrink: 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
  z-index: 100;
}

.user-header-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 32px;
}

.user-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: #ffffff;
  flex-shrink: 0;
}

.user-logo-text {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 2px;
  white-space: nowrap;
}

/* 顶部水平菜单 */
.user-top-menu {
  flex: 1;
  background: transparent !important;
  border-bottom: none !important;
  height: 60px;
}

.user-top-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.8) !important;
  border-bottom: 3px solid transparent !important;
  background: transparent !important;
  height: 60px;
  line-height: 60px;
  font-size: 14px;
  padding: 0 18px;
  transition: all 0.2s;
}

.user-top-menu :deep(.el-menu-item:hover) {
  color: #ffffff !important;
  background: rgba(255, 255, 255, 0.1) !important;
}

.user-top-menu :deep(.el-menu-item.is-active) {
  color: #ffffff !important;
  border-bottom-color: #ffffff !important;
  background: rgba(255, 255, 255, 0.12) !important;
}

.user-top-menu :deep(.el-menu-item .el-icon) {
  color: inherit !important;
}

/* 用户区域（白色文字适配深色头部） */
.user-header-right {
  flex-shrink: 0;
  margin-left: auto;
}

.user-info-light .username {
  color: #ffffff;
}

.user-info-light .dropdown-arrow {
  color: rgba(255, 255, 255, 0.7);
}

.user-info-light .user-avatar {
  background-color: rgba(255, 255, 255, 0.25);
}

/* 内容区域 */
.user-content-area {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  box-sizing: border-box;
}
</style>
