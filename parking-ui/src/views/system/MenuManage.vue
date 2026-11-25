<template>
  <!-- 菜单管理页面 -->
  <div class="menu-manage">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>菜单列表</span>
          <el-button type="primary" @click="handleAdd(null)">
            <el-icon><Plus /></el-icon>新增菜单
          </el-button>
        </div>
      </template>

      <!-- 树形表格 -->
      <el-table
        :data="menuList"
        border
        row-key="id"
        :tree-props="{ children: 'children' }"
        v-loading="loading"
      >
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="icon" label="图标">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-if="row.icon" style="margin-left: 4px">{{ row.icon }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" />
        <el-table-column prop="menuType" label="类型">
          <template #default="{ row }">
            <el-tag :type="menuTypeTagMap[row.menuType]">
              {{ menuTypeMap[row.menuType] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="permission" label="权限标识" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template #default="{ row }">
            <!-- 目录和菜单类型允许新增子菜单 -->
            <el-button v-if="row.menuType !== 2" type="success" link @click="handleAdd(row)">新增</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑菜单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增菜单' : '编辑菜单'"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="85px">
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuTreeOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            placeholder="请选择上级菜单（为空则为顶级）"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-select v-model="formData.menuType" placeholder="请选择菜单类型" style="width: 100%">
            <el-option label="目录" :value="0" />
            <el-option label="菜单" :value="1" />
            <el-option label="按钮" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="formData.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="权限标识" prop="permission" v-if="formData.menuType === 2">
          <el-input v-model="formData.permission" placeholder="请输入权限标识，如 user:add" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" controls-position="right" style="width: 100%" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuList, addMenu, updateMenu, deleteMenu } from '@/api/menu'

// ==================== 菜单类型映射 ====================
const menuTypeMap = { 0: '目录', 1: '菜单', 2: '按钮' }
const menuTypeTagMap = { 0: '', 1: 'success', 2: 'warning' }

// ==================== 表格数据 ====================
const menuList = ref([])
const loading = ref(false)

// ==================== 对话框相关 ====================
const dialogVisible = ref(false)
const dialogType = ref('add')
const submitLoading = ref(false)
const formRef = ref(null)

const formData = reactive({
  id: null,
  menuName: '',
  parentId: null,
  menuType: 0,
  path: '',
  component: '',
  icon: '',
  permission: '',
  sortOrder: 0,
  status: 1
})

/** 表单校验规则 */
const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

/** 上级菜单树形选项（在原始数据前添加"顶级菜单"选项） */
const menuTreeOptions = computed(() => {
  return [{ id: 0, menuName: '顶级菜单', children: menuList.value }]
})

/** 加载菜单列表 */
async function loadMenuList() {
  loading.value = true
  try {
    const res = await getMenuList()
    if (res.data.code === 200) {
      menuList.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取菜单列表失败:', error)
  } finally {
    loading.value = false
  }
}

/** 重置表单数据 */
function resetFormData() {
  formData.id = null
  formData.menuName = ''
  formData.parentId = null
  formData.menuType = 0
  formData.path = ''
  formData.component = ''
  formData.icon = ''
  formData.permission = ''
  formData.sortOrder = 0
  formData.status = 1
}

/** 新增菜单（parentRow 为父节点，为 null 则新增顶级菜单） */
function handleAdd(parentRow) {
  resetFormData()
  dialogType.value = 'add'
  if (parentRow) {
    formData.parentId = parentRow.id
  }
  dialogVisible.value = true
  setTimeout(() => formRef.value?.clearValidate(), 0)
}

/** 编辑菜单 */
function handleEdit(row) {
  resetFormData()
  dialogType.value = 'edit'
  Object.assign(formData, {
    id: row.id,
    menuName: row.menuName,
    parentId: row.parentId,
    menuType: row.menuType,
    path: row.path,
    component: row.component,
    icon: row.icon,
    permission: row.permission || '',
    sortOrder: row.sortOrder,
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
    const api = dialogType.value === 'add' ? addMenu : updateMenu
    const res = await api({ ...formData })
    if (res.data.code === 200) {
      ElMessage.success(dialogType.value === 'add' ? '新增成功' : '编辑成功')
      dialogVisible.value = false
      loadMenuList()
    }
  } catch (error) {
    if (error !== false) console.error('操作失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/** 删除菜单 */
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除菜单 "${row.menuName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteMenu(row.id)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        loadMenuList()
      }
    } catch (error) {
      console.error('删除菜单失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadMenuList()
})
</script>

<style scoped>
.menu-manage {
  padding: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
