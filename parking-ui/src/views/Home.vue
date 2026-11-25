<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stat-row">
      <div class="stat-card" v-for="item in statCards" :key="item.title" :style="{ borderLeft: `4px solid ${item.color}` }">
        <div class="stat-body">
          <div>
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-title">{{ item.title }}</div>
          </div>
          <div class="stat-icon" :style="{ background: item.color + '15', color: item.color }">
            <el-icon :size="24"><component :is="item.icon" /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表第一行 -->
    <div class="chart-row">
      <div class="chart-card flex-2">
        <div class="chart-title">各停车场使用率</div>
        <div ref="lotUsageChartRef" class="chart-box"></div>
      </div>
      <div class="chart-card flex-1">
        <div class="chart-title">本周预约趋势</div>
        <div ref="weeklyTrendChartRef" class="chart-box"></div>
      </div>
    </div>

    <!-- 图表第二行 -->
    <div class="chart-row">
      <div class="chart-card flex-1">
        <div class="chart-title">收入统计</div>
        <div ref="incomeChartRef" class="chart-box"></div>
      </div>
      <div class="chart-card flex-1">
        <div class="chart-title">车位类型分布</div>
        <div ref="spaceTypeChartRef" class="chart-box"></div>
      </div>
      <div class="chart-card flex-1">
        <div class="chart-title">预约状态分布</div>
        <div ref="statusChartRef" class="chart-box"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getStatistics } from '@/api/dashboard'

const statCards = ref([
  { title: '今日预约数', value: 0, icon: 'Tickets', color: '#2c7be5' },
  { title: '今日收入', value: '¥0', icon: 'Money', color: '#00b894' },
  { title: '用户总数', value: 0, icon: 'User', color: '#2ecc71' },
  { title: '车位总数', value: 0, icon: 'MapLocation', color: '#3498db' }
])

const lotUsageChartRef = ref(null)
const weeklyTrendChartRef = ref(null)
const incomeChartRef = ref(null)
const spaceTypeChartRef = ref(null)
const statusChartRef = ref(null)

let charts = []

const spaceTypeMap = { normal: '普通车位', charging: '充电车位', disabled: '无障碍车位' }
const statusMap = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已取消', 4: '已入场', 5: '已完成' }
const statusColorMap = { 0: '#3498db', 1: '#2c7be5', 2: '#00b894', 3: '#2ecc71', 4: '#e74c3c', 5: '#1abc9c' }

function initLotUsageChart(data) {
  const chart = echarts.init(lotUsageChartRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['已使用', '总车位'], top: 0, right: 0, textStyle: { fontSize: 11 } },
    grid: { left: '3%', right: '4%', bottom: 4, top: 28, containLabel: true },
    xAxis: { type: 'category', data: data.map(i => i.lotName), axisLabel: { fontSize: 10, interval: 0, rotate: data.length > 6 ? 20 : 0 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
    series: [
      { name: '已使用', type: 'bar', data: data.map(i => i.usedSpaces), itemStyle: { color: '#2c7be5' }, barMaxWidth: 22 },
      { name: '总车位', type: 'bar', data: data.map(i => i.totalSpaces), itemStyle: { color: '#00b894' }, barMaxWidth: 22 }
    ]
  })
}

function initWeeklyTrendChart(data) {
  const chart = echarts.init(weeklyTrendChartRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: 4, top: 16, containLabel: true },
    xAxis: { type: 'category', data: data.map(i => i.date), axisLabel: { fontSize: 10 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
    series: [{
      name: '预约数', type: 'line', data: data.map(i => i.count), smooth: true,
      itemStyle: { color: '#2c7be5' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(44,123,229,0.25)' }, { offset: 1, color: 'rgba(44,123,229,0.03)' }]) }
    }]
  })
}

function initIncomeChart(data) {
  const chart = echarts.init(incomeChartRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: 4, top: 16, containLabel: true },
    xAxis: { type: 'category', data: data.map(i => i.date), axisLabel: { fontSize: 9, rotate: 25 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
    series: [{
      name: '收入(元)', type: 'line', data: data.map(i => i.amount), smooth: true,
      itemStyle: { color: '#00b894' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(0,184,148,0.25)' }, { offset: 1, color: 'rgba(0,184,148,0.03)' }]) }
    }]
  })
}

function initSpaceTypeChart(data) {
  const chart = echarts.init(spaceTypeChartRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { fontSize: 10 }, itemWidth: 10, itemHeight: 10 },
    series: [{
      type: 'pie', radius: ['0%', '58%'], center: ['50%', '42%'],
      data: data.map(i => ({ name: spaceTypeMap[i.type] || i.type, value: i.count })),
      itemStyle: { color: p => ['#2c7be5', '#00b894', '#1abc9c'][p.dataIndex % 3] },
      label: { fontSize: 10 }
    }]
  })
}

function initStatusChart(data) {
  const chart = echarts.init(statusChartRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { fontSize: 10 }, itemWidth: 10, itemHeight: 10 },
    series: [{
      type: 'pie', radius: ['30%', '58%'], center: ['50%', '42%'],
      data: data.map(i => ({ name: statusMap[i.status] || `状态${i.status}`, value: i.count })),
      itemStyle: { color: p => statusColorMap[data[p.dataIndex].status] || '#3498db' },
      label: { fontSize: 10 }
    }]
  })
}

async function loadStatistics() {
  try {
    const res = await getStatistics()
    if (res.data.code === 200) {
      const d = res.data.data
      statCards.value[0].value = d.todayReservations || 0
      statCards.value[1].value = `¥${d.todayIncome || 0}`
      statCards.value[2].value = d.totalUsers || 0
      statCards.value[3].value = d.totalSpaces || 0
      await nextTick()
      initLotUsageChart(d.lotUsageRates || [])
      initWeeklyTrendChart(d.weeklyReservationTrend || [])
      initIncomeChart(d.incomeStats || [])
      initSpaceTypeChart(d.spaceTypeDistribution || [])
      initStatusChart(d.reservationStatusDistribution || [])
    }
  } catch (e) {
    console.error('获取统计数据失败:', e)
  }
}

function handleResize() { charts.forEach(c => c.resize()) }

onMounted(() => {
  loadStatistics()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
  charts = []
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 100px);
  gap: 12px;
}

/* ===== 统计卡片行 ===== */
.stat-row {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

.stat-card {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 12px 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.stat-body {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #2c3e50;
  line-height: 1.2;
}

.stat-title {
  font-size: 12px;
  color: #8c8c8c;
  margin-top: 2px;
}

.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

/* ===== 图表行 ===== */
.chart-row {
  display: flex;
  gap: 12px;
  flex: 1;
  min-height: 0;
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 10px 12px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.chart-card.flex-1 { flex: 1; }
.chart-card.flex-2 { flex: 2; }

.chart-title {
  font-size: 13px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 4px;
  flex-shrink: 0;
}

.chart-box {
  flex: 1;
  min-height: 0;
}
</style>
