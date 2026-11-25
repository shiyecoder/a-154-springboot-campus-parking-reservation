<template>
  <div class="register-page">
    <div class="register-panel">
      <div class="panel-header">
        <h2>校园安停</h2>
        <span class="divider"></span>
        <p>新用户注册</p>
      </div>

      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-width="0"
      >
        <div class="form-row">
          <el-form-item prop="username" class="form-col">
            <el-input v-model="registerForm.username" placeholder="用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="realName" class="form-col">
            <el-input v-model="registerForm.realName" placeholder="真实姓名" :prefix-icon="UserFilled" clearable />
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item prop="password" class="form-col">
            <el-input v-model="registerForm.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password clearable />
          </el-form-item>
          <el-form-item prop="confirmPassword" class="form-col">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" :prefix-icon="Lock" show-password clearable />
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item prop="phone" class="form-col">
            <el-input v-model="registerForm.phone" placeholder="手机号" :prefix-icon="Phone" clearable />
          </el-form-item>
          <el-form-item prop="email" class="form-col">
            <el-input v-model="registerForm.email" placeholder="邮箱" :prefix-icon="Message" clearable />
          </el-form-item>
        </div>

        <el-form-item prop="identityType">
          <el-select v-model="registerForm.identityType" placeholder="选择身份类型" style="width: 100%">
            <el-option label="教职工" :value="1" />
            <el-option label="学生" :value="2" />
            <el-option label="访客" :value="3" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">注 册</el-button>
        </el-form-item>
      </el-form>

      <div class="panel-footer">
        已有账号？<router-link to="/login">返回登录</router-link>
      </div>
    </div>

    <div class="register-copyright">
      &copy; 2026 校园安停车位预约管理系统
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, UserFilled, Phone, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'

const router = useRouter()

const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  email: '',
  identityType: null
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  identityType: [
    { required: true, message: '请选择身份类型', trigger: 'change' }
  ]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  try {
    await registerFormRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const { confirmPassword, ...submitData } = registerForm
    const res = await register(submitData)
    if (res.data.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.data.message || '注册失败')
    }
  } catch (error) {
    ElMessage.error('注册失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  width: 100%;
  height: 100vh;
  background: url('/images/login-bg.jpg') no-repeat center center;
  background-size: cover;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.register-page::before {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(10, 22, 40, 0.5);
}

.register-panel {
  position: relative;
  z-index: 1;
  width: 520px;
  background: rgba(255, 255, 255, 0.96);
  border-radius: 6px;
  padding: 36px 36px 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.25);
}

.panel-header {
  text-align: center;
  margin-bottom: 24px;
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

.form-row {
  display: flex;
  gap: 12px;
}

.form-col {
  flex: 1;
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
  margin-top: 14px;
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

.register-copyright {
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
  margin-bottom: 18px;
}
</style>
