<template>
  <!-- 违章记录管理页面 -->
  <div class="violation-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <!-- 车牌号搜索 -->
        <el-form-item label="车牌号">
          <el-input
            v-model="searchForm.plateNumber"
            placeholder="请输入车牌号"
            clearable
          />
        </el-form-item>
        <!-- 状态筛选 -->
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 180px"
          >
            <el-option label="全部" value="" />
            <el-option label="未处理" :value="0" />
            <el-option label="已处理" :value="1" />
          </el-select>
        </el-form-item>
        <!-- 操作按钮 -->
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
    <el-card class="table-card" shadow="never">
      <!-- 添加按钮（仅管理员可见） -->
      <div class="table-header" v-if="isAdmin">
        <el-button type="primary" @click="showAddDialog">
          <el-icon><Plus /></el-icon>添加违章记录
        </el-button>
      </div>

      <!-- 违章记录表格 -->
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="plateNumber" label="车牌号" />
        <el-table-column prop="violationType" label="违规类型">
          <template #default="{ row }">
            {{ violationTypeMap[row.violationType] || row.violationType }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="违规描述" show-overflow-tooltip />
        <el-table-column prop="location" label="违规地点" />
        <el-table-column prop="fineAmount" label="罚款金额">
          <template #default="{ row }">
            ¥{{ Number(row.fineAmount).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">未处理</el-tag>
            <el-tag v-else type="success">已处理</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">
            {{ proxy.$formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <!-- 仅管理员可操作未处理记录 -->
            <el-button
              v-if="row.status === 0 && isAdmin"
              type="primary"
              link
              @click="showHandleDialog(row)"
            >处理</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="searchForm.pageNum"
          v-model:page-size="searchForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 添加违章记录对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加违章记录"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="addRules"
        label-width="100px"
      >
        <!-- 用户ID -->
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model.number="addForm.userId" placeholder="请输入用户ID" />
        </el-form-item>
        <!-- 车牌号 -->
        <el-form-item label="车牌号" prop="plateNumber">
          <el-input v-model="addForm.plateNumber" placeholder="请输入车牌号" />
        </el-form-item>
        <!-- 违规类型 -->
        <el-form-item label="违规类型" prop="violationType">
          <el-select
            v-model="addForm.violationType"
            placeholder="请选择违规类型"
            style="width: 180px"
          >
            <el-option label="超时停车" value="overtime" />
            <el-option label="违规停车" value="illegal" />
            <el-option label="损坏设施" value="damage" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <!-- 违规描述 -->
        <el-form-item label="违规描述" prop="description">
          <el-input
            v-model="addForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入违规描述"
          />
        </el-form-item>
        <!-- 违规地点 -->
        <el-form-item label="违规地点" prop="location">
          <el-input v-model="addForm.location" placeholder="请输入违规地点" />
        </el-form-item>
        <!-- 违规图片上传 -->
        <el-form-item label="违规图片">
          <el-upload
            action="/api/file/upload"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :limit="1"
            accept="image/*"
            list-type="picture-card"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <!-- 罚款金额 -->
        <el-form-item label="罚款金额" prop="fineAmount">
          <el-input-number
            v-model="addForm.fineAmount"
            :min="0"
            :precision="2"
            :step="10"
            placeholder="请输入罚款金额"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleAdd">确定</el-button>
      </template>
    </el-dialog>

    <!-- 处理违章对话框 -->
    <el-dialog
      v-model="handleDialogVisible"
      title="处理违章记录"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="handleFormRef"
        :model="handleForm"
        :rules="handleRules"
        label-width="100px"
      >
        <!-- 处理结果 -->
        <el-form-item label="处理结果" prop="handleResult">
          <el-input
            v-model="handleForm.handleResult"
            type="textarea"
            :rows="4"
            placeholder="请输入处理结果"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getViolationList, addViolation, handleViolation } from '@/api/violation'
import { useUserStore } from '@/store/user'

// 获取全局属性（$formatDate）
const { proxy } = getCurrentInstance()
// 用户状态管理
const userStore = useUserStore()

const isAdmin = computed(() => userStore.isAdmin)

// 违规类型映射表
const violationTypeMap = {
  overtime: '超时停车',
  illegal: '违规停车',
  damage: '损坏设施',
  other: '其他'
}

// ==================== 搜索与列表 ====================

// 搜索表单数据
const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  plateNumber: '',
  status: ''
})

// 表格数据
const tableData = ref([])
// 数据总数
const total = ref(0)
// 加载状态
const loading = ref(false)

/**
 * 加载违章记录列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getViolationList(searchForm)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } catch (error) {
    console.error('加载违章记录失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索按钮点击 - 重置页码后查询
 */
const handleSearch = () => {
  searchForm.pageNum = 1
  loadData()
}

/**
 * 重置搜索条件
 */
const handleReset = () => {
  searchForm.plateNumber = ''
  searchForm.status = ''
  searchForm.pageNum = 1
  loadData()
}

// ==================== 添加违章记录 ====================

// 添加对话框可见性
const addDialogVisible = ref(false)
// 添加表单引用
const addFormRef = ref(null)
// 提交按钮加载状态
const submitLoading = ref(false)

// 上传请求头（携带认证 token）
const uploadHeaders = computed(() => ({
  Authorization: localStorage.getItem('token')
}))

// 添加表单数据
const addForm = reactive({
  userId: '',
  plateNumber: '',
  violationType: '',
  description: '',
  location: '',
  image: '',
  fineAmount: 0
})

// 添加表单校验规则
const addRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  violationType: [{ required: true, message: '请选择违规类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入违规描述', trigger: 'blur' }],
  location: [{ required: true, message: '请输入违规地点', trigger: 'blur' }],
  fineAmount: [{ required: true, message: '请输入罚款金额', trigger: 'blur' }]
}

/**
 * 显示添加对话框并重置表单
 */
const showAddDialog = () => {
  // 重置表单数据
  addForm.userId = ''
  addForm.plateNumber = ''
  addForm.violationType = ''
  addForm.description = ''
  addForm.location = ''
  addForm.image = ''
  addForm.fineAmount = 0
  addDialogVisible.value = true
}

/**
 * 图片上传前校验
 */
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB！')
    return false
  }
  return true
}

/**
 * 图片上传成功回调
 */
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    addForm.image = response.data?.url || response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

/**
 * 提交添加违章记录
 */
const handleAdd = async () => {
  if (!addFormRef.value) return
  await addFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = await addViolation(addForm)
      if (res.data.code === 200) {
        ElMessage.success('添加违章记录成功')
        addDialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.data.message || '添加失败')
      }
    } catch (error) {
      console.error('添加违章记录失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// ==================== 处理违章记录 ====================

// 处理对话框可见性
const handleDialogVisible = ref(false)
// 处理表单引用
const handleFormRef = ref(null)
// 当前要处理的记录ID
const currentId = ref(null)

// 处理表单数据
const handleForm = reactive({
  handleResult: ''
})

// 处理表单校验规则
const handleRules = {
  handleResult: [{ required: true, message: '请输入处理结果', trigger: 'blur' }]
}

/**
 * 显示处理违章对话框
 */
const showHandleDialog = (row) => {
  currentId.value = row.id
  handleForm.handleResult = ''
  handleDialogVisible.value = true
}

/**
 * 提交处理违章记录
 */
const handleSubmit = async () => {
  if (!handleFormRef.value) return
  await handleFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = await handleViolation(currentId.value, handleForm)
      if (res.data.code === 200) {
        ElMessage.success('处理成功')
        handleDialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.data.message || '处理失败')
      }
    } catch (error) {
      console.error('处理违章记录失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// 页面挂载时加载数据
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 搜索卡片底部间距 */
.search-card {
  margin-bottom: 16px;
}

/* 表格顶部工具栏 */
.table-header {
  margin-bottom: 16px;
}

/* 分页组件容器 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
