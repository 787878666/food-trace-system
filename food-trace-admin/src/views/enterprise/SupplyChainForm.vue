<template>
  <el-card shadow="never" style="max-width:650px">
    <template #header><span style="font-weight:600">{{ isEdit ? '编辑上下游关系' : '新增上下游关系' }}</span></template>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="130px">
      <el-form-item label="上游企业" prop="upstreamEnterpriseId">
        <el-select v-model="form.upstreamEnterpriseId" placeholder="请选择上游企业" filterable style="width:100%" :loading="entLoading">
          <el-option v-for="e in enterpriseList" :key="e.id" :label="e.name" :value="e.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="下游企业" prop="downstreamEnterpriseId">
        <el-select v-model="form.downstreamEnterpriseId" placeholder="请选择下游企业" filterable style="width:100%" :loading="entLoading">
          <el-option v-for="e in enterpriseList" :key="e.id" :label="e.name" :value="e.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="关联批次">
        <el-select v-model="form.batchId" placeholder="可选" clearable style="width:100%" :loading="batchLoading">
          <el-option v-for="b in batchList" :key="b.id" :label="b.batchNo + ' - ' + (b.productName||'')" :value="b.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="联系人">
        <el-input v-model="form.contactPerson" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="form.address" />
      </el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ submitting ? '提交中...' : '保存' }}</el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addSupplyChain, updateSupplyChain, getSupplyChainById } from '@/api/supplyChain'
import { getEnterprisePage } from '@/api/enterprise'
import { getBatchPage } from '@/api/productBatch'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const isEdit = computed(() => !!route.params.id)
const type = computed(() => route.params.type)

const form = reactive({
  upstreamEnterpriseId: null, downstreamEnterpriseId: null, batchId: null,
  contactPerson: '', phone: '', address: '', status: 1
})

const enterpriseList = ref([])
const entLoading = ref(false)
const batchList = ref([])
const batchLoading = ref(false)

const rules = {
  upstreamEnterpriseId: [{ required: true, message: '请选择上游企业', trigger: 'change' }],
  downstreamEnterpriseId: [{ required: true, message: '请选择下游企业', trigger: 'change' }]
}

onMounted(() => { loadEnterprises(); loadBatches(); if (isEdit.value) loadSupplyChain(); })

async function loadEnterprises() {
  entLoading.value = true
  try {
    const res = await getEnterprisePage({ page: 1, limit: 999 })
    enterpriseList.value = res.data || []
  } finally { entLoading.value = false }
}

async function loadBatches() {
  batchLoading.value = true
  try {
    const res = await getBatchPage({ page: 1, limit: 999 })
    batchList.value = res.data || []
  } finally { batchLoading.value = false }
}

async function loadSupplyChain() {
  try {
    const res = await getSupplyChainById(route.params.id)
    if (res.code === 200 && res.data) Object.assign(form, res.data)
  } catch (e) { ElMessage.error('加载失败') }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) { await updateSupplyChain(form); ElMessage.success('更新成功') }
    else { await addSupplyChain(form); ElMessage.success('新增成功') }
    router.back()
  } catch (e) { ElMessage.error('操作失败: ' + e.message) }
  finally { submitting.value = false }
}
</script>