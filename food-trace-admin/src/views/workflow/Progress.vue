<template>
  <el-card shadow="never">
    <template #header><span style="font-weight:600">申请进度</span></template>
    <el-alert title="在此查看您提交的公司申请当前所处的审批阶段" type="info" show-icon :closable="false" style="margin-bottom:16px" />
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
      <el-table-column label="当前阶段" width="140">
        <template #default="{ row }">
          <el-tag :type="stageTag(row.state)" size="medium" style="font-size:14px">{{ stageLabel(row.state) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="170" />
      <el-table-column label="流程" min-width="240">
        <template #default="{ row }">
          <div style="display:flex;align-items:center;gap:4px">
            <el-tag size="small" :type="row.state >= 1 ? 'success' : 'info'">申请已提交</el-tag>
            <el-icon><ArrowRight /></el-icon>
            <el-tag size="small" :type="row.state >= 2 ? 'success' : 'info'">{{ row.state === 4 ? '初审驳回' : '初审通过' }}</el-tag>
            <el-icon><ArrowRight /></el-icon>
            <el-tag size="small" :type="row.state === 3 ? 'success' : row.state === 4 ? 'danger' : 'info'">{{ row.state === 3 ? '终审通过' : row.state === 5 ? '已取消' : row.state === 4 ? '终审驳回' : '待终审' }}</el-tag>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyApplications } from '@/api/workflow'
const list = ref([]); const loading = ref(false)
const stageMap = { 1:{label:'初审待审',tag:'warning'}, 2:{label:'终审待审',tag:'primary'}, 3:{label:'已通过',tag:'success'}, 4:{label:'已驳回',tag:'danger'}, 5:{label:'已取消',tag:'info'} }
function stageLabel(s) { return stageMap[s]?.label || '未知' }; function stageTag(s) { return stageMap[s]?.tag || '' }
onMounted(() => fetchList())
async function fetchList() {
  loading.value = true
  try { const res = await getMyApplications(); if (res.code === 200) list.value = res.data || [] }
  catch(e) { ElMessage.error('加载失败') } finally { loading.value = false }
}
</script>
