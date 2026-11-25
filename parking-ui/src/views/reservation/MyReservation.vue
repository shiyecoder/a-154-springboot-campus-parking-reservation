<template>
  <!-- 我的预约页面（用户端） -->
  <div class="page-container">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 发起预约 -->
      <el-tab-pane label="发起预约" name="booking">
        <div class="booking-section">
          <!-- 步骤一：选择停车场 -->
          <div class="step-block">
            <h4 class="step-title">第一步：选择停车场</h4>
            <el-select
              v-model="bookingForm.lotId"
              placeholder="请选择停车场"
              style="width: 320px"
              @change="handleLotChange"
            >
              <el-option
                v-for="lot in lotList"
                :key="lot.id"
                :label="lot.name"
                :value="lot.id"
              />
            </el-select>
          </div>

          <!-- 步骤二：选择车位 -->
          <div class="step-block" v-if="bookingForm.lotId">
            <h4 class="step-title">第二步：选择可用车位</h4>
            <el-table
              :data="availableSpaces"
              border
              stripe
              v-loading="spacesLoading"
              highlight-current-row
              @current-change="handleSpaceSelect"
              style="margin-top: 12px"
            >
              <el-table-column prop="spaceCode" label="车位编号" />
              <el-table-column label="车位类型">
                <template #default="{ row }">
                  {{ spaceTypeMap[row.spaceType] || row.spaceType }}
                </template>
              </el-table-column>
              <el-table-column prop="floor" label="楼层" />
              <el-table-column prop="area" label="区域" />
            </el-table>
          </div>

          <!-- 步骤三：填写预约信息 -->
          <div class="step-block" v-if="bookingForm.spaceId">
            <h4 class="step-title">第三步：填写预约信息</h4>
            <el-form
              ref="bookingFormRef"
              :model="bookingForm"
              :rules="bookingRules"
              label-width="100px"
              style="max-width: 500px; margin-top: 12px"
            >
              <el-form-item label="已选车位">
                <el-tag>{{ selectedSpaceCode }}</el-tag>
              </el-form-item>
              <el-form-item label="车牌号" prop="plateNumber">
                <el-input v-model="bookingForm.plateNumber" placeholder="请输入车牌号" />
              </el-form-item>
              <el-form-item label="开始时间" prop="startTime">
                <el-date-picker
                  v-model="bookingForm.startTime"
                  type="datetime"
                  placeholder="请选择开始时间"
                  style="width: 100%"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-form-item>
              <el-form-item label="结束时间" prop="endTime">
                <el-date-picker
                  v-model="bookingForm.endTime"
                  type="datetime"
                  placeholder="请选择结束时间"
                  style="width: 100%"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input v-model="bookingForm.remark" type="textarea" :rows="3" placeholder="请输入备注（选填）" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="submitLoading" @click="handleBookingSubmit">
                  提交预约
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </el-tab-pane>

      <!-- 我的预约记录 -->
      <el-tab-pane label="我的预约记录" name="records">
        <!-- 预约记录表格 -->
        <el-table :data="recordList" border stripe v-loading="recordLoading">
          <el-table-column prop="reservationCode" label="预约编号" show-overflow-tooltip />
          <el-table-column prop="lotName" label="停车场" show-overflow-tooltip />
          <el-table-column prop="spaceCode" label="车位" />
          <el-table-column prop="plateNumber" label="车牌号" />
          <el-table-column label="预约时间">
            <template #default="{ row }">
              {{ proxy.$formatDate(row.startTime) }} ~ {{ proxy.$formatDate(row.endTime) }}
            </template>
          </el-table-column>
          <el-table-column label="状态">
            <template #default="{ row }">
              <el-tag :type="statusTagType[row.status]">
                {{ statusMap[row.status] }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="{ row }">
              <!-- 已通过可签到 -->
              <el-button v-if="row.status === 1" type="success" link @click="handleCheckIn(row)">签到</el-button>
              <!-- 已入场可离场 -->
              <el-button v-if="row.status === 4" type="primary" link @click="handleCheckOut(row)">离场</el-button>
              <!-- 待审核或已通过可取消 -->
              <el-button
                v-if="row.status === 0 || row.status === 1"
                type="danger"
                link
                @click="handleCancelRecord(row)"
              >取消</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="recordParams.pageNum"
            v-model:page-size="recordParams.pageSize"
            :page-sizes="[5, 10, 20, 50]"
            :total="recordTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchRecordList"
            @current-change="fetchRecordList"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, getCurrentInstance, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReservationList, addReservation, cancelReservation, checkIn, checkOut } from '@/api/reservation'
import { getAllLots } from '@/api/parkingLot'
import { getAvailableSpaces } from '@/api/parkingSpace'

const { proxy } = getCurrentInstance()

// 当前激活的标签页
const activeTab = ref('booking')

// 预约状态映射
const statusMap = {
  0: '待审核', 1: '已通过', 2: '已拒绝',
  3: '已取消', 4: '已入场', 5: '已完成'
}
const statusTagType = {
  0: 'warning', 1: 'success', 2: 'danger',
  3: 'info', 4: '', 5: 'success'
}

// 车位类型映射
const spaceTypeMap = { normal: '普通', charging: '充电桩', disabled: '无障碍' }

// 停车场列表
const lotList = ref([])

// ===== 发起预约相关 =====
const availableSpaces = ref([])
const spacesLoading = ref(false)
const selectedSpaceCode = ref('')
const submitLoading = ref(false)
const bookingFormRef = ref(null)

const bookingForm = reactive({
  lotId: '',
  spaceId: '',
  plateNumber: '',
  startTime: '',
  endTime: '',
  remark: ''
})

const bookingRules = {
  plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

// ===== 我的预约记录相关 =====
const recordList = ref([])
const recordTotal = ref(0)
const recordLoading = ref(false)

const recordParams = reactive({
  pageNum: 1,
  pageSize: 10
})

/** 获取停车场列表 */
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

/** 切换停车场，加载可用车位 */
const handleLotChange = async (lotId) => {
  bookingForm.spaceId = ''
  selectedSpaceCode.value = ''
  availableSpaces.value = []
  if (!lotId) return
  spacesLoading.value = true
  try {
    const res = await getAvailableSpaces(lotId)
    if (res.data.code === 200) {
      availableSpaces.value = res.data.data
    }
  } finally {
    spacesLoading.value = false
  }
}

/** 选择车位 */
const handleSpaceSelect = (row) => {
  if (row) {
    bookingForm.spaceId = row.id
    selectedSpaceCode.value = row.spaceCode
  }
}

/** 提交预约 */
const handleBookingSubmit = async () => {
  if (!bookingFormRef.value) return
  await bookingFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = await addReservation({ ...bookingForm })
      if (res.data.code === 200) {
        ElMessage.success('预约提交成功')
        // 重置预约表单
        bookingForm.lotId = ''
        bookingForm.spaceId = ''
        bookingForm.plateNumber = ''
        bookingForm.startTime = ''
        bookingForm.endTime = ''
        bookingForm.remark = ''
        selectedSpaceCode.value = ''
        availableSpaces.value = []
        // 切换到记录页并刷新
        activeTab.value = 'records'
        fetchRecordList()
      } else {
        ElMessage.error(res.data.message || '预约失败')
      }
    } finally {
      submitLoading.value = false
    }
  })
}

/** 获取我的预约记录 */
const fetchRecordList = async () => {
  recordLoading.value = true
  try {
    const res = await getReservationList(recordParams)
    if (res.data.code === 200) {
      recordList.value = res.data.data.list
      recordTotal.value = res.data.data.total
    }
  } finally {
    recordLoading.value = false
  }
}

/** 签到（入场） */
const handleCheckIn = (row) => {
  ElMessageBox.confirm('确定要签到入场吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    const res = await checkIn(row.id)
    if (res.data.code === 200) {
      ElMessage.success('签到成功')
      fetchRecordList()
    } else {
      ElMessage.error(res.data.message || '签到失败')
    }
  }).catch(() => {})
}

/** 离场（签退） */
const handleCheckOut = (row) => {
  ElMessageBox.confirm('确定要离场吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    const res = await checkOut(row.id)
    if (res.data.code === 200) {
      ElMessage.success('离场成功')
      fetchRecordList()
    } else {
      ElMessage.error(res.data.message || '离场失败')
    }
  }).catch(() => {})
}

/** 取消预约 */
const handleCancelRecord = (row) => {
  ElMessageBox.confirm('确定取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await cancelReservation(row.id)
    if (res.data.code === 200) {
      ElMessage.success('已取消')
      fetchRecordList()
    } else {
      ElMessage.error(res.data.message || '取消失败')
    }
  }).catch(() => {})
}

// 切换到记录标签时自动加载数据
watch(activeTab, (val) => {
  if (val === 'records') {
    fetchRecordList()
  }
})

onMounted(() => {
  fetchLotList()
  fetchRecordList()
})
</script>

<style scoped>
/* 预约步骤区块 */
.booking-section {
  padding: 10px 0;
}

.step-block {
  margin-bottom: 28px;
  padding-bottom: 20px;
  border-bottom: 1px dashed var(--el-border-color);
}

.step-block:last-child {
  border-bottom: none;
}

.step-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid var(--el-color-primary);
}
</style>
