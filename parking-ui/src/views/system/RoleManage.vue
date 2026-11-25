<template>
  <!-- 角色管理页面 -->
  <div class="role-manage">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="角色名称">
          <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable style="width: 180px" />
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
          <span>角色列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增角色
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="roleCode" label="角色编码" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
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
            <el-button type="success" link @click="handleAssignMenus(row)">分配菜单</el-button>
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

    <!-- 新增/编辑角色对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增角色' : '编辑角色'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="85px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="formData.roleCode" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单对话框 -->
    <el-dialog
      v-model="menuDialogVisible"
      title="分配菜单"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-tree
        ref="menuTreeRef"
        :data="menuTreeData"
        show-checkbox
        node-key="id"
        :props="{ label: 'menuName', children: 'children' }"
        :default-checked-keys="checkedMenuIds"
        :default-expand-all="true"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSaveMenus" :loading="menuSubmitLoading">保 存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, addRole, updateRole, deleteRole, assignMenus } from '@/api/role'
import { getMenuTree } from '@/api/menu'

const { proxy } = getCurrentInstance()

// ==================== 搜索表单 ====================
const searchForm = reactive({
  roleName: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])
const loading = ref(false)

// ==================== 分页参数 ====================
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// ==================== 新增/编辑对话框 ====================
const dialogVisible = ref(false)
const dialogType = ref('add')
const submitLoading = ref(false)
const formRef = ref(null)

const formData = reactive({
  id: null,
  roleCode: '',
  roleName: '',
  description: '',
  status: 1
})

/** 表单校验规则 */
const formRules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

// ==================== 分配菜单对话框 ====================
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)
const menuSubmitLoading = ref(false)

/**
 * 过滤菜单树，隐藏菜单管理节点（id=23）
 * @param {Array} tree - 菜单树数据
 * @returns {Array} 过滤后的菜单树
 */
function filterMenuTree(tree) {
  return tree
    .filter(node => node.id !== 23)
    .map(node => ({
      ...node,
      children: node.children ? filterMenuTree(node.children) : []
    }))
}

/**
 * 获取所有叶子节点的 ID
 * el-tree 在父节点被勾选时会自动勾选所有子节点，
 * 所以只需设置叶子节点为选中状态即可
 */
function getLeafNodeIds(menuIds, treeData) {
  const leafIds = []
  function traverse(nodes) {
    for (const node of nodes) {
      if (node.children && node.children.length > 0) {
        traverse(node.children)
      } else {
        if (menuIds.includes(node.id)) {
          leafIds.push(node.id)
        }
      }
    }
  }
  traverse(treeData)
  return leafIds
}

/** 加载角色列表 */
async function loadRoleList() {
  loading.value = true
  try {
    const res = await getRoleList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    })
    if (res.data.code === 200) {
      tableData.value = res.data.data.list || []
      pagination.total = res.data.data.total || 0
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
  } finally {
    loading.value = false
  }
}

/** 搜索 */
function handleSearch() {
  pagination.pageNum = 1
  loadRoleList()
}

/** 重置搜索 */
function handleReset() {
  searchForm.roleName = ''
  pagination.pageNum = 1
  loadRoleList()
}

/** 分页大小改变 */
function handleSizeChange(size) {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadRoleList()
}

/** 页码改变 */
function handleCurrentChange(page) {
  pagination.pageNum = page
  loadRoleList()
}

/** 重置表单数据 */
function resetFormData() {
  formData.id = null
  formData.roleCode = ''
  formData.roleName = ''
  formData.description = ''
  formData.status = 1
}

/** 新增角色 */
function handleAdd() {
  resetFormData()
  dialogType.value = 'add'
  dialogVisible.value = true
  setTimeout(() => formRef.value?.clearValidate(), 0)
}

/** 编辑角色 */
function handleEdit(row) {
  resetFormData()
  dialogType.value = 'edit'
  Object.assign(formData, {
    id: row.id,
    roleCode: row.roleCode,
    roleName: row.roleName,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
  setTimeout(() => formRef.value?.clearValidate(), 0)
}

/** 提交新增/编辑表单 */
async function handleSubmit() {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    const api = dialogType.value === 'add' ? addRole : updateRole
    const res = await api({ ...formData })
    if (res.data.code === 200) {
      ElMessage.success(dialogType.value === 'add' ? '新增成功' : '编辑成功')
      dialogVisible.value = false
      loadRoleList()
    }
  } catch (error) {
    if (error !== false) console.error('操作失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/** 删除角色 */
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除角色 "${row.roleName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteRole(row.id)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        loadRoleList()
      }
    } catch (error) {
      console.error('删除角色失败:', error)
    }
  }).catch(() => {})
}

/** 打开分配菜单对话框 */
async function handleAssignMenus(row) {
  currentRoleId.value = row.id
  checkedMenuIds.value = []

  try {
    // 加载菜单树
    const res = await getMenuTree()
    if (res.data.code === 200) {
      menuTreeData.value = filterMenuTree(res.data.data || [])
    }

    // 设置已分配的菜单（取叶子节点以避免 el-tree 联动问题）
    const existingMenuIds = row.menuIds || []
    checkedMenuIds.value = getLeafNodeIds(existingMenuIds, menuTreeData.value)

    menuDialogVisible.value = true
  } catch (error) {
    console.error('加载菜单树失败:', error)
  }
}

/** 保存菜单分配 */
async function handleSaveMenus() {
  menuSubmitLoading.value = true
  try {
    // 获取选中和半选中的节点 ID（半选中表示子节点部分勾选的父节点）
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]

    const res = await assignMenus({
      roleId: currentRoleId.value,
      menuIds
    })
    if (res.data.code === 200) {
      ElMessage.success('分配菜单成功')
      menuDialogVisible.value = false
      loadRoleList()
    }
  } catch (error) {
    console.error('分配菜单失败:', error)
  } finally {
    menuSubmitLoading.value = false
  }
}

onMounted(() => {
  loadRoleList()
})
</script>

<style scoped>
.role-manage {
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
