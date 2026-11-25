<template>
  <!-- 用户管理页面 -->
  <div class="user-manage">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入真实姓名" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <span>用户列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增用户
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="identityType" label="身份类型">
          <template #default="{ row }">
            {{ identityTypeMap[row.identityType] || '未知' }}
          </template>
        </el-table-column>
        <el-table-column label="角色">
          <template #default="{ row }">
            <span v-if="row.roles && row.roles.length">
              {{ row.roles.map(r => r.roleName).join('、') }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              active-text="启用"
              inactive-text="禁用"
              :loading="row.statusLoading"
              @change="(val) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">
            {{ proxy.$formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleResetPassword(row)">重置密码</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增用户' : '编辑用户'"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="85px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item v-if="dialogType === 'add'" label="密码" prop="password">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="formData.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="身份类型" prop="identityType">
          <el-select v-model="formData.identityType" placeholder="请选择身份类型" style="width: 100%">
            <el-option label="教职工" :value="1" />
            <el-option label="学生" :value="2" />
            <el-option label="访客" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="formData.roleIds" multiple placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="role in roleList"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, addUser, updateUser, deleteUser, resetPassword, updateUserStatus } from '@/api/user'
import { getAllRoles } from '@/api/role'

const { proxy } = getCurrentInstance()

// ==================== 身份类型映射 ====================
const identityTypeMap = { 1: '教职工', 2: '学生', 3: '访客' }

// ==================== 搜索表单 ====================
const searchForm = reactive({
  username: '',
  realName: '',
  phone: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])
const loading = ref(false)
const roleList = ref([])

// ==================== 分页参数 ====================
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// ==================== 对话框相关 ====================
const dialogVisible = ref(false)
const dialogType = ref('add')
const submitLoading = ref(false)
const formRef = ref(null)

const formData = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  identityType: null,
  roleIds: [],
  status: 1
})

/** 表单校验规则 */
const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

/** 加载用户列表 */
async function loadUserList() {
  loading.value = true
  try {
    const res = await getUserList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    })
    if (res.data.code === 200) {
      tableData.value = res.data.data.list || []
      pagination.total = res.data.data.total || 0
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

/** 加载角色列表（用于下拉选择） */
async function loadRoleList() {
  try {
    const res = await getAllRoles()
    if (res.data.code === 200) {
      roleList.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
  }
}

/** 搜索 */
function handleSearch() {
  pagination.pageNum = 1
  loadUserList()
}

/** 重置搜索 */
function handleReset() {
  searchForm.username = ''
  searchForm.realName = ''
  searchForm.phone = ''
  pagination.pageNum = 1
  loadUserList()
}

/** 分页大小改变 */
function handleSizeChange(size) {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadUserList()
}

/** 页码改变 */
function handleCurrentChange(page) {
  pagination.pageNum = page
  loadUserList()
}

/** 重置表单数据 */
function resetFormData() {
  formData.id = null
  formData.username = ''
  formData.password = ''
  formData.realName = ''
  formData.phone = ''
  formData.email = ''
  formData.identityType = null
  formData.roleIds = []
  formData.status = 1
}

/** 新增用户 */
function handleAdd() {
  resetFormData()
  dialogType.value = 'add'
  dialogVisible.value = true
  // 等待对话框渲染后清除校验状态
  setTimeout(() => formRef.value?.clearValidate(), 0)
}

/** 编辑用户 */
function handleEdit(row) {
  resetFormData()
  dialogType.value = 'edit'
  Object.assign(formData, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    phone: row.phone,
    email: row.email,
    identityType: row.identityType,
    roleIds: (row.roles && row.roles.map(r => r.id)) || row.roleIds || [],
    status: row.status
  })
  dialogVisible.value = true
  setTimeout(() => formRef.value?.clearValidate(), 0)
}

/** 提交表单 */
async function handleSubmit() {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    const api = dialogType.value === 'add' ? addUser : updateUser
    const res = await api({ ...formData })
    if (res.data.code === 200) {
      ElMessage.success(dialogType.value === 'add' ? '新增成功' : '编辑成功')
      dialogVisible.value = false
      loadUserList()
    }
  } catch (error) {
    if (error !== false) console.error('操作失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/** 切换用户启用/禁用状态 */
async function handleStatusChange(row, val) {
  const newStatus = val ? 1 : 0
  try {
    await ElMessageBox.confirm(
      `确认${newStatus === 1 ? '启用' : '禁用'}用户 "${row.username}" 吗？`,
      '提示',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return
  }
  row.statusLoading = true
  try {
    const res = await updateUserStatus(row.id, newStatus)
    if (res.data.code === 200) {
      row.status = newStatus
      ElMessage.success('状态修改成功')
    }
  } catch (error) {
    console.error('修改状态失败:', error)
  } finally {
    row.statusLoading = false
  }
}

/** 重置密码 */
function handleResetPassword(row) {
  ElMessageBox.confirm(`确认重置用户 "${row.username}" 的密码吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await resetPassword(row.id)
      if (res.data.code === 200) {
        ElMessage.success('密码重置成功')
      }
    } catch (error) {
      console.error('重置密码失败:', error)
    }
  }).catch(() => {})
}

/** 删除用户 */
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除用户 "${row.username}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteUser(row.id)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        loadUserList()
      }
    } catch (error) {
      console.error('删除用户失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadUserList()
  loadRoleList()
})
</script>

<style scoped>
.user-manage {
  padding: 16px;
}

.search-card {
  margin-bottom: 16px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.table-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
