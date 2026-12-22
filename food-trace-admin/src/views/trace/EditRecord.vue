<template>
  <el-card shadow="never" style="max-width:700px">
    <template #header>
      <span style="font-weight:600">编辑流通信息</span>
    </template>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="企业">
        <el-input :value="enterpriseName" disabled />
      </el-form-item>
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
      <el-form-item label="来源" prop="source">
        <el-input v-model="form.source" />
      </el-form-item>
      <el-form-item label="操作人" prop="operator">
        <el-input v-model="form.operator" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ submitting ? '保存中...' : '保存修改' }}
        </el-button>
        <el-button @click="$router.push('/trace/record')">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRecordById, updateRecord } from '@/api/trace'
import { getEnterpriseList } from '@/api/enterprise'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const enterpriseName = ref('')

const form = reactive({
  id: null,
  traceCode: '',
  enterpriseId: null,
  productName: '',
  productType: '',
  quantity: 1,
  source: '',
  operator: '',
  remark: ''
})

const rules = {
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  operator: [{ required: true, message: '请输入操作人', trigger: 'blur' }]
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
      form.id = record.id
      form.traceCode = record.traceCode
      form.enterpriseId = record.enterpriseId
      form.productName = record.productName
      form.productType = record.productType
      form.quantity = record.quantity
      form.source = record.source
      form.operator = record.operator
      form.remark = record.remark
      // 查出企业名称用于展示
      const entRes = await getEnterpriseList()
      if (entRes.code === 200) {
        const ent = (entRes.data || []).find(e => e.id === record.enterpriseId)
        if (ent) enterpriseName.value = ent.name
      }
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
    const res = await updateRecord({
      id: form.id,
      productName: form.productName,
      productType: form.productType,
      quantity: form.quantity,
      source: form.source,
      operator: form.operator,
      remark: form.remark
    })
    if (res.code === 200) {
      ElMessage.success('更新成功')
      router.push('/trace/record')
    } else {
      ElMessage.error(res.msg || '更新失败')
    }
  } catch (e) {
    ElMessage.error('更新失败: ' + e.message)
  } finally {
    submitting.value = false
  }
}
</script>
