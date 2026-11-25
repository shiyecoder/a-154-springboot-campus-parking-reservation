<template>
  <div class="login-page">
    <div class="login-panel">
      <div class="panel-header">
        <h2>校园安停</h2>
        <span class="divider"></span>
        <p>车位预约管理系统</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="handleLogin"
          >登 录</el-button>
        </el-form-item>
      </el-form>

      <div class="panel-footer">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
    </div>

    <div class="login-copyright">
      &copy; 2026 校园安停车位预约管理系统
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await login(loginForm)
    if (res.data.code === 200) {
      const { token, user, menus } = res.data.data
      localStorage.setItem('token', token)
      userStore.token = token
      userStore.setUser(user)
      userStore.menus = menus
      localStorage.setItem('menus', JSON.stringify(menus))

      ElMessage.success('登录成功')
      const isAdminUser = user.roles && user.roles.some(r => r.roleCode === 'admin')
      const defaultHome = isAdminUser ? '/home' : '/user-home'
      const redirect = router.currentRoute.value.query.redirect || defaultHome
      await nextTick()
      router.replace(redirect)
    } else {
      ElMessage.error(res.data.message || '登录失败')
    }
  } catch (error) {
    ElMessage.error('登录失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  width: 100%;
  height: 100vh;
  background: url('/images/login-bg.jpg') no-repeat center center;
  background-size: cover;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 12%;
  position: relative;
}

.login-page::before {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(10, 22, 40, 0.45);
}

.login-panel {
  position: relative;
  z-index: 1;
  width: 380px;
  background: rgba(255, 255, 255, 0.96);
  border-radius: 6px;
  padding: 40px 36px 28px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.25);
}

.panel-header {
  text-align: center;
  margin-bottom: 32px;
}

.panel-header h2 {
  font-size: 22px;
  color: #1a3c6e;
  font-weight: 700;
  letter-spacing: 3px;
  margin-bottom: 10px;
}

.panel-header .divider {
  display: block;
  width: 36px;
  height: 3px;
  background: #2c7be5;
  margin: 0 auto 10px;
  border-radius: 2px;
}

.panel-header p {
  font-size: 13px;
  color: #7a8b9a;
  letter-spacing: 1px;
}

.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  letter-spacing: 6px;
  background: #1a3c6e;
  border-color: #1a3c6e;
  border-radius: 4px;
}

.submit-btn:hover {
  background: #244e84;
  border-color: #244e84;
}

.panel-footer {
  text-align: center;
  margin-top: 18px;
  font-size: 13px;
  color: #8c8c8c;
}

.panel-footer a {
  color: #2c7be5;
  margin-left: 4px;
}

.panel-footer a:hover {
  text-decoration: underline;
}

.login-copyright {
  position: absolute;
  bottom: 20px;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  z-index: 1;
}

:deep(.el-input__wrapper) {
  border-radius: 4px;
  box-shadow: 0 0 0 1px #d9d9d9 inset;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #1a3c6e inset;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #1a3c6e inset !important;
}

:deep(.el-form-item) {
  margin-bottom: 22px;
}
</style>
