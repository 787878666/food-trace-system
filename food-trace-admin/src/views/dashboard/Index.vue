<template>
  <div class="dashboard">
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span style="font-weight: 600">企业类型分布</span>
          </template>
          <div ref="typeChartRef" style="height: 360px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span style="font-weight: 600">溯源记录趋势</span>
          </template>
          <div ref="trendChartRef" style="height: 360px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getStats, getEnterpriseTypeChart, getTraceTrend } from '@/api/dashboard'

const statCards = ref([
  { label: '节点企业', value: 0 },
  { label: '溯源码数', value: 0 },
  { label: '流通记录', value: 0 },
  { label: '溯源链路', value: 0 }
])

const typeChartRef = ref(null)
const trendChartRef = ref(null)
let typeChart = null
let trendChart = null

onMounted(async () => {
  await fetchStats()
  nextTick(() => {
    initCharts()
  })
})

onUnmounted(() => {
  typeChart?.dispose()
  trendChart?.dispose()
})

async function fetchStats() {
  try {
    const res = await getStats()
    if (res.code === 200) {
      const d = res.data
      statCards.value[0].value = d.enterpriseCount || 0
      statCards.value[1].value = d.traceCodeCount || 0
      statCards.value[2].value = d.totalRecords || 0
      statCards.value[3].value = '-'
    }
  } catch (e) {
    console.error('获取统计失败', e)
  }
}

async function initCharts() {
  // 企业类型分布（饼图）
  try {
    const typeRes = await getEnterpriseTypeChart()
    if (typeRes.code === 200) {
      const names = typeRes.names || []
      const counts = typeRes.counts || []
      const pieData = names.map((n, i) => ({ name: n, value: counts[i] || 0 }))
      typeChart = echarts.init(typeChartRef.value)
      typeChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: 0 },
        series: [{
          type: 'pie',
          radius: ['40%', '65%'],
          avoidLabelOverlap: true,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: false },
          emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
          data: pieData
        }]
      })
    }
  } catch (e) { console.error('企业类型图表加载失败', e) }

  // 溯源趋势（折线图）
  try {
    const trendRes = await getTraceTrend()
    if (trendRes.code === 200) {
      const dates = trendRes.dates || []
      const counts = trendRes.counts || []
      trendChart = echarts.init(trendChartRef.value)
      trendChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: dates, axisLabel: { rotate: 30 } },
        yAxis: { type: 'value' },
        grid: { left: 50, right: 20, bottom: 50 },
        series: [{
          type: 'line',
          smooth: true,
          data: counts,
          areaStyle: { color: 'rgba(64,158,255,0.15)' },
          lineStyle: { color: '#409EFF', width: 3 },
          itemStyle: { color: '#409EFF' }
        }]
      })
    }
  } catch (e) { console.error('趋势图表加载失败', e) }
}
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
}
.stat-card {
  text-align: center;
  cursor: default;
}
.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #409EFF;
}
.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 8px;
}
</style>
