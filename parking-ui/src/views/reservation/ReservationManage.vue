<template>
  <!-- 预约管理页面（管理员） -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select
        v-model="queryParams.status"
        placeholder="预约状态"
        clearable
        style="width: 180px"
      >
        <el-option label="全部" value="" />
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
        <el-option label="已取消" :value="3" />
        <el-option label="已入场" :value="4" />
        <el-option label="已完成" :value="5" />
      </el-select>
      <el-input
        v-model="queryParams.plateNumber"
        placeholder="请输入车牌号"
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

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="reservationCode" label="预约编号" show-overflow-tooltip />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="真实姓名" />
      <el-table-column label="身份" width="90">
        <template #default="{ row }">
          <el-tag :type="identityTagType[row.identityType] || 'info'" effect="plain">
            {{ identityTypeMap[row.identityType] || '未知' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lotName" label="停车场" show-overflow-tooltip />
      <el-table-column prop="spaceCode" label="车位编号" />
      <el-table-column prop="plateNumber" label="车牌号" />
      <el-table-column label="预约开始">
        <template #default="{ row }">
          {{ proxy.$formatDate(row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column label="预约结束">
        <template #default="{ row }">
          {{ proxy.$formatDate(row.endTime) }}
        </template>
      </el-table-column>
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
      <el-table-column label="操作">
        <template #default="{ row }">
          <!-- 审核操作（仅管理员） -->
          <template v-if="row.status === 0 && isAdmin">
            <el-button type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
          </template>
          <!-- 取消（仅管理员可取消） -->
          <el-button
            v-if="(row.status === 0 || row.status === 1) && isAdmin"
            type="warning"
            link
            @click="handleCancel(row)"
          >取消</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, getCurrentInstance, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReservationList, approveReservation, rejectReservation, cancelReservation } from '@/api/reservation'
import { useUserStore } from '@/store/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

// 预约状态映射
const statusMap = {
  0: '待审核', 1: '已通过', 2: '已拒绝',
  3: '已取消', 4: '已入场', 5: '已完成'
}
const statusTagType = {
  0: 'warning', 1: 'success', 2: 'danger',
  3: 'info', 4: '', 5: 'success'
}

// 身份类型映射
const identityTypeMap = { 1: '教职工', 2: '学生', 3: '访客' }
const identityTagType = { 1: 'success', 2: '', 3: 'warning' }

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: '',
  plateNumber: ''
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/** 获取预约列表 */
const fetchList = async () => {
  loading.value = true
  try {
    const res = await getReservationList(queryParams)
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
  queryParams.status = ''
  queryParams.plateNumber = ''
  queryParams.pageNum = 1
  fetchList()
}

/** 审批通过 */
const handleApprove = (row) => {
  ElMessageBox.confirm('确定通过该预约申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    const res = await approveReservation(row.id)
    if (res.data.code === 200) {
      ElMessage.success('已通过')
      fetchList()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  }).catch(() => {})
}

/** 拒绝预约 */
const handleReject = (row) => {
  ElMessageBox.confirm('确定拒绝该预约申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await rejectReservation(row.id)
    if (res.data.code === 200) {
      ElMessage.success('已拒绝')
      fetchList()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  }).catch(() => {})
}

/** 取消预约 */
const handleCancel = (row) => {
  ElMessageBox.confirm('确定取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await cancelReservation(row.id)
    if (res.data.code === 200) {
      ElMessage.success('已取消')
      fetchList()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchList()
})
</script>
