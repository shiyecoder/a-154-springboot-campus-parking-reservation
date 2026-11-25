<template>
  <!-- 收费规则管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.ruleName"
        placeholder="请输入规则名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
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
        <el-icon><Plus /></el-icon>新增规则
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="ruleName" label="规则名称" show-overflow-tooltip />
      <el-table-column label="所属停车场" min-width="110">
        <template #default="{ row }">
          {{ row.lotName || '通用规则' }}
        </template>
      </el-table-column>
      <el-table-column label="车位类型" width="90">
        <template #default="{ row }">
          {{ spaceTypeMap[row.spaceType] || row.spaceType }}
        </template>
      </el-table-column>
      <el-table-column label="每小时费用" width="100">
        <template #default="{ row }">
          ¥{{ Number(row.pricePerHour).toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column label="每日封顶" width="90">
        <template #default="{ row }">
          ¥{{ Number(row.maxPricePerDay).toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="freeMinutes" label="免费时长" width="80">
        <template #default="{ row }">
          {{ row.freeMinutes }}分钟
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column label="状态" width="70">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" v-if="isAdmin">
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
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchList"
        @current-change="fetchList"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑收费规则' : '新增收费规则'"
      width="540px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="110px"
      >
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="form.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="所属停车场" prop="lotId">
          <el-select v-model="form.lotId" placeholder="请选择停车场" clearable style="width: 100%">
            <el-option
              v-for="lot in lotList"
              :key="lot.id"
              :label="lot.name"
              :value="lot.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="车位类型" prop="spaceType">
          <el-select v-model="form.spaceType" placeholder="请选择车位类型" style="width: 100%">
            <el-option label="普通" value="normal" />
            <el-option label="充电桩" value="charging" />
            <el-option label="无障碍" value="disabled" />
          </el-select>
        </el-form-item>
        <el-form-item label="每小时费用" prop="pricePerHour">
          <el-input-number v-model="form.pricePerHour" :min="0" :precision="2" :step="0.5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="每日封顶" prop="maxPricePerDay">
          <el-input-number v-model="form.maxPricePerDay" :min="0" :precision="2" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="免费时长(分钟)" prop="freeMinutes">
          <el-input-number v-model="form.freeMinutes" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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
import { getRuleList, addRule, updateRule, deleteRule } from '@/api/chargeRule'
import { getAllLots } from '@/api/parkingLot'
import { useUserStore } from '@/store/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const spaceTypeMap = { normal: '普通', charging: '充电桩', disabled: '无障碍' }

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  ruleName: ''
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const lotList = ref([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

const form = reactive({
  id: null,
  ruleName: '',
  lotId: null,
  spaceType: '',
  pricePerHour: 0,
  maxPricePerDay: 0,
  freeMinutes: 0,
  description: '',
  status: 1
})

const formRules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  lotId: [{ required: true, message: '请选择所属停车场', trigger: 'change' }],
  spaceType: [{ required: true, message: '请选择车位类型', trigger: 'change' }],
  pricePerHour: [{ required: true, message: '请输入每小时费用', trigger: 'blur' }],
  maxPricePerDay: [{ required: true, message: '请输入每日封顶金额', trigger: 'blur' }]
}

const fetchLotList = async () => {
  try {
    const res = await getAllLots()
    if (res.data.code === 200) {
      lotList.value = res.data.data || []
    }
  } catch { /* ignore */ }
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getRuleList(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.ruleName = ''
  queryParams.pageNum = 1
  fetchList()
}

const resetForm = () => {
  form.id = null
  form.ruleName = ''
  form.lotId = null
  form.spaceType = ''
  form.pricePerHour = 0
  form.maxPricePerDay = 0
  form.freeMinutes = 0
  form.description = ''
  form.status = 1
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    ruleName: row.ruleName,
    lotId: row.lotId,
    spaceType: row.spaceType,
    pricePerHour: row.pricePerHour,
    maxPricePerDay: row.maxPricePerDay,
    freeMinutes: row.freeMinutes,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const api = isEdit.value ? updateRule : addRule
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

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该收费规则吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteRule(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchList()
  fetchLotList()
})
</script>
