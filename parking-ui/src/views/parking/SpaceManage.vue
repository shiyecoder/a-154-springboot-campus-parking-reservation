<template>
  <!-- 车位管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select
        v-model="queryParams.lotId"
        placeholder="选择停车场"
        clearable
        style="width: 180px"
      >
        <el-option
          v-for="lot in lotList"
          :key="lot.id"
          :label="lot.name"
          :value="lot.id"
        />
      </el-select>
      <el-input
        v-model="queryParams.spaceCode"
        placeholder="请输入车位编号"
        clearable
        style="width: 180px"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="queryParams.spaceType"
        placeholder="车位类型"
        clearable
        style="width: 180px"
      >
        <el-option label="全部" value="" />
        <el-option label="普通" value="normal" />
        <el-option label="充电桩" value="charging" />
        <el-option label="无障碍" value="disabled" />
      </el-select>
      <el-select
        v-model="queryParams.status"
        placeholder="状态"
        clearable
        style="width: 180px"
      >
        <el-option label="全部" value="" />
        <el-option label="空闲" :value="0" />
        <el-option label="已预约" :value="1" />
        <el-option label="使用中" :value="2" />
        <el-option label="维护中" :value="3" />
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
      <div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增车位
        </el-button>
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          <el-icon><Delete /></el-icon>批量删除
        </el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <el-table
      :data="tableData"
      border
      stripe
      v-loading="loading"
      @selection-change="handleSelectionChange"
    >
      <el-table-column v-if="isAdmin" type="selection" width="50" />
      <el-table-column prop="lotName" label="所属停车场" show-overflow-tooltip />
      <el-table-column prop="spaceCode" label="车位编号" />
      <el-table-column label="车位类型">
        <template #default="{ row }">
          {{ spaceTypeMap[row.spaceType] || row.spaceType }}
        </template>
      </el-table-column>
      <el-table-column prop="floor" label="楼层" />
      <el-table-column prop="area" label="区域" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusTagType[row.status]">
            {{ statusMap[row.status] }}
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
      :title="isEdit ? '编辑车位' : '新增车位'"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="所属停车场" prop="lotId">
          <el-select v-model="form.lotId" placeholder="请选择停车场" style="width: 100%">
            <el-option
              v-for="lot in lotList"
              :key="lot.id"
              :label="lot.name"
              :value="lot.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="车位编号" prop="spaceCode">
          <el-input v-model="form.spaceCode" placeholder="请输入车位编号" />
        </el-form-item>
        <el-form-item label="车位类型" prop="spaceType">
          <el-select v-model="form.spaceType" placeholder="请选择车位类型" style="width: 100%">
            <el-option label="普通" value="normal" />
            <el-option label="充电桩" value="charging" />
            <el-option label="无障碍" value="disabled" />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input v-model="form.floor" placeholder="请输入楼层" />
        </el-form-item>
        <el-form-item label="区域" prop="area">
          <el-input v-model="form.area" placeholder="请输入区域" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="空闲" :value="0" />
            <el-option label="已预约" :value="1" />
            <el-option label="使用中" :value="2" />
            <el-option label="维护中" :value="3" />
          </el-select>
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
import { getSpaceList, addSpace, updateSpace, deleteSpace, deleteBatchSpaces } from '@/api/parkingSpace'
import { getAllLots } from '@/api/parkingLot'
import { useUserStore } from '@/store/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

// 车位类型映射
const spaceTypeMap = { normal: '普通', charging: '充电桩', disabled: '无障碍' }

// 车位状态映射
const statusMap = { 0: '空闲', 1: '已预约', 2: '使用中', 3: '维护中' }
const statusTagType = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }

// 停车场下拉列表
const lotList = ref([])

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  lotId: '',
  spaceCode: '',
  spaceType: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 多选相关
const selectedIds = ref([])

// 对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const form = reactive({
  id: null,
  lotId: '',
  spaceCode: '',
  spaceType: '',
  floor: '',
  area: '',
  status: 0
})

// 表单校验规则
const formRules = {
  lotId: [{ required: true, message: '请选择所属停车场', trigger: 'change' }],
  spaceCode: [{ required: true, message: '请输入车位编号', trigger: 'blur' }],
  spaceType: [{ required: true, message: '请选择车位类型', trigger: 'change' }]
}

/** 获取停车场下拉列表 */
const fetchLotList = async () => {
  try {
    const res = await getAllLots()
    if (res.data.code === 200) {
      lotList.value = res.data.data
    }
  } catch {
    // 静默处理
  }
}

/** 获取车位列表 */
const fetchList = async () => {
  loading.value = true
  try {
    const res = await getSpaceList(queryParams)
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
  queryParams.lotId = ''
  queryParams.spaceCode = ''
  queryParams.spaceType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchList()
}

/** 多选变化 */
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

/** 重置表单 */
const resetForm = () => {
  form.id = null
  form.lotId = ''
  form.spaceCode = ''
  form.spaceType = ''
  form.floor = ''
  form.area = ''
  form.status = 0
}

/** 新增车位 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑车位 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    lotId: row.lotId,
    spaceCode: row.spaceCode,
    spaceType: row.spaceType,
    floor: row.floor,
    area: row.area,
    status: row.status
  })
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const api = isEdit.value ? updateSpace : addSpace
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

/** 删除车位 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该车位吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteSpace(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  }).catch(() => {})
}

/** 批量删除 */
const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个车位吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteBatchSpaces(selectedIds.value)
    if (res.data.code === 200) {
      ElMessage.success('批量删除成功')
      fetchList()
    } else {
      ElMessage.error(res.data.message || '批量删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchLotList()
  fetchList()
})
</script>
