<template>
  <div class="statistics-view">
    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-title">用户总数</div>
          <div class="stat-value">{{ dashboardData.userCount || 0 }}</div>
        </div>
        <el-icon class="stat-icon"><User /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-title">报修总数</div>
          <div class="stat-value">{{ dashboardData.repairTotal || 0 }}</div>
        </div>
        <el-icon class="stat-icon"><Tools /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-title">资产总数</div>
          <div class="stat-value">{{ dashboardData.assetTotal || 0 }}</div>
        </div>
        <el-icon class="stat-icon"><Box /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-title">平均满意度</div>
          <div class="stat-value">{{ (dashboardData.avgRating || 0).toFixed(1) }}</div>
        </div>
        <el-icon class="stat-icon"><Star /></el-icon>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <div class="chart-card">
        <h3>报修趋势</h3>
        <div ref="trendChartRef" class="chart"></div>
      </div>
      <div class="chart-card">
        <h3>报修类型分布</h3>
        <div ref="typeChartRef" class="chart"></div>
      </div>
    </div>

    <div class="charts-row">
      <div class="chart-card">
        <h3>满意度分布</h3>
        <div ref="ratingChartRef" class="chart"></div>
      </div>
      <div class="chart-card">
        <h3>资产状态分布</h3>
        <div ref="assetChartRef" class="chart"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getDashboardData, getRepairTrend, getSatisfactionStats, getAssetUsageStats } from '@/api/statistics'

const dashboardData = ref({})
const trendChartRef = ref()
const typeChartRef = ref()
const ratingChartRef = ref()
const assetChartRef = ref()

let trendChart = null
let typeChart = null
let ratingChart = null
let assetChart = null

const chartTheme = {
  color: ['#7FB8B0', '#A1C4A3', '#D47C79', '#E6A23C', '#909399', '#67C23A']
}

async function loadDashboardData() {
  const res = await getDashboardData()
  dashboardData.value = res.data
}

async function loadTrendChart() {
  const res = await getRepairTrend()
  const data = res.data || []
  
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    ...chartTheme,
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: data.map(item => item.month),
      axisLine: { lineStyle: { color: '#DCE4E2' } },
      axisLabel: { color: '#757E7B' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#DCE4E2' } },
      axisLabel: { color: '#757E7B' }
    },
    series: [{
      type: 'line',
      data: data.map(item => item.count),
      smooth: true,
      areaStyle: { opacity: 0.3 },
      itemStyle: { color: '#7FB8B0' }
    }],
    grid: { left: 50, right: 20, top: 20, bottom: 30 }
  })
}

async function loadTypeChart() {
  const res = await getRepairTrend()
  // 使用模拟数据展示
  const data = [
    { name: '水电维修', value: 35 },
    { name: '门窗维修', value: 20 },
    { name: '家具维修', value: 15 },
    { name: '网络故障', value: 18 },
    { name: '空调维修', value: 12 }
  ]
  
  typeChart = echarts.init(typeChartRef.value)
  typeChart.setOption({
    ...chartTheme,
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#757E7B' } },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: data,
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      }
    }]
  })
}

async function loadRatingChart() {
  const res = await getSatisfactionStats()
  const distribution = res.data?.distribution || []
  
  ratingChart = echarts.init(ratingChartRef.value)
  ratingChart.setOption({
    ...chartTheme,
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: ['1星', '2星', '3星', '4星', '5星'],
      axisLine: { lineStyle: { color: '#DCE4E2' } },
      axisLabel: { color: '#757E7B' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#DCE4E2' } },
      axisLabel: { color: '#757E7B' }
    },
    series: [{
      type: 'bar',
      data: [1, 2, 5, 15, 30],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#7FB8B0' },
          { offset: 1, color: '#A1C4A3' }
        ])
      },
      barWidth: 30
    }],
    grid: { left: 50, right: 20, top: 20, bottom: 30 }
  })
}

async function loadAssetChart() {
  const res = await getAssetUsageStats()
  const data = [
    { name: '闲置', value: 20 },
    { name: '在用', value: 35 },
    { name: '借出', value: 15 },
    { name: '维修中', value: 5 },
    { name: '报废', value: 3 }
  ]
  
  assetChart = echarts.init(assetChartRef.value)
  assetChart.setOption({
    ...chartTheme,
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#757E7B' } },
    series: [{
      type: 'pie',
      radius: '70%',
      data: data,
      label: { formatter: '{b}: {c}', color: '#757E7B' }
    }]
  })
}

function handleResize() {
  trendChart?.resize()
  typeChart?.resize()
  ratingChart?.resize()
  assetChart?.resize()
}

onMounted(async () => {
  await loadDashboardData()
  await Promise.all([
    loadTrendChart(),
    loadTypeChart(),
    loadRatingChart(),
    loadAssetChart()
  ])
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  typeChart?.dispose()
  ratingChart?.dispose()
  assetChart?.dispose()
})
</script>

<style lang="scss" scoped>
.statistics-view {
  .stat-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 24px;
  }

  .stat-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

    .stat-content {
      .stat-title {
        font-size: 14px;
        color: #757E7B;
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 28px;
        font-weight: 600;
        color: #2E3634;
      }
    }

    .stat-icon {
      font-size: 48px;
      color: #7FB8B0;
      opacity: 0.8;
    }
  }

  .charts-row {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
    margin-bottom: 24px;
  }

  .chart-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

    h3 {
      margin: 0 0 16px;
      font-size: 16px;
      color: #2E3634;
    }

    .chart {
      height: 300px;
    }
  }
}
</style>
