<template>
  <el-card shadow="never">
    <template #header><span style="font-weight:600">{{ typeLabel }} - 上下游关系申请</span></template>
    <el-table :data="list" v-loading="loading" stripe border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="关系" min-width="200">
        <template #default="{ row }">
          {{ getEntName(parseJson(row.jsonData)?.upstreamEnterpriseId) || '?' }} → {{ getEntName(parseJson(row.jsonData)?.downstreamEnterpriseId) || '?' }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="stateTag(row.state)" size="small">{{ stateLabel(row.state) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请人" width="100">
        <template #default="{ row }">{{ userMap[row.initiator] || row.initiator }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="170" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <template v-if="isAuditor && row.state === 1">
            <el-button size="small" type="success" @click="handleApprove(row.id)">通过</el-button>
            <el-button size="small" type="danger" @click="handleReject(row.id)">驳回</el-button>
          </template>
          <template v-if="isSuperAuditor && row.state === 2">
            <el-button size="small" type="success" @click="handleSuperApprove(row.id)">终审通过</el-button>
            <el-button size="small" type="danger" @click="handleSuperReject(row.id)">驳回</el-button>
          </template>
          <el-button size="small" @click="showDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="detailVisible" title="申请详情" width="550px">
      <el-descriptions :column="1" border v-if="detail" style="margin-bottom:16px">
        <el-descriptions-item label="上游企业">{{ getEntName(parsedJson?.upstreamEnterpriseId) || parsedJson?.upstreamEnterpriseId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下游企业">{{ getEntName(parsedJson?.downstreamEnterpriseId) || parsedJson?.downstreamEnterpriseId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="关联批次">{{ parsedJson?.batchId || '无' }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ parsedJson?.contactPerson || '-' }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ parsedJson?.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ parsedJson?.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
      <div style="text-align:center">
        <el-button v-if="isAuditor && detail.state === 1" type="success" @click="handleApprove(detail.id)">通过</el-button>
        <el-button v-if="isAuditor && detail.state === 1" type="danger" @click="handleReject(detail.id)">驳回</el-button>
        <el-button v-if="isSuperAuditor && detail.state === 2" type="success" @click="handleSuperApprove(detail.id)">终审通过</el-button>
        <el-button v-if="isSuperAuditor && detail.state === 2" type="danger" @click="handleSuperReject(detail.id)">驳回</el-button>
      </div>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingSupplyChainAuditByType, getPendingSuperSupplyChainAuditByType, auditApprove, auditReject, superAuditApprove, superAuditReject, getApplicationDetail } from '@/api/workflow'
import { getUserNames } from '@/api/user'
import { getEnterpriseAll } from '@/api/enterprise'

const route = useRoute()
const currentUser = JSON.parse(sessionStorage.getItem('user') || '{}')
const isAuditor = currentUser?.role === 'auditor'
const isSuperAuditor = currentUser?.role === 'super_auditor'

const type = computed(() => route.params.type)
const typeMap = { breeding:'养殖企业', slaughter:'屠宰企业', wholesale:'批发企业', retail:'零售企业' }
const typeLabel = computed(() => typeMap[type.value] || type.value)
const list = ref([]); const loading = ref(false); const detailVisible = ref(false); const detail = ref(null)
const userMap = ref({})
const enterpriseMap = ref({})
const stateMap = { 1:{label:'待初审',tag:'warning'}, 2:{label:'待终审',tag:'primary'}, 3:{label:'已通过',tag:'success'}, 4:{label:'已驳回',tag:'danger'}, 5:{label:'已取消',tag:'info'} }
function stateLabel(s) { return stateMap[s]?.label || '未知' }
function stateTag(s) { return stateMap[s]?.tag || '' }
function parseJson(jsonData) { try { return JSON.parse(jsonData || '{}') } catch(e) { return {} } }
function getEntName(id) { return enterpriseMap.value[id] || '' }
const parsedJson = computed(() => {
  if (!detail.value?.jsonData) return null
  try { return JSON.parse(detail.value.jsonData) } catch(e) { return null }
})

onMounted(() => { loadUsers(); loadEnterprises(); fetchList(); })
watch(type, () => fetchList())

async function loadUsers() {
  try { const res = await getUserNames(); if (res.code === 200) { (res.data || []).forEach(u => { userMap.value[u.id] = u.realName }) } } catch(e) {}
}

async function loadEnterprises() {
  try { const res = await getEnterpriseAll(); if (res.code === 200) { (res.data || []).forEach(e => { enterpriseMap.value[e.id] = e.name }) } } catch(e) {}
}

async function fetchList() {
  loading.value = true
  try {
    let res
    if (isAuditor) {
      res = await getPendingSupplyChainAuditByType(type.value)
    } else {
      res = await getPendingSuperSupplyChainAuditByType(type.value)
    }
    if (res.code === 200) list.value = res.data || []
  } catch(e) { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

async function showDetail(row) {
  try { const res = await getApplicationDetail(row.id); if (res.code === 200) { detail.value = res.data; detailVisible.value = true } }
  catch(e) { ElMessage.error('获取详情失败') }
}

async function handleApprove(id) {
  try { await ElMessageBox.confirm('确认通过该申请？'); const res = await auditApprove(id); if (res.code === 200) { ElMessage.success('已通过'); fetchList(); detailVisible.value = false } }
  catch(e) { if (e !== 'cancel') ElMessage.error('操作失败') }
}
async function handleReject(id) {
  try { await ElMessageBox.confirm('确认驳回该申请？'); const res = await auditReject(id); if (res.code === 200) { ElMessage.success('已驳回'); fetchList(); detailVisible.value = false } }
  catch(e) { if (e !== 'cancel') ElMessage.error('操作失败') }
}
async function handleSuperApprove(id) {
  try { await ElMessageBox.confirm('终审通过后将自动创建上下游关系，确认？'); const res = await superAuditApprove(id); if (res.code === 200) { ElMessage.success('终审通过'); fetchList(); detailVisible.value = false } }
  catch(e) { if (e !== 'cancel') ElMessage.error('操作失败') }
}
async function handleSuperReject(id) {
  try { await ElMessageBox.confirm('确认驳回该申请？'); const res = await superAuditReject(id); if (res.code === 200) { ElMessage.success('已驳回'); fetchList(); detailVisible.value = false } }
  catch(e) { if (e !== 'cancel') ElMessage.error('操作失败') }
}
</script>