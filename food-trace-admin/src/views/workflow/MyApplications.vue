<template>
  <el-card shadow="never">
    <template #header><span style="font-weight:600">我的申请</span></template>
    <el-table :data="list" v-loading="loading" stripe border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="申请目标" min-width="200">
        <template #default="{ row }">{{ targetText(row) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="stateTag(row.state)" size="small">{{ stateLabel(row.state) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="业务类型" width="100">
        <template #default="{ row }">
          <el-tag :type="businessTypeTag(row.businessType)" size="small">
            {{ businessTypeLabel(row.businessType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="170" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button size="small" @click="showDetail(row)">详情</el-button>
          <el-button v-if="row.state === 1 || row.state === 2" size="small" type="danger" @click="handleCancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="detailVisible" title="申请详情" width="550px">
      <el-descriptions :column="1" border v-if="detail">
        <el-descriptions-item label="业务类型">
          <el-tag :type="businessTypeTag(detail.businessType)" size="small">
            {{ businessTypeLabel(detail.businessType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请目标">{{ targetText(detail) }}</el-descriptions-item>
        <template v-if="detail.businessType === 'supply_chain_apply'">
          <el-descriptions-item label="关联批次">{{ parsedJson?.batchId || '无' }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ parsedJson?.contactPerson || '-' }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ parsedJson?.phone || '-' }}</el-descriptions-item>
        </template>
        <template v-if="detail.businessType === 'batch_create' || detail.businessType === 'batch_modify'">
          <el-descriptions-item label="产品品类">{{ parsedJson?.productType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="数量">{{ parsedJson?.quantity || '-' }}</el-descriptions-item>
          <el-descriptions-item label="生产日期">{{ parsedJson?.productionDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="保质期">{{ parsedJson?.expiryDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产地">{{ parsedJson?.origin || '-' }}</el-descriptions-item>
          <el-descriptions-item label="批次描述">{{ parsedJson?.description || '-' }}</el-descriptions-item>
        </template>
        <template v-if="!detail.businessType || detail.businessType === '' || detail.businessType == null">
          <el-descriptions-item label="企业类型">{{ formatType(parsedJson?.enterpriseType) }}</el-descriptions-item>
          <el-descriptions-item label="地址">{{ parsedJson?.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="营业执照号">{{ parsedJson?.licenseNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="法人代表">{{ parsedJson?.legalPerson || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ parsedJson?.phone || '-' }}</el-descriptions-item>
        </template>
        <el-descriptions-item label="状态"><el-tag :type="stateTag(detail.state)" size="small">{{ stateLabel(detail.state) }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyApplications, cancelApplication, getApplicationDetail } from '@/api/workflow'
import { getEnterpriseAll } from '@/api/enterprise'

const list = ref([]); const loading = ref(false); const detailVisible = ref(false); const detail = ref(null)
const enterpriseMap = ref({})
const typeMap = { breeding:'养殖企业', slaughter:'屠宰企业', wholesale:'批发企业', retail:'零售企业' }
const stateMap = { 1:{label:'待初审',tag:'warning'}, 2:{label:'待终审',tag:'primary'}, 3:{label:'已通过',tag:'success'}, 4:{label:'已驳回',tag:'danger'}, 5:{label:'已取消',tag:'info'} }
function stateLabel(s) { return stateMap[s]?.label || '未知' }; function stateTag(s) { return stateMap[s]?.tag || '' }
function businessTypeLabel(t) { return t === 'batch_modify' || t === 'batch_modify_direct' ? '批次修改' : t === 'batch_create' ? '批次新增' : t === 'supply_chain_apply' ? '上下游关系' : '企业注册'; }
function businessTypeTag(t) { return t === 'batch_modify' || t === 'batch_modify_direct' ? 'warning' : t === 'batch_create' ? 'warning' : t === 'supply_chain_apply' ? 'primary' : 'success'; }
function formatType(t) { return typeMap[t] || t || '-'; }
function parseJson(data) { try { return JSON.parse(data || '{}') } catch(e) { return {} } }

function targetText(row) {
  const j = parseJson(row.jsonData)
  if (row.businessType === 'supply_chain_apply') {
    const up = enterpriseMap.value[j.upstreamEnterpriseId] || j.upstreamEnterpriseId || '?'
    const down = enterpriseMap.value[j.downstreamEnterpriseId] || j.downstreamEnterpriseId || '?'
    return up + ' → ' + down
  }
  if (row.businessType === 'batch_create') return j.productName || row.companyName || '-'
  if (row.businessType === 'batch_modify' || row.businessType === 'batch_modify_direct') return j.productName || row.companyName || '-'
  return row.companyName || '-'
}

const parsedJson = computed(() => {
  if (!detail.value?.jsonData) return null
  try { return JSON.parse(detail.value.jsonData) } catch(e) { return null }
})

onMounted(() => { loadEnterprises(); fetchList(); })

async function loadEnterprises() {
  try { const res = await getEnterpriseAll(); if (res.code === 200) { (res.data || []).forEach(e => { enterpriseMap.value[e.id] = e.name }) } } catch(e) {}
}

async function fetchList() {
  loading.value = true
  try { const res = await getMyApplications(); if (res.code === 200) list.value = res.data || [] }
  catch(e) { ElMessage.error('加载失败') } finally { loading.value = false }
}
async function showDetail(row) {
  try { const res = await getApplicationDetail(row.id); if (res.code === 200) { detail.value = res.data; detailVisible.value = true } }
  catch(e) { ElMessage.error('获取详情失败') }
}
async function handleCancel(id) {
  try { const res = await cancelApplication(id); if (res.code === 200) { ElMessage.success('已取消'); fetchList() } }
  catch(e) { ElMessage.error('取消失败') }
}
</script>