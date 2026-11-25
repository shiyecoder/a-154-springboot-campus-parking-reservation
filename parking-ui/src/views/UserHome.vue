<template>
  <div class="user-home">
    <el-row :gutter="16">
      <!-- 左侧主体 -->
      <el-col :span="17">
        <!-- 顶部：个人概览 + 车位总览并排 -->
        <el-row :gutter="16" class="top-row">
          <el-col :span="14">
            <div class="card profile-card">
              <div class="profile-top">
                <el-avatar :size="44" :src="avatarUrl" class="profile-avatar">
                  {{ (userStore.realName || userStore.username || '?').charAt(0) }}
                </el-avatar>
                <div class="profile-info">
                  <div class="profile-name">{{ userStore.realName || userStore.username }}</div>
                  <div class="profile-identity">{{ identityText }}</div>
                </div>
              </div>
              <div class="profile-stats">
                <div class="stat-item" @click="$router.push('/reservation/my')">
                  <div class="stat-num">{{ summaryData.reservationCount }}</div>
                  <div class="stat-label">预约记录</div>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-item" @click="$router.push('/charge/myOrder')">
                  <div class="stat-num">{{ summaryData.orderCount }}</div>
                  <div class="stat-label">订单记录</div>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-item">
                  <div class="stat-num" :class="{ 'text-red': summaryData.violationCount > 0 }">{{ summaryData.violationCount }}</div>
                  <div class="stat-label">违规记录</div>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-item">
                  <div class="stat-num text-orange">¥{{ summaryData.unpaidAmount }}</div>
                  <div class="stat-label">待缴费</div>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="10">
            <div class="card lot-overview-card" v-loading="lotLoading">
              <div class="card-title-row">
                <span class="card-title">车位总览</span>
              </div>
              <div class="lot-overview-body" v-if="lotSummary.total > 0">
                <div class="lot-donut-wrap">
                  <div class="lot-donut">
                    <svg viewBox="0 0 36 36">
                      <path
                        d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
                        fill="none" stroke="#e8ecf1" stroke-width="3.5"
                      />
                      <path
                        d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
                        fill="none" :stroke="lotSummary.usageRate > 90 ? '#e74c3c' : lotSummary.usageRate > 70 ? '#e67e22' : '#2c7be5'"
                        stroke-width="3.5" stroke-linecap="round"
                        :stroke-dasharray="`${lotSummary.usageRate}, 100`"
                      />
                    </svg>
                    <div class="donut-text">
                      <span class="donut-num">{{ lotSummary.usageRate }}%</span>
                    </div>
                  </div>
                </div>
                <div class="lot-overview-nums">
                  <div class="lot-stat">
                    <span class="lot-stat-dot" style="background:#2c7be5"></span>
                    空闲 <b>{{ lotSummary.free }}</b>
                  </div>
                  <div class="lot-stat">
                    <span class="lot-stat-dot" style="background:#e67e22"></span>
                    已占 <b>{{ lotSummary.used }}</b>
                  </div>
                  <div class="lot-stat">
                    <span class="lot-stat-dot" style="background:#e8ecf1"></span>
                    总计 <b>{{ lotSummary.total }}</b>
                  </div>
                </div>
              </div>
              <div v-else class="empty-tip">暂无数据</div>
            </div>
          </el-col>
        </el-row>

        <!-- 我的预约 -->
        <div class="card">
          <div class="card-title-row">
            <span class="card-title">近期预约</span>
            <el-button link type="primary" size="small" @click="$router.push('/reservation/my')">全部</el-button>
          </div>
          <el-table :data="recentReservations" v-loading="reservationLoading" size="small" empty-text="暂无预约记录">
            <el-table-column prop="lotName" label="停车场" min-width="90" show-overflow-tooltip />
            <el-table-column prop="spaceCode" label="车位" width="70" />
            <el-table-column prop="plateNumber" label="车牌" width="95" />
            <el-table-column label="预约时段" min-width="170">
              <template #default="{ row }">
                {{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime).slice(-5) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="reservationStatusType[row.status]" size="small" effect="light">
                  {{ reservationStatusText[row.status] }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 我的订单 -->
        <div class="card">
          <div class="card-title-row">
            <span class="card-title">近期订单</span>
            <el-button link type="primary" size="small" @click="$router.push('/charge/myOrder')">全部</el-button>
          </div>
          <el-table :data="recentOrders" v-loading="orderLoading" size="small" empty-text="暂无订单记录">
            <el-table-column prop="orderCode" label="订单号" min-width="130" show-overflow-tooltip />
            <el-table-column prop="lotName" label="停车场" min-width="90" show-overflow-tooltip />
            <el-table-column prop="plateNumber" label="车牌" width="95" />
            <el-table-column label="金额" width="80" align="right">
              <template #default="{ row }">
                <span class="text-orange">¥{{ (row.amount || 0).toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small" effect="light">
                  {{ row.status === 1 ? '已支付' : '待支付' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <!-- 右侧 -->
      <el-col :span="7">
        <!-- 各停车场 -->
        <div class="card">
          <div class="card-title-row">
            <span class="card-title">各停车场</span>
          </div>
          <div v-loading="lotLoading" class="lot-detail-list">
            <div v-if="parkingLots.length === 0 && !lotLoading" class="empty-tip">暂无停车场</div>
            <div class="lot-row" v-for="lot in parkingLots" :key="lot.id">
              <div class="lot-row-main">
                <el-image
                  v-if="lot.image"
                  :src="baseUrl + lot.image"
                  :preview-src-list="[baseUrl + lot.image]"
                  fit="cover"
                  class="lot-row-img"
                  preview-teleported
                  hide-on-click-modal
                />
                <div v-else class="lot-row-img lot-row-img-empty">
                  <el-icon><Picture /></el-icon>
                </div>
                <div class="lot-row-info">
                  <div class="lot-row-top">
                    <span class="lot-row-name">{{ lot.name }}</span>
                    <span class="lot-row-free" :class="{ 'text-red': getFree(lot) === 0 }">
                      {{ getFree(lot) === 0 ? '已满' : `余 ${getFree(lot)}` }}
                    </span>
                  </div>
                  <el-progress
                    :percentage="getUsedPercent(lot)"
                    :stroke-width="8"
                    :show-text="false"
                    :color="getProgressColor(lot)"
                  />
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 公告 -->
        <div class="card">
          <div class="card-title-row">
            <span class="card-title">公告通知</span>
          </div>
          <div v-loading="noticeLoading">
            <div v-if="notices.length === 0 && !noticeLoading" class="empty-tip">暂无公告</div>
            <div class="notice-item" v-for="item in notices" :key="item.id" @click="showNotice(item)">
              <div class="notice-tag">{{ noticeTypeMap[item.noticeType] || '通知' }}</div>
              <div class="notice-body">
                <div class="notice-title">{{ item.title }}</div>
                <div class="notice-time">{{ formatDate(item.publishTime || item.createTime) }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 违规 -->
        <div class="card" v-if="violations.length > 0">
          <div class="card-title-row">
            <span class="card-title text-red">违规记录</span>
          </div>
          <div class="violation-item" v-for="item in violations" :key="item.id">
            <div>
              <span class="violation-label">{{ violationTypeText[item.violationType] || '其他' }}</span>
              <span class="violation-plate">{{ item.plateNumber }}</span>
            </div>
            <el-tag :type="item.status === 1 ? 'success' : 'danger'" size="small" effect="light">
              {{ item.status === 1 ? '已处理' : '未处理' }}
            </el-tag>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 公告弹窗 -->
    <el-dialog v-model="noticeDialogVisible" :title="currentNotice.title" width="520px">
      <div class="dialog-time">{{ formatTime(currentNotice.createTime) }}</div>
      <div class="dialog-body">{{ currentNotice.content }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onActivated, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getReservationList } from '@/api/reservation'
import { getOrderList } from '@/api/order'
import { getAllLots } from '@/api/parkingLot'
import { getPublishedNotices } from '@/api/notice'
import { getViolationList } from '@/api/violation'

const router = useRouter()
const userStore = useUserStore()

const baseUrl = 'http://localhost:8082'

const identityMap = { 1: '教职工', 2: '学生', 3: '访客' }
const identityText = computed(() => identityMap[userStore.userInfo.identityType] || '用户')

const avatarUrl = computed(() => {
  if (userStore.avatar) return userStore.avatar.startsWith('http') ? userStore.avatar : userStore.avatar
  return ''
})

const reservationStatusText = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已取消', 4: '已入场', 5: '已完成' }
const reservationStatusType = { 0: 'info', 1: 'success', 2: 'danger', 3: 'info', 4: 'warning', 5: '' }
const violationTypeText = { overtime: '超时停放', illegal: '违规停放', damage: '设施损坏', other: '其他' }
const noticeTypeMap = { system: '系统', activity: '活动', maintenance: '维护' }

function formatTime(t) {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 16)
}
function formatDate(t) {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 10)
}
function getFree(lot) {
  return lot.totalSpaces - (lot.usedSpaces || 0)
}
function getUsedPercent(lot) {
  return lot.totalSpaces ? Math.round((lot.usedSpaces || 0) / lot.totalSpaces * 100) : 0
}
function getProgressColor(lot) {
  const p = getUsedPercent(lot)
  if (p > 90) return '#e74c3c'
  if (p > 70) return '#e67e22'
  return '#2c7be5'
}

const recentReservations = ref([])
const reservationLoading = ref(false)
const recentOrders = ref([])
const orderLoading = ref(false)
const parkingLots = ref([])
const lotLoading = ref(false)
const notices = ref([])
const noticeLoading = ref(false)
const violations = ref([])

const summaryData = reactive({
  reservationCount: 0,
  orderCount: 0,
  violationCount: 0,
  unpaidAmount: '0.00'
})

const lotSummary = computed(() => {
  let total = 0, used = 0
  for (const lot of parkingLots.value) {
    total += lot.totalSpaces || 0
    used += lot.usedSpaces || 0
  }
  const free = total - used
  const usageRate = total ? Math.round(used / total * 100) : 0
  return { total, used, free, usageRate }
})

const noticeDialogVisible = ref(false)
const currentNotice = ref({})
function showNotice(item) {
  currentNotice.value = item
  noticeDialogVisible.value = true
}

async function loadReservations() {
  reservationLoading.value = true
  try {
    const res = await getReservationList({ pageNum: 1, pageSize: 5 })
    if (res.data.code === 200) {
      const list = res.data.data.list || []
      recentReservations.value = list
      summaryData.reservationCount = res.data.data.total || list.length
    }
  } catch (e) { /* ignore */ }
  reservationLoading.value = false
}

async function loadOrders() {
  orderLoading.value = true
  try {
    const res = await getOrderList({ pageNum: 1, pageSize: 5 })
    if (res.data.code === 200) {
      const list = res.data.data.list || []
      recentOrders.value = list
      summaryData.orderCount = res.data.data.total || list.length
      let unpaid = 0
      for (const o of list) {
        if (o.status === 0) unpaid += Number(o.amount) || 0
      }
      summaryData.unpaidAmount = unpaid.toFixed(2)
    }
  } catch (e) { /* ignore */ }
  orderLoading.value = false
}

async function loadLots() {
  lotLoading.value = true
  try {
    const res = await getAllLots()
    if (res.data.code === 200) {
      parkingLots.value = res.data.data || []
    }
  } catch (e) { /* ignore */ }
  lotLoading.value = false
}

async function loadNotices() {
  noticeLoading.value = true
  try {
    const res = await getPublishedNotices()
    if (res.data.code === 200) {
      notices.value = (res.data.data || []).slice(0, 5)
    }
  } catch (e) { /* ignore */ }
  noticeLoading.value = false
}

async function loadViolations() {
  try {
    const res = await getViolationList({ pageNum: 1, pageSize: 3 })
    if (res.data.code === 200) {
      const list = res.data.data.list || []
      violations.value = list
      summaryData.violationCount = res.data.data.total || list.length
    }
  } catch (e) { /* ignore */ }
}

function loadAll() {
  loadReservations()
  loadOrders()
  loadLots()
  loadNotices()
  loadViolations()
}

const handleVisibilityChange = () => {
  if (document.visibilityState === 'visible') {
    loadAll()
  }
}

onMounted(() => {
  loadAll()
  document.addEventListener('visibilitychange', handleVisibilityChange)
})

onActivated(() => {
  loadAll()
})

onUnmounted(() => {
  document.removeEventListener('visibilitychange', handleVisibilityChange)
})
</script>

<style scoped>
.user-home {
  max-width: 1200px;
  margin: 0 auto;
}

.card {
  background: #fff;
  border-radius: 6px;
  padding: 16px 18px;
  margin-bottom: 14px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}

.card-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.top-row { margin-bottom: 0; }

/* 个人概览 */
.profile-card {
  padding-bottom: 14px;
}

.profile-top {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.profile-avatar {
  background: #1a3c6e;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  flex-shrink: 0;
}

.profile-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.profile-identity {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.profile-stats {
  display: flex;
  align-items: center;
  background: #f8f9fb;
  border-radius: 6px;
  padding: 12px 0;
}

.stat-item {
  flex: 1;
  text-align: center;
  cursor: pointer;
}

.stat-num {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: #e4e7ed;
}

/* 车位总览 */
.lot-overview-card {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.lot-overview-body {
  display: flex;
  align-items: center;
  gap: 20px;
  flex: 1;
}

.lot-donut-wrap {
  flex-shrink: 0;
}

.lot-donut {
  width: 80px;
  height: 80px;
  position: relative;
}

.lot-donut svg {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.donut-text {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.donut-num {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.lot-overview-nums {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.lot-stat {
  font-size: 13px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 6px;
}

.lot-stat b {
  color: #303133;
}

.lot-stat-dot {
  width: 8px;
  height: 8px;
  border-radius: 2px;
  display: inline-block;
}

/* 右侧停车场列表 */
.lot-detail-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.lot-row-main {
  display: flex;
  gap: 10px;
  align-items: center;
}

.lot-row-img {
  width: 64px;
  height: 48px;
  border-radius: 4px;
  flex-shrink: 0;
  background: #f2f3f5;
  overflow: hidden;
}

.lot-row-img-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 20px;
}

.lot-row-info {
  flex: 1;
  min-width: 0;
}

.lot-row-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.lot-row-name {
  font-size: 13px;
  color: #303133;
}

.lot-row-free {
  font-size: 12px;
  color: #2c7be5;
  font-weight: 500;
}

/* 公告 */
.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px solid #f2f3f5;
  cursor: pointer;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-item:hover .notice-title {
  color: #2c7be5;
}

.notice-tag {
  font-size: 11px;
  background: #ecf5ff;
  color: #2c7be5;
  padding: 1px 6px;
  border-radius: 3px;
  flex-shrink: 0;
  margin-top: 1px;
}

.notice-body {
  flex: 1;
  min-width: 0;
}

.notice-title {
  font-size: 13px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color .15s;
}

.notice-time {
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 2px;
}

/* 违规 */
.violation-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 7px 0;
  border-bottom: 1px solid #f2f3f5;
}

.violation-item:last-child {
  border-bottom: none;
}

.violation-label {
  font-size: 13px;
  color: #303133;
  margin-right: 8px;
}

.violation-plate {
  font-size: 12px;
  color: #909399;
}

/* 工具类 */
.text-red { color: #e74c3c !important; }
.text-orange { color: #e67e22; font-weight: 600; }

.empty-tip {
  text-align: center;
  color: #c0c4cc;
  font-size: 13px;
  padding: 16px 0;
}

.dialog-time {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
}

.dialog-body {
  font-size: 14px;
  line-height: 1.8;
  color: #303133;
}

:deep(.el-progress__outer) {
  border-radius: 3px;
}

:deep(.el-progress__inner) {
  border-radius: 3px;
}

:deep(.el-table) {
  --el-table-border-color: #f2f3f5;
}
</style>
