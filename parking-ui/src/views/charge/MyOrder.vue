<template>
  <div class="page-container">
    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="orderCode" label="订单编号" show-overflow-tooltip />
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
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'warning' : 'success'">
            {{ row.status === 0 ? '待支付' : '已支付' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="primary" link @click="handlePay(row)">支付</el-button>
          <span v-else class="paid-text">{{ payMethodMap[row.payMethod] || '-' }}</span>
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

    <!-- ========== 支付弹窗 ========== -->
    <el-dialog
      v-model="payDialogVisible"
      :show-close="payStep !== 'scanning'"
      :close-on-click-modal="payStep !== 'scanning'"
      :close-on-press-escape="payStep !== 'scanning'"
      width="520px"
      class="pay-dialog"
      destroy-on-close
      @closed="onDialogClosed"
    >
      <template #header>
        <div class="pay-dialog-header">
          <span class="pay-dialog-title">{{ stepTitle }}</span>
          <div class="pay-steps" v-if="payStep !== 'success'">
            <span class="step-dot" :class="{ active: payStep === 'detail' }">1</span>
            <span class="step-line" :class="{ done: payStep !== 'detail' }"></span>
            <span class="step-dot" :class="{ active: payStep === 'method' }">2</span>
            <span class="step-line" :class="{ done: payStep === 'scanning' }"></span>
            <span class="step-dot" :class="{ active: payStep === 'scanning' }">3</span>
          </div>
        </div>
      </template>

      <!-- 第一步：订单详情确认 -->
      <div v-if="payStep === 'detail'" class="pay-step-content">
        <div class="order-card">
          <div class="order-card-header">
            <span class="order-code">{{ currentOrder.orderCode }}</span>
            <el-tag type="warning" size="small" effect="plain">待支付</el-tag>
          </div>
          <div class="order-detail-grid">
            <div class="detail-item">
              <span class="detail-icon">&#128205;</span>
              <div>
                <div class="detail-label">停车场</div>
                <div class="detail-value">{{ currentOrder.lotName }}</div>
              </div>
            </div>
            <div class="detail-item">
              <span class="detail-icon">&#127359;</span>
              <div>
                <div class="detail-label">车位编号</div>
                <div class="detail-value">{{ currentOrder.spaceCode }}</div>
              </div>
            </div>
            <div class="detail-item">
              <span class="detail-icon">&#128663;</span>
              <div>
                <div class="detail-label">车牌号</div>
                <div class="detail-value">{{ currentOrder.plateNumber }}</div>
              </div>
            </div>
            <div class="detail-item">
              <span class="detail-icon">&#9201;</span>
              <div>
                <div class="detail-label">停车时长</div>
                <div class="detail-value">{{ formatDuration(currentOrder.duration) }}</div>
              </div>
            </div>
          </div>
          <div class="order-time-row">
            <span>{{ proxy.$formatDate(currentOrder.checkInTime) }}</span>
            <span class="time-arrow">&#10132;</span>
            <span>{{ currentOrder.checkOutTime ? proxy.$formatDate(currentOrder.checkOutTime) : '-' }}</span>
          </div>
          <div class="order-amount-bar">
            <span>应付金额</span>
            <span class="amount-big">¥{{ Number(currentOrder.amount || 0).toFixed(2) }}</span>
          </div>
        </div>
        <div class="step-footer">
          <el-button @click="payDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="payStep = 'method'">去支付</el-button>
        </div>
      </div>

      <!-- 第二步：选择支付方式 -->
      <div v-else-if="payStep === 'method'" class="pay-step-content">
        <div class="amount-display">
          <div class="amount-label">支付金额</div>
          <div class="amount-number">¥{{ Number(currentOrder.amount || 0).toFixed(2) }}</div>
        </div>
        <div class="method-list">
          <div
            v-for="m in methodOptions"
            :key="m.value"
            class="method-card"
            :class="{ selected: payMethod === m.value }"
            @click="payMethod = m.value"
          >
            <div class="method-icon-wrap" :style="{ background: m.bg }">
              <span class="method-icon" v-html="m.icon"></span>
            </div>
            <div class="method-info">
              <div class="method-name">{{ m.label }}</div>
              <div class="method-desc">{{ m.desc }}</div>
            </div>
            <div class="method-check" v-if="payMethod === m.value">
              <svg viewBox="0 0 24 24" width="20" height="20"><circle cx="12" cy="12" r="11" fill="#2c7be5"/><path d="M7 12.5l3 3 7-7" stroke="#fff" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </div>
            <div class="method-check" v-else>
              <svg viewBox="0 0 24 24" width="20" height="20"><circle cx="12" cy="12" r="11" fill="none" stroke="#dcdfe6" stroke-width="1.5"/></svg>
            </div>
          </div>
        </div>
        <div class="step-footer">
          <el-button @click="payStep = 'detail'">上一步</el-button>
          <el-button type="primary" @click="startScanning">确认支付</el-button>
        </div>
      </div>

      <!-- 第三步：扫码/支付中 -->
      <div v-else-if="payStep === 'scanning'" class="pay-step-content scanning-content">
        <div class="scanning-header">
          <div class="method-icon-wrap method-icon-lg" :style="{ background: activeMethod.bg }">
            <span class="method-icon" v-html="activeMethod.icon"></span>
          </div>
          <div class="scanning-label">{{ activeMethod.label }}支付</div>
        </div>
        <div class="qr-area">
          <div class="qr-box">
            <!-- 用 SVG 动态生成一个伪二维码图案 -->
            <svg :viewBox="`0 0 ${qrSize} ${qrSize}`" class="qr-svg">
              <rect x="0" y="0" :width="qrSize" :height="qrSize" fill="#fff"/>
              <rect v-for="(cell, i) in qrCells" :key="i"
                :x="cell.x" :y="cell.y" width="1" height="1"
                fill="#303133"
              />
              <!-- 三个定位角 -->
              <g v-for="pos in qrCorners" :key="pos.join(',')">
                <rect :x="pos[0]" :y="pos[1]" width="7" height="7" fill="#303133"/>
                <rect :x="pos[0]+1" :y="pos[1]+1" width="5" height="5" fill="#fff"/>
                <rect :x="pos[0]+2" :y="pos[1]+2" width="3" height="3" fill="#303133"/>
              </g>
            </svg>
            <div class="qr-scan-line" :class="{ animating: scanAnimating }"></div>
          </div>
          <div class="qr-tip">
            {{ payMethod === 'cash' ? '请将现金交给管理人员' : `请使用${activeMethod.label}扫描二维码完成支付` }}
          </div>
          <div class="qr-amount">¥{{ Number(currentOrder.amount || 0).toFixed(2) }}</div>
          <div class="qr-countdown">
            <span class="countdown-icon">&#9203;</span>
            支付剩余时间 <b>{{ countdownText }}</b>
          </div>
        </div>
        <div class="step-footer">
          <el-button @click="cancelScanning">取消支付</el-button>
          <el-button type="success" :loading="payLoading" @click="simulatePayDone">我已完成支付</el-button>
        </div>
      </div>

      <!-- 第四步：支付成功 -->
      <div v-else-if="payStep === 'success'" class="pay-step-content success-content">
        <div class="success-anim">
          <svg viewBox="0 0 80 80" class="success-svg">
            <circle cx="40" cy="40" r="36" fill="none" stroke="#52c41a" stroke-width="3" class="success-circle"/>
            <path d="M24 42 l10 10 l22 -22" fill="none" stroke="#52c41a" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" class="success-check"/>
          </svg>
        </div>
        <div class="success-title">支付成功</div>
        <div class="success-amount">¥{{ Number(currentOrder.amount || 0).toFixed(2) }}</div>
        <div class="success-detail-list">
          <div class="success-detail-row">
            <span>订单编号</span><span>{{ currentOrder.orderCode }}</span>
          </div>
          <div class="success-detail-row">
            <span>支付方式</span><span>{{ activeMethod.label }}</span>
          </div>
          <div class="success-detail-row">
            <span>支付时间</span><span>{{ paySuccessTime }}</span>
          </div>
        </div>
        <div class="step-footer" style="justify-content: center;">
          <el-button type="primary" @click="payDialogVisible = false">完 成</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, getCurrentInstance, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrderList, payOrder } from '@/api/order'

const { proxy } = getCurrentInstance()

const payMethodMap = { cash: '现金', wechat: '微信', alipay: '支付宝' }

const methodOptions = [
  {
    value: 'wechat',
    label: '微信支付',
    desc: '推荐使用微信扫码支付',
    icon: '<svg viewBox="0 0 24 24" width="22" height="22"><path fill="#fff" d="M8.7 13.6c-.3.2-.7.1-.8-.2l-.1-.2-1.1-2.5c-.1-.2 0-.3.1-.3h.2l1.3.7c.2.1.4.1.5 0l5.6-2.6c.2-.1.3 0 .3.1-1.2 2.7-3.5 4.5-6 5zm11.3-1.1c0-3.5-3.4-6.3-7.5-6.3S5 9 5 12.5c0 2 1.2 3.8 3 5l-.5 1.8c0 .1 0 .2.1.2h.2l2.1-1.1c.7.2 1.4.3 2.1.3 4.1 0 7.5-2.8 7.5-6.3h.5z"/></svg>',
    bg: '#07c160'
  },
  {
    value: 'alipay',
    label: '支付宝支付',
    desc: '使用支付宝扫码支付',
    icon: '<svg viewBox="0 0 24 24" width="22" height="22"><path fill="#fff" d="M19.5 14.2c-1-.4-2.3-.8-3.7-1.2.5-1.1.9-2.3 1-3.5h-3.3V8.3h4V7.1h-4V4.5h-1.9c-.2 0-.3.1-.3.3v2.3h-3.7v1.2h3.7v1.2H8v1.2h5.9c-.1.8-.4 1.7-.8 2.5-2-.5-4-1-4.8-.3-1.1.8-1.5 2.5-.3 3.6s3.2.9 4.6-.4c.4-.4.8-.9 1.1-1.6 1.6.6 3 1.1 4 1.6.1 0 .2 0 .2-.1l1.8-1.1c.1-.1.1-.2 0-.3-.1-.1-.1-.2-.2-.3zm-9 2.3c-.8.4-1.9.3-2.4-.3s-.3-1.4.4-1.8c.4-.2 1-.2 1.9.1-.3.8-.6 1.5-1 2h.1z"/></svg>',
    bg: '#1677ff'
  },
  {
    value: 'cash',
    label: '现金支付',
    desc: '到管理处现金缴费',
    icon: '<svg viewBox="0 0 24 24" width="22" height="22"><path fill="#fff" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z"/><text x="8.5" y="16" font-size="11" font-weight="bold" fill="#fff">¥</text></svg>',
    bg: '#faad14'
  }
]

const queryParams = reactive({ pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const payDialogVisible = ref(false)
const payLoading = ref(false)
const payMethod = ref('wechat')
const payStep = ref('detail')
const paySuccessTime = ref('')

const currentOrder = reactive({
  id: null, orderCode: '', lotName: '', spaceCode: '',
  plateNumber: '', duration: 0, amount: 0,
  checkInTime: '', checkOutTime: ''
})

const activeMethod = computed(() => methodOptions.find(m => m.value === payMethod.value) || methodOptions[0])

const stepTitle = computed(() => {
  const map = { detail: '订单确认', method: '选择支付方式', scanning: '正在支付', success: '支付成功' }
  return map[payStep.value] || ''
})

// ===== 伪二维码生成 =====
const qrSize = 25
const qrCorners = [[0, 0], [qrSize - 7, 0], [0, qrSize - 7]]
const qrCells = ref([])

function generateQr() {
  const cells = []
  const corners = new Set()
  for (const [cx, cy] of qrCorners) {
    for (let dx = 0; dx < 7; dx++) {
      for (let dy = 0; dy < 7; dy++) {
        corners.add(`${cx + dx},${cy + dy}`)
      }
    }
  }
  for (let x = 0; x < qrSize; x++) {
    for (let y = 0; y < qrSize; y++) {
      if (corners.has(`${x},${y}`)) continue
      if (Math.random() > 0.55) {
        cells.push({ x, y })
      }
    }
  }
  qrCells.value = cells
}

// ===== 倒计时 =====
const countdown = ref(300)
let countdownTimer = null
const countdownText = computed(() => {
  const m = Math.floor(countdown.value / 60)
  const s = countdown.value % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
})
const scanAnimating = ref(false)

function startCountdown() {
  clearInterval(countdownTimer)
  countdown.value = 300
  countdownTimer = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    } else {
      clearInterval(countdownTimer)
      ElMessage.warning('支付超时，请重新发起支付')
      payStep.value = 'method'
      scanAnimating.value = false
    }
  }, 1000)
}

function stopCountdown() {
  clearInterval(countdownTimer)
  countdownTimer = null
}

// ===== 流程控制 =====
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

const handlePay = (row) => {
  Object.assign(currentOrder, {
    id: row.id,
    orderCode: row.orderCode,
    lotName: row.lotName,
    spaceCode: row.spaceCode,
    plateNumber: row.plateNumber,
    duration: row.duration,
    amount: row.amount,
    checkInTime: row.checkInTime,
    checkOutTime: row.checkOutTime
  })
  payMethod.value = 'wechat'
  payStep.value = 'detail'
  payDialogVisible.value = true
}

function startScanning() {
  generateQr()
  payStep.value = 'scanning'
  scanAnimating.value = true
  startCountdown()
}

function cancelScanning() {
  stopCountdown()
  scanAnimating.value = false
  payStep.value = 'method'
}

async function simulatePayDone() {
  payLoading.value = true
  try {
    const res = await payOrder(currentOrder.id, payMethod.value)
    if (res.data.code === 200) {
      stopCountdown()
      scanAnimating.value = false
      const now = new Date()
      paySuccessTime.value = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
      payStep.value = 'success'
      fetchList()
    } else {
      ElMessage.error(res.data.message || '支付失败')
    }
  } finally {
    payLoading.value = false
  }
}

function onDialogClosed() {
  stopCountdown()
  scanAnimating.value = false
  payStep.value = 'detail'
}

onMounted(() => { fetchList() })
onUnmounted(() => { stopCountdown() })
</script>

<style scoped>
.paid-text { color: #909399; font-size: 13px; }

/* ========== 弹窗头部步骤条 ========== */
.pay-dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.pay-dialog-title { font-size: 16px; font-weight: 600; color: #303133; }
.pay-steps { display: flex; align-items: center; gap: 0; }
.step-dot {
  width: 22px; height: 22px; border-radius: 50%;
  background: #e4e7ed; color: #909399;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 600;
  transition: all .25s;
}
.step-dot.active { background: #2c7be5; color: #fff; }
.step-line { width: 32px; height: 2px; background: #e4e7ed; transition: background .25s; }
.step-line.done { background: #2c7be5; }

/* ========== 步骤内容通用 ========== */
.pay-step-content { min-height: 260px; display: flex; flex-direction: column; }
.step-footer {
  display: flex; justify-content: flex-end; gap: 10px;
  padding-top: 16px; margin-top: auto;
  border-top: 1px solid #f2f3f5;
}

/* ========== 第一步：订单卡片 ========== */
.order-card {
  background: #f8f9fb; border-radius: 10px;
  padding: 18px 20px; border: 1px solid #ebeef5;
}
.order-card-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px;
}
.order-code { font-size: 15px; font-weight: 600; color: #303133; letter-spacing: 0.5px; }
.order-detail-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 14px 20px;
  margin-bottom: 14px;
}
.detail-item {
  display: flex; align-items: flex-start; gap: 8px;
}
.detail-icon { font-size: 18px; flex-shrink: 0; line-height: 1.3; }
.detail-label { font-size: 12px; color: #909399; margin-bottom: 2px; }
.detail-value { font-size: 14px; color: #303133; font-weight: 500; }
.order-time-row {
  display: flex; align-items: center; gap: 10px;
  font-size: 13px; color: #606266;
  padding: 10px 0; border-top: 1px dashed #e4e7ed;
}
.time-arrow { color: #c0c4cc; font-size: 16px; }
.order-amount-bar {
  display: flex; justify-content: space-between; align-items: center;
  margin-top: 12px; padding: 12px 14px;
  background: #fff; border-radius: 8px;
  border: 1px solid #ebeef5;
}
.order-amount-bar > span:first-child { font-size: 14px; color: #606266; }
.amount-big { font-size: 24px; font-weight: 700; color: #e74c3c; }

/* ========== 第二步：支付方式 ========== */
.amount-display {
  text-align: center; padding: 10px 0 18px;
}
.amount-label { font-size: 13px; color: #909399; margin-bottom: 4px; }
.amount-number { font-size: 32px; font-weight: 700; color: #303133; }
.method-list { display: flex; flex-direction: column; gap: 10px; }
.method-card {
  display: flex; align-items: center; gap: 14px;
  padding: 14px 16px; border-radius: 10px;
  border: 2px solid #ebeef5; cursor: pointer;
  transition: all .2s;
}
.method-card:hover { border-color: #c6d8f0; background: #f5f8ff; }
.method-card.selected { border-color: #2c7be5; background: #f0f6ff; }
.method-icon-wrap {
  width: 40px; height: 40px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.method-icon-lg { width: 50px; height: 50px; border-radius: 12px; }
.method-icon { display: flex; align-items: center; justify-content: center; }
.method-info { flex: 1; min-width: 0; }
.method-name { font-size: 14px; font-weight: 600; color: #303133; }
.method-desc { font-size: 12px; color: #909399; margin-top: 2px; }
.method-check { flex-shrink: 0; display: flex; align-items: center; }

/* ========== 第三步：扫码支付 ========== */
.scanning-content { align-items: center; }
.scanning-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.scanning-label { font-size: 16px; font-weight: 600; color: #303133; }
.qr-area { display: flex; flex-direction: column; align-items: center; }
.qr-box {
  width: 180px; height: 180px; padding: 10px;
  border: 1px solid #e4e7ed; border-radius: 8px;
  background: #fff; position: relative; overflow: hidden;
}
.qr-svg { width: 100%; height: 100%; }
.qr-scan-line {
  position: absolute; left: 10px; right: 10px; height: 2px;
  background: linear-gradient(90deg, transparent, #2c7be5, transparent);
  top: 10px; opacity: 0;
}
.qr-scan-line.animating {
  opacity: 1;
  animation: scanMove 2s ease-in-out infinite;
}
@keyframes scanMove {
  0% { top: 10px; }
  50% { top: calc(100% - 12px); }
  100% { top: 10px; }
}
.qr-tip { font-size: 13px; color: #606266; margin-top: 14px; }
.qr-amount { font-size: 22px; font-weight: 700; color: #e74c3c; margin-top: 6px; }
.qr-countdown {
  display: flex; align-items: center; gap: 4px;
  font-size: 13px; color: #909399; margin-top: 10px;
}
.qr-countdown b { color: #e74c3c; }
.countdown-icon { font-size: 15px; }

/* ========== 第四步：支付成功 ========== */
.success-content { align-items: center; padding-top: 10px; }
.success-anim { margin-bottom: 10px; }
.success-svg { width: 72px; height: 72px; }
.success-circle {
  stroke-dasharray: 226;
  stroke-dashoffset: 226;
  animation: circleIn .5s ease forwards;
}
@keyframes circleIn {
  to { stroke-dashoffset: 0; }
}
.success-check {
  stroke-dasharray: 60;
  stroke-dashoffset: 60;
  animation: checkIn .35s .45s ease forwards;
}
@keyframes checkIn {
  to { stroke-dashoffset: 0; }
}
.success-title { font-size: 20px; font-weight: 700; color: #52c41a; margin-bottom: 4px; }
.success-amount { font-size: 28px; font-weight: 700; color: #303133; margin-bottom: 18px; }
.success-detail-list {
  width: 100%; max-width: 320px;
  background: #f8f9fb; border-radius: 8px;
  padding: 14px 18px;
}
.success-detail-row {
  display: flex; justify-content: space-between;
  font-size: 13px; color: #606266;
  padding: 5px 0;
}
.success-detail-row span:last-child { color: #303133; font-weight: 500; }

/* ========== 弹窗全局调整 ========== */
:deep(.pay-dialog .el-dialog__header) { padding-bottom: 12px; border-bottom: 1px solid #f2f3f5; }
:deep(.pay-dialog .el-dialog__body) { padding: 18px 24px 14px; }
</style>
