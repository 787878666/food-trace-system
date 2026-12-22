<template>
  <el-card shadow="never" style="max-width:700px">
    <template #header>
      <span style="font-weight:600">申请修改批次</span>
    </template>
    <el-alert title="提交后将进入审批流程：审核员初审 → 管理员终审。审批通过后自动更新流通记录。" type="info" show-icon :closable="false" style="margin-bottom:16px" />
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="溯源码">
        <el-input :value="form.traceCode" disabled />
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
      <el-form-item label="保质期" prop="expiryDate">
        <el-date-picker v-model="form.expiryDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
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
          {{ submitting ? '提交中...' : '提交审批' }}
        </el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRecordById, directUpdateRecord } from '@/api/trace'
import { submitBatchModify } from '@/api/workflow'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const currentUser = JSON.parse(sessionStorage.getItem('user') || '{}')
const isSuperAuditor = currentUser?.role === 'super_auditor'



const form = reactive({
  traceRecordId: null,
  traceCode: '',
  productName: '',
  productType: '',
  quantity: 1,
  productionDate: '',
  expiryDate: '',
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
    ElMessage.error('缺少记录ID')
    router.push('/trace/record')
    return
  }
  try {
    const res = await getRecordById(id)
    if (res.code === 200 && res.data) {
      const record = res.data
      form.traceRecordId = record.id
      form.traceCode = record.traceCode
      form.productName = record.productName
      form.productType = record.productType
      form.quantity = record.quantity
      form.origin = record.source
    } else {
      ElMessage.error(res.msg || '记录不存在')
      router.push('/trace/record')
    }
  } catch (e) {
    ElMessage.error('加载记录失败: ' + e.message)
    router.push('/trace/record')
  }
})
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    let res
    if (isSuperAuditor) {
      res = await directUpdateRecord({
        id: form.traceRecordId,
        productName: form.productName,
        productType: form.productType,
        quantity: form.quantity,
        source: form.origin,
        operator: form.operator,
        remark: form.remark
      })
    } else {
      const jsonData = JSON.stringify({
        productName: form.productName,
        productType: form.productType,
        quantity: form.quantity,
        productionDate: form.productionDate,
        expiryDate: form.expiryDate,
        origin: form.origin,
        description: form.description,
        qualityReport: form.qualityReport
      })
      res = await submitBatchModify({
        traceRecordId: form.traceRecordId,
        jsonData: jsonData
      })
    }
    if (res.code === 200) {
      ElMessage.success(isSuperAuditor ? '已更新' : '申请已提交，等待审核')
      router.push(isSuperAuditor ? '/trace/record' : '/workflow/my-applications')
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