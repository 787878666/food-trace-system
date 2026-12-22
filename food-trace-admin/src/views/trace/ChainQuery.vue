<template>
  <el-card shadow="never">
    <template #header>
      <span style="font-weight:600">溯源查询</span>
    </template>

    <div style="margin-bottom:20px;display:flex;gap:12px">
      <el-input
        v-model="code"
        placeholder="输入溯源码进行查询"
        clearable
        style="width:350px"
        @keyup.enter="handleQuery"
      />
      <el-button type="primary" :loading="loading" @click="handleQuery">
        <el-icon><Search /></el-icon> 查询溯源
      </el-button>
    </div>

    <el-alert
      v-if="errorMsg"
      :title="errorMsg"
      type="error"
      show-icon
      closable
      style="margin-bottom:16px"
      @close="errorMsg=''"
    />

    <template v-if="traceInfo">
      <el-card shadow="hover" style="margin-bottom:20px">
        <template #header>
          <span style="font-weight:600">溯源标识</span>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="溯源码">
            <el-tag type="success" style="font-size:16px">{{ traceInfo.code }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="产品名称">{{ traceInfo.productName }}</el-descriptions-item>
          <el-descriptions-item label="产地">{{ traceInfo.origin || '-' }}</el-descriptions-item>
          <el-descriptions-item label="生成时间">{{ traceInfo.createTime }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-timeline style="padding:20px">
        <el-timeline-item
          v-for="(item, idx) in chain"
          :key="idx"
          :type="timelineType(item.enterpriseType)"
          :timestamp="item.createTime"
          placement="top"
        >
          <el-card shadow="hover">
            <div style="margin-bottom:12px">
              <el-tag :type="typeTag(item.enterpriseType)" size="small" style="margin-right:8px">
                {{ typeLabel(item.enterpriseType) }}
              </el-tag>
              <strong style="font-size:15px">{{ item.enterpriseName }}</strong>
            </div>

            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="产品名称">{{ item.productName }}</el-descriptions-item>
              <el-descriptions-item label="产品品类">{{ item.productType || '-' }}</el-descriptions-item>
              <el-descriptions-item label="数量">{{ item.quantity }}</el-descriptions-item>
              <el-descriptions-item label="来源">{{ item.source || '-' }}</el-descriptions-item>
              <el-descriptions-item label="批次号">{{ item.batchNo || '-' }}</el-descriptions-item>
              <el-descriptions-item label="生产日期">{{ item.productionDate || '-' }}</el-descriptions-item>
              <el-descriptions-item label="保质期">{{ item.expiryDate || '-' }}</el-descriptions-item>
              <el-descriptions-item label="质检报告">
                <el-tag v-if="item.qualityReport" type="success" size="small">{{ item.qualityReport }}</el-tag>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="操作人">{{ item.operator || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ item.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="法人代表">{{ item.legalPerson || '-' }}</el-descriptions-item>
              <el-descriptions-item label="企业地址" :span="2">{{ item.address || '-' }}</el-descriptions-item>
            </el-descriptions>

            <div v-if="item.remark" style="margin-top:8px;color:#909399;font-size:13px">
              备注：{{ item.remark }}
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </template>

    <el-empty v-else-if="queried && !traceInfo" description="请输入溯源码查询" />
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { queryByTraceCode } from '@/api/trace'

const code = ref('')
const loading = ref(false)
const errorMsg = ref('')
const traceInfo = ref(null)
const chain = ref([])
const queried = ref(false)

const typeMap = { breeding: { label:'养殖', tag:'success' }, slaughter: { label:'屠宰', tag:'warning' }, wholesale: { label:'批发', tag:'primary' }, retail: { label:'零售', tag:'info' } }
function typeLabel(t) { return typeMap[t]?.label || t }
function typeTag(t) { return typeMap[t]?.tag || '' }

function timelineType(t) {
  const map = { breeding:'success', slaughter:'warning', wholesale:'primary', retail:'info' }
  return map[t] || 'primary'
}

async function handleQuery() {
  if (!code.value) {
    ElMessage.warning('请输入溯源码')
    return
  }
  loading.value = true
  errorMsg.value = ''
  traceInfo.value = null
  chain.value = []
  queried.value = true
  try {
    const res = await queryByTraceCode(code.value)
    if (res.code === 200) {
      traceInfo.value = res.traceCode
      chain.value = res.chain || []
      if (chain.value.length === 0) {
        errorMsg.value = '该溯源码暂无流通记录'
      }
    } else {
      errorMsg.value = res.msg || '查询失败'
    }
  } catch (e) {
    errorMsg.value = '查询失败: ' + e.message
  } finally {
    loading.value = false
  }
}
</script>