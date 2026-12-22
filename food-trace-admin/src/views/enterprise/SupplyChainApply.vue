<template>
  <el-card shadow="never" style="max-width:650px">
    <template #header><span style="font-weight:600">提交上下游关系申请</span></template>
    <el-alert title="提交后将进入审批流程。审批通过后上下游关系自动建立。" type="info" show-icon :closable="false" style="margin-bottom:16px" />
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="本企业">
        <el-input :value="userEnterpriseName" disabled />
      </el-form-item>
      <el-form-item label="关系方向" prop="direction">
        <el-radio-group v-model="form.direction" @change="onDirectionChange">
          <el-radio value="downstream">我作为上游（我供给对方）</el-radio>
          <el-radio value="upstream">我作为下游（对方供给我）</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="对方企业类型" prop="targetEnterpriseType">
        <el-select v-model="form.targetEnterpriseType" placeholder="请选择" style="width:100%" @change="onTargetTypeChange">
          <el-option label="养殖企业" value="breeding" />
          <el-option label="屠宰企业" value="slaughter" />
          <el-option label="批发企业" value="wholesale" />
          <el-option label="零售企业" value="retail" />
        </el-select>
      </el-form-item>
      <el-form-item label="对方企业" prop="targetEnterpriseName">
        <el-select v-model="form.targetEnterpriseName" placeholder="请选择" filterable style="width:100%" :disabled="!form.targetEnterpriseType">
          <el-option v-for="e in targetEnterprises" :key="e.id" :label="e.name" :value="e.name" />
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
      <el-form-item label="电话">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="form.address" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ submitting ? '提交中...' : '提交申请' }}</el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getEnterpriseListByType, getEnterpriseList } from '@/api/enterprise'
import { getBatchPage } from '@/api/productBatch'
import { submitSupplyChainApply } from '@/api/workflow'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const userEnterpriseName = ref('')
const userEnterpriseId = ref(null)
const userEnterpriseType = ref('')
const targetEnterprises = ref([])
const batchList = ref([])
const batchLoading = ref(false)

const form = reactive({
  direction: 'downstream',
  targetEnterpriseType: '',
  targetEnterpriseName: '',
  batchId: null,
  contactPerson: '',
  phone: '',
  address: ''
})

const rules = {
  direction: [{ required: true, message: '请选择关系方向', trigger: 'change' }],
  targetEnterpriseType: [{ required: true, message: '请选择企业类型', trigger: 'change' }],
  targetEnterpriseName: [{ required: true, message: '请选择企业', trigger: 'change' }]
}

onMounted(async () => {
  const res = await getEnterpriseList()
  if (res.code === 200 && res.data && res.data.length > 0) {
    const ent = res.data[0]
    userEnterpriseName.value = ent.name
    userEnterpriseId.value = ent.id
    userEnterpriseType.value = ent.enterpriseType
  }
  loadBatches()
})

function onDirectionChange() { form.targetEnterpriseName = ''; targetEnterprises.value = []; }

async function onTargetTypeChange() {
  form.targetEnterpriseName = ''
  if (form.targetEnterpriseType) {
    const res = await getEnterpriseListByType(form.targetEnterpriseType)
    if (res.code === 200) targetEnterprises.value = (res.data || []).filter(e => e.id !== userEnterpriseId.value)
  } else {
    targetEnterprises.value = []
  }
}

async function loadBatches() {
  batchLoading.value = true
  try {
    const res = await getBatchPage({ page: 1, limit: 999 })
    batchList.value = res.data || []
  } catch (e) {}
  finally { batchLoading.value = false }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const targetEnt = targetEnterprises.value.find(e => e.name === form.targetEnterpriseName)
    if (!targetEnt) { ElMessage.error('未找到该企业'); return }

    const upId = form.direction === 'downstream' ? userEnterpriseId.value : targetEnt.id
    const downId = form.direction === 'downstream' ? targetEnt.id : userEnterpriseId.value

    const jsonData = JSON.stringify({
      enterpriseType: form.targetEnterpriseType,
      upstreamEnterpriseId: upId,
      downstreamEnterpriseId: downId,
      batchId: form.batchId || null,
      contactPerson: form.contactPerson,
      phone: form.phone,
      address: form.address
    })
    const res = await submitSupplyChainApply({ jsonData })
    if (res.code === 200) {
      ElMessage.success('申请已提交，等待审核')
      router.push('/workflow/my-applications')
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (e) {
    ElMessage.error('提交失败: ' + e.message)
  } finally {
    submitting.value = false
  }
}
</script>