<template>
  <el-card shadow="never">
    <template #header><span style="font-weight:600">{{ typeLabel }} - 产品批次管理</span></template>
    <el-table :data="list" v-loading="loading" stripe border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="batchNo" label="批次号" min-width="150" />
      <el-table-column prop="productName" label="产品名称" min-width="140" />
      <el-table-column prop="productType" label="品类" width="100" />
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column prop="traceCode" label="溯源码" width="160" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'info'" size="small">
            {{ row.status === 1 ? '已通过' : row.status === 2 ? '已驳回' : '待审' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column v-if="isSuperAuditor" label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="warning" @click='$router.push("/enterprise/batch-modify/" + row.id)'>修改</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-if="isSuperAuditor" v-model="partnerDialogVisible" title="添加上下游关系" width="450px">
      <el-form :model="partnerForm" label-width="100px">
        <el-form-item label="企业类型" required>
          <el-select v-model="partnerForm.enterpriseType" placeholder="请选择企业类型" style="width:100%" @change="onTypeChange">
            <el-option label="养殖企业" value="breeding" />
            <el-option label="屠宰企业" value="slaughter" />
            <el-option label="批发企业" value="wholesale" />
            <el-option label="零售企业" value="retail" />
          </el-select>
        </el-form-item>
        <el-form-item label="合作企业" required>
          <el-select v-model="partnerForm.enterpriseId" placeholder="请先选择企业类型" style="width:100%" :loading="enterpriseLoading">
            <el-option v-for="e in enterpriseList" :key="e.id" :label="e.name" :value="e.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="partnerDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingPartner" @click="handleAddPartner">确认添加</el-button>
      </template>
    </el-dialog>
    <div style="margin-top:16px;text-align:right">
      <el-pagination
        v-model:current-page="page" v-model:page-size="limit" :total="total"
        layout="total, prev, pager, next" @current-change="fetchList" />
    </div>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getBatchPage } from '@/api/productBatch'
import { getEnterprisePage } from '@/api/enterprise'
import { addSupplyChain } from '@/api/supplyChain'

const route = useRoute()
const type = computed(() => route.params.type)
const typeMap = { breeding:'养殖企业', slaughter:'屠宰企业', wholesale:'批发企业', retail:'零售企业' }
const typeLabel = computed(() => typeMap[type.value] || type.value)
const list = ref([]); const loading = ref(false); const page = ref(1); const limit = ref(10); const total = ref(0)
const currentUser = JSON.parse(sessionStorage.getItem('user') || '{}')
const isSuperAuditor = currentUser?.role === 'super_auditor'
const partnerDialogVisible = ref(false)
const partnerForm = ref({ enterpriseId: null, enterpriseType: null })
const enterpriseList = ref([])
const enterpriseLoading = ref(false)
const savingPartner = ref(false)
const currentBatch = ref(null)

onMounted(() => fetchList())
watch(type, () => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const res = await getBatchPage({ page: page.value, limit: limit.value, enterpriseType: type.value })
    list.value = res.data || []
    total.value = res.count || 0
  } catch (e) { ElMessage.error('加载失败: ' + e.message) }
  finally { loading.value = false }
}

function openAddPartner(batch) {
  currentBatch.value = batch
  partnerForm.value = { enterpriseId: null, enterpriseType: type.value || null }
  enterpriseList.value = []
  if (partnerForm.value.enterpriseType) loadEnterprises()
  partnerDialogVisible.value = true
}

function onTypeChange() {
  partnerForm.value.enterpriseId = null;
  loadEnterprises();
}

async function loadEnterprises() {
  if (!partnerForm.value.enterpriseType) {
    enterpriseList.value = [];
    return;
  }
  enterpriseLoading.value = true
  try {
    const res = await getEnterprisePage({ page: 1, limit: 999, enterpriseType: partnerForm.value.enterpriseType })
    enterpriseList.value = res.data || []
  } catch (e) { /* ignore */ }
  finally { enterpriseLoading.value = false }
}

async function handleAddPartner() {
  if (!partnerForm.value.enterpriseId) {
    ElMessage.warning('请选择合作企业')
    return
  }
  savingPartner.value = true
  try {
    const selected = enterpriseList.value.find(e => e.id === partnerForm.value.enterpriseId)
    const res = await addSupplyChain({
      upstreamEnterpriseId: currentBatch.value.enterpriseId,
      downstreamEnterpriseId: selected?.id || null,
      batchId: currentBatch.value.id,
      contactPerson: selected?.legalPerson || '',
      phone: selected?.phone || '',
      status: 1
    })
    if (res.code === 200) {
      ElMessage.success('合作企业添加成功')
      partnerDialogVisible.value = false
    } else {
      ElMessage.error(res.msg || '添加失败')
    }
  } catch (e) { ElMessage.error('添加失败: ' + e.message) }
  finally { savingPartner.value = false }
}
</script>