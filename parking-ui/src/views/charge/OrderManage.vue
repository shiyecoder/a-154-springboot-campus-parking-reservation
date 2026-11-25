<template>
  <!-- 订单管理页面（管理员） -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.orderCode"
        placeholder="请输入订单编号"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="queryParams.status"
        placeholder="订单状态"
        clearable
        style="width: 180px"
      >
        <el-option label="全部" value="" />
        <el-option label="待支付" :value="0" />
        <el-option label="已支付" :value="1" />
      </el-select>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>搜索
      </el-button>
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>重置
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="orderCode" label="订单编号" show-overflow-tooltip />
      <el-table-column v-if="isAdmin" prop="username" label="用户名" />
      <el-table-column v-if="isAdmin" prop="realName" label="真实姓名" />
      <el-table-column prop="lotName" label="停车场" show-overflow-tooltip />
      <el-table-column prop="spaceCode" label="车位" />
      <el-table-column prop="plateNumber" label="车牌号" />
      <el-table-column label="入场时间">
        <template #default="{ row }">
          {{ proxy.$formatDate(row.checkInTime) }}
        </template>
      </el-table-column>
      <el-table-column label="离场时间">
        <template #default="{ row }">
          {{ row.checkOutTime ? proxy.$formatDate(row.checkOutTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="时长">
        <template #default="{ row }">
          {{ formatDuration(row.duration) }}
        </template>
      </el-table-column>
      <el-table-column label="金额">
        <template #default="{ row }">
          ¥{{ Number(row.amount).toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column label="支付方式">
        <template #default="{ row }">
          {{ payMethodMap[row.payMethod] || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'warning' : 'success'">
            {{ row.status === 0 ? '待支付' : '已支付' }}
          </el-tag>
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
import { getOrderList } from '@/api/order'
import { useUserStore } from '@/store/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

// 支付方式映射
const payMethodMap = { cash: '现金', wechat: '微信', alipay: '支付宝' }

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  orderCode: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/**
 * 将分钟数格式化为 "X小时Y分" 的形式
 * 如果传入的是秒数或毫秒数，会根据数值大小自动判断
 */
const formatDuration = (minutes) => {
  if (!minutes && minutes !== 0) return '-'
  const m = Number(minutes)
  if (m <= 0) return '0分'
  const hours = Math.floor(m / 60)
  const mins = m % 60
  if (hours > 0 && mins > 0) return `${hours}小时${mins}分`
  if (hours > 0) return `${hours}小时`
  return `${mins}分`
}

/** 获取订单列表 */
const fetchList = async () => {
  loading.value = true
  try {
    const res = await getOrderList(queryParams)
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
  queryParams.orderCode = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchList()
}

onMounted(() => {
  fetchList()
})
</script>
