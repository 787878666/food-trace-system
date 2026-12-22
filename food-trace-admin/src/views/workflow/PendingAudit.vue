<template>
  <el-card shadow="never">
    <template #header><span style="font-weight:600">待审批申请</span></template>
    <el-table :data="list" v-loading="loading" stripe border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="companyName" label="公司名称" min-width="160" />
      <el-table-column label="业务类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.businessType === 'batch_modify' ? 'warning' : 'success'" size="small">
            {{ row.businessType === 'batch_modify' ? '批次修改' : '企业注册' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请人" width="100"><template #default="{ row }">{{ userMap[row.initiator] || row.initiator }}</template></el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="170" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" type="success" @click="handleApprove(row.id)">通过</el-button>
          <el-button size="small" type="danger" @click="handleReject(row.id)">驳回</el-button>
          <el-button size="small" @click="showDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="detailVisible" title="申请详情" width="550px">
      <el-descriptions :column="1" border v-if="detail" style="margin-bottom:16px">
        <el-descriptions-item label="业务类型">
          <el-tag :type="detail.businessType === 'batch_modify' ? 'warning' : 'success'" size="small">
            {{ detail.businessType === 'batch_modify' ? '批次修改' : '企业注册' }}
          </el-tag>
        </el-descriptions-item>
        <!-- 企业注册 -->
        <template v-if="detail.businessType !== 'batch_modify'">
          <el-descriptions-item label="公司名称">{{ detail.companyName }}</el-descriptions-item>
          <el-descriptions-item label="企业类型">{{ typeLabel(parsedJson?.enterpriseType) }}</el-descriptions-item>
          <el-descriptions-item label="地址">{{ parsedJson?.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="营业执照号">{{ parsedJson?.licenseNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="法人代表">{{ parsedJson?.legalPerson || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ parsedJson?.phone || '-' }}</el-descriptions-item>
        </template>
        <!-- 批次修改 -->
        <template v-if="detail.businessType === 'batch_modify'">
          <el-descriptions-item label="产品名称">{{ parsedJson?.productName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产品品类">{{ parsedJson?.productType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="数量">{{ parsedJson?.quantity || '-' }}</el-descriptions-item>
          <el-descriptions-item label="生产日期">{{ parsedJson?.productionDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="保质期">{{ parsedJson?.expiryDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产地">{{ parsedJson?.origin || '-' }}</el-descriptions-item>
          <el-descriptions-item label="批次描述">{{ parsedJson?.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="质检报告">{{ parsedJson?.qualityReport || '-' }}</el-descriptions-item>
        </template>
        <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
      <div style="text-align:center">
        <el-button type="success" @click="handleApprove(detail.id)">通过</el-button>
        <el-button type="danger" @click="handleReject(detail.id)">驳回</el-button>
      </div>
    </el-dialog>
  </el-card>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingAudit, auditApprove, auditReject, getApplicationDetail } from '@/api/workflow'
import { getUserNames } from '@/api/user'
const list = ref([]); const loading = ref(false); const detailVisible = ref(false); const detail = ref(null)
const userMap = ref({})
const typeMap = { breeding:'养殖企业', slaughter:'屠宰企业', wholesale:'批发企业', retail:'零售企业' }
function typeLabel(t) { return typeMap[t] || t || '-' }
const parsedJson = computed(() => {
  if (!detail.value?.jsonData) return null
  try { return JSON.parse(detail.value.jsonData) } catch(e) { return null }
})
onMounted(() => { loadUsers(); fetchList(); })
async function fetchList() {
  loading.value = true
  try { const res = await getPendingAudit(); if (res.code === 200) list.value = res.data || [] }
  catch(e) { ElMessage.error('加载失败') } finally { loading.value = false }
}
async function showDetail(row) {
  try { const res = await getApplicationDetail(row.id); if (res.code === 200) { detail.value = res.data; detailVisible.value = true } }
  catch(e) { ElMessage.error('获取详情失败') }
}
async function handleApprove(id) {
  try { await ElMessageBox.confirm('确认通过该申请？'); const res = await auditApprove(id); if (res.code === 200) { ElMessage.success('已通过，等待终审'); fetchList(); detailVisible.value = false } }
  catch(e) { if (e !== 'cancel') ElMessage.error('操作失败') }
}
async function handleReject(id) {
  try { await ElMessageBox.confirm('确认驳回该申请？'); const res = await auditReject(id); if (res.code === 200) { ElMessage.success('已驳回'); fetchList(); detailVisible.value = false } }
  catch(e) { if (e !== 'cancel') ElMessage.error('操作失败') }
}
async function loadUsers() {
  try { const res = await getUserNames(); if (res.code === 200) { (res.data || []).forEach(u => { userMap.value[u.id] = u.realName }) } } catch(e) {}
}

</script>
