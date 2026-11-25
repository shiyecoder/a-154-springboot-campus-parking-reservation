<template>
  <!-- 停车场管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.name"
        placeholder="请输入停车场名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="queryParams.status"
        placeholder="状态"
        clearable
        style="width: 180px"
      >
        <el-option label="全部" value="" />
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>搜索
      </el-button>
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>重置
      </el-button>
    </div>

    <!-- 工具栏（仅管理员） -->
    <div class="toolbar" v-if="isAdmin">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增停车场
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="name" label="停车场名称" show-overflow-tooltip />
      <el-table-column prop="location" label="位置" show-overflow-tooltip />
      <el-table-column prop="totalSpaces" label="总车位数" />
      <el-table-column label="图片">
        <template #default="{ row }">
          <el-image
            v-if="row.image"
            :src="baseUrl + row.image"
            :preview-src-list="[baseUrl + row.image]"
            style="width: 60px; height: 40px"
            fit="cover"
            preview-teleported
          />
          <span v-else>暂无图片</span>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-switch
            v-if="isAdmin"
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleStatusChange(row)"
          />
          <el-tag v-else :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">
          {{ proxy.$formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" v-if="isAdmin">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[5, 10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchList"
        @current-change="fetchList"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑停车场' : '新增停车场'"
      width="560px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="停车场名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入停车场名称" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入停车场位置" />
        </el-form-item>
        <el-form-item label="总车位数" prop="totalSpaces">
          <el-input-number v-model="form.totalSpaces" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <el-upload
            class="lot-uploader"
            action="/api/file/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <el-image
              v-if="form.image"
              :src="baseUrl + form.image"
              style="width: 120px; height: 80px"
              fit="cover"
            />
            <el-icon v-else class="lot-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, getCurrentInstance, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLotList, addLot, updateLot, deleteLot, updateLotStatus } from '@/api/parkingLot'
import { useUserStore } from '@/store/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

// 图片基础地址
const baseUrl = 'http://localhost:8082'

// 上传请求头（携带 token）
const uploadHeaders = {
  Authorization: localStorage.getItem('token')
}

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const form = reactive({
  id: null,
  name: '',
  location: '',
  totalSpaces: 0,
  description: '',
  image: ''
})

// 表单校验规则
const formRules = {
  name: [{ required: true, message: '请输入停车场名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入停车场位置', trigger: 'blur' }],
  totalSpaces: [{ required: true, message: '请输入总车位数', trigger: 'blur' }]
}

/** 获取停车场列表 */
const fetchList = async () => {
  loading.value = true
  try {
    const res = await getLotList(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

/** 重置搜索条件 */
const handleReset = () => {
  queryParams.name = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchList()
}

/** 重置表单数据 */
const resetForm = () => {
  form.id = null
  form.name = ''
  form.location = ''
  form.totalSpaces = 0
  form.description = ''
  form.image = ''
}

/** 新增停车场 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑停车场 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    location: row.location,
    totalSpaces: row.totalSpaces,
    description: row.description,
    image: row.image
  })
  dialogVisible.value = true
}

/** 提交表单（新增/编辑） */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const api = isEdit.value ? updateLot : addLot
      const res = await api({ ...form })
      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
        dialogVisible.value = false
        fetchList()
      } else {
        ElMessage.error(res.data.message || '操作失败')
      }
    } finally {
      submitLoading.value = false
    }
  })
}

/** 删除停车场 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该停车场吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteLot(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  }).catch(() => {})
}

/** 切换停车场状态 */
const handleStatusChange = async (row) => {
  try {
    const res = await updateLotStatus(row.id, row.status)
    if (res.data.code === 200) {
      ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
    } else {
      ElMessage.error(res.data.message || '状态更新失败')
      row.status = row.status === 1 ? 0 : 1
    }
  } catch {
    row.status = row.status === 1 ? 0 : 1
  }
}

/** 图片上传成功回调 */
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.image = response.data?.url || response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

/** 上传前校验 */
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
/* 图片上传组件样式 */
.lot-uploader {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
  width: 120px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}

.lot-uploader:hover {
  border-color: var(--el-color-primary);
}

.lot-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>
