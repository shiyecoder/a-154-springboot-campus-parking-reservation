<template>
  <!-- 个人中心页面 -->
  <div class="profile-page">
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <!-- ==================== 基本信息标签页 ==================== -->
        <el-tab-pane label="基本信息" name="info">
          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="100px"
            class="profile-form"
          >
            <!-- 真实姓名 -->
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <!-- 手机号 -->
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <!-- 邮箱 -->
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <!-- 身份类型 -->
            <el-form-item label="身份类型" prop="identityType">
              <el-select
                v-model="profileForm.identityType"
                placeholder="请选择身份类型"
                style="width: 180px"
              >
                <el-option label="教职工" :value="1" />
                <el-option label="学生" :value="2" />
                <el-option label="访客" :value="3" />
              </el-select>
            </el-form-item>
            <!-- 保存按钮 -->
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="handleSaveProfile">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- ==================== 修改密码标签页 ==================== -->
        <el-tab-pane label="修改密码" name="password">
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
            class="profile-form"
          >
            <!-- 原密码 -->
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入原密码"
                show-password
              />
            </el-form-item>
            <!-- 新密码 -->
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码（至少6位）"
                show-password
              />
            </el-form-item>
            <!-- 确认密码 -->
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            <!-- 保存按钮 -->
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handleSavePassword">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- ==================== 头像设置标签页 ==================== -->
        <el-tab-pane label="头像设置" name="avatar">
          <div class="avatar-section">
            <!-- 当前头像展示 -->
            <div class="avatar-display">
              <el-avatar
                v-if="currentAvatar"
                :src="currentAvatar"
                :size="120"
              />
              <el-avatar v-else :size="120" :icon="UserFilled" />
              <p class="avatar-tip">当前头像</p>
            </div>

            <!-- 头像上传组件 -->
            <div class="avatar-upload">
              <el-upload
                class="avatar-uploader"
                action="/api/profile/uploadAvatar"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
                accept="image/*"
              >
                <el-button type="primary">
                  <el-icon><Upload /></el-icon>上传新头像
                </el-button>
                <template #tip>
                  <div class="upload-tip">支持 JPG、PNG 格式，文件大小不超过 2MB</div>
                </template>
              </el-upload>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Upload } from '@element-plus/icons-vue'
import { getProfile, updateProfile, updatePassword } from '@/api/profile'
import { useUserStore } from '@/store/user'

// 用户状态管理
const userStore = useUserStore()

// 当前激活的标签页
const activeTab = ref('info')

// 上传请求头（携带认证 token）
const uploadHeaders = computed(() => ({
  Authorization: localStorage.getItem('token')
}))

// 当前头像完整地址（通过 vite 代理访问）
const currentAvatar = computed(() => {
  const avatar = userStore.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return avatar
})

// ==================== 基本信息 ====================

// 基本信息表单引用
const profileFormRef = ref(null)
// 提交加载状态
const profileLoading = ref(false)

// 基本信息表单数据
const profileForm = reactive({
  realName: '',
  phone: '',
  email: '',
  identityType: null
})

// 基本信息校验规则
const profileRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

/**
 * 加载个人信息
 */
const loadProfile = async () => {
  try {
    const res = await getProfile()
    if (res.data.code === 200) {
      const data = res.data.data
      profileForm.realName = data.realName || ''
      profileForm.phone = data.phone || ''
      profileForm.email = data.email || ''
      profileForm.identityType = data.identityType || null
    }
  } catch (error) {
    console.error('加载个人信息失败:', error)
  }
}

/**
 * 保存基本信息
 */
const handleSaveProfile = async () => {
  if (!profileFormRef.value) return
  await profileFormRef.value.validate(async (valid) => {
    if (!valid) return
    profileLoading.value = true
    try {
      const res = await updateProfile(profileForm)
      if (res.data.code === 200) {
        ElMessage.success('个人信息更新成功')
        if (res.data.data) {
          userStore.setUser(res.data.data)
        }
      } else {
        ElMessage.error(res.data.message || '更新失败')
      }
    } catch (error) {
      console.error('更新个人信息失败:', error)
    } finally {
      profileLoading.value = false
    }
  })
}

// ==================== 修改密码 ====================

// 密码表单引用
const passwordFormRef = ref(null)
// 提交加载状态
const passwordLoading = ref(false)

// 密码表单数据
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/**
 * 确认密码自定义校验器
 * 验证两次输入的新密码是否一致
 */
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 密码表单校验规则
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

/**
 * 保存新密码
 */
const handleSavePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    passwordLoading.value = true
    try {
      const res = await updatePassword({
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })
      if (res.data.code === 200) {
        ElMessage.success('密码修改成功')
        // 清空密码表单
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
      } else {
        ElMessage.error(res.data.message || '密码修改失败')
      }
    } catch (error) {
      console.error('修改密码失败:', error)
    } finally {
      passwordLoading.value = false
    }
  })
}

// ==================== 头像设置 ====================

/**
 * 头像上传前校验
 * 限制文件类型和大小
 */
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB！')
    return false
  }
  return true
}

/**
 * 头像上传成功回调
 * 更新 Pinia store 中的头像，实现全局实时更新
 */
const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    // 后端返回头像相对路径，更新到 store 中
    userStore.updateAvatar(response.data)
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

// 页面挂载时加载个人信息
onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
/* 个人信息表单宽度限制 */
.profile-form {
  max-width: 500px;
  padding: 20px 0;
}

/* 头像设置区域居中布局 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 0;
}

/* 头像展示区域 */
.avatar-display {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30px;
}

/* 头像提示文字 */
.avatar-tip {
  margin-top: 12px;
  color: #909399;
  font-size: 14px;
}

/* 头像上传区域居中 */
.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 上传提示文字 */
.upload-tip {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
}
</style>
