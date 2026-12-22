<template>
  <el-card shadow="never" style="max-width:700px">
    <template #header>
      <span style="font-weight:600">{{ isSuperAuditor ? '编辑批次' : '申请修改批次' }}</span>
    </template>
    <el-alert v-if="!isSuperAuditor" title="提交后将进入审批流程：审核员初审 → 管理员终审。审批通过后自动更新批次信息。" type="info" show-icon :closable="false" style="margin-bottom:16px" />
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="批次号">
        <el-input :value="form.batchNo" disabled />
      </el-form-item>
      <el-form-item label="产品名称" prop="productName">
        <el-input v-model="form.productName" />
      </el-form-item>
      <el-form-item label="产品品类" prop="productType">
        <el-input v-model="form.productType" />
      </el-form-item>
      <el-form-item label="数量" prop="quantity">
        <el-input-number v-model="form.quantity" :min="1" :max="999999" />
      </el-form-item>
      <el-form-item label="生产日期" prop="productionDate">
        <el-date-picker v-model="form.productionDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
      </el-form-item>
      <el-form-item label="产地" prop="origin">
        <el-input v-model="form.origin" />
      </el-form-item>
      <el-form-item label="批次描述" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="质检报告" prop="qualityReport">
        <el-input v-model="form.qualityReport" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ submitting ? '提交中...' : (isSuperAuditor ? '直接更新' : '提交审批') }}
        </el-button>
        <el-button @click="router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getBatchDetail, updateBatchDirect } from '@/api/productBatch'
import { submitBatchModifyDirect } from '@/api/workflow'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  id: null,
  batchNo: '',
  productName: '',
  productType: '',
  quantity: 1,
  productionDate: '',
  origin: '',
  description: '',
  qualityReport: ''
})

const rules = {
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }]
}

onMounted(async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('缺少批次ID')
    router.push('/enterprise/my/batch')
    return
  }
  try {
    const res = await getBatchDetail(id)
    if (res.code === 200 && res.data) {
      const batch = res.data
      form.id = batch.id
      form.batchNo = batch.batchNo
      form.productName = batch.productName
      form.productType = batch.productType
      form.quantity = batch.quantity || 1
      form.productionDate = batch.productionDate || ''
      form.origin = batch.origin || ''
      form.description = batch.description || ''
      form.qualityReport = batch.qualityReport || ''
    } else {
      ElMessage.error(res.msg || '批次不存在')
      router.push('/enterprise/my/batch')
    }
  } catch (e) {
    ElMessage.error('加载批次失败: ' + e.message)
    router.push('/enterprise/my/batch')
  }
})

const currentUser = JSON.parse(sessionStorage.getItem('user') || '{}')
const isSuperAuditor = currentUser?.role === 'super_auditor'
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    let res
    if (isSuperAuditor) {
      res = await updateBatchDirect({
        id: form.id,
        productName: form.productName,
        productType: form.productType,
        quantity: form.quantity,
        productionDate: form.productionDate,
        origin: form.origin,
        description: form.description,
        qualityReport: form.qualityReport
      })
    } else {
      const jsonData = JSON.stringify({
        productName: form.productName,
        productType: form.productType,
        quantity: form.quantity,
        productionDate: form.productionDate,
        origin: form.origin,
        description: form.description,
        qualityReport: form.qualityReport
      })
      res = await submitBatchModifyDirect({
        batchId: form.id,
        jsonData: jsonData
      })
    }
    if (res.code === 200) {
      ElMessage.success(isSuperAuditor ? '批次已更新' : '申请已提交，等待审核')
      router.back()
    } else {
      ElMessage.error(res.msg || (isSuperAuditor ? '更新失败' : '提交失败'))
    }
  } catch (e) {
    ElMessage.error((isSuperAuditor ? '更新失败' : '提交失败') + ': ' + e.message)
  } finally {
    submitting.value = false
  }
}
</script>