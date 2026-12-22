<template>
  <el-card shadow="never" style="max-width:700px">
    <template #header>
      <span style="font-weight:600">新增流通记录</span>
    </template>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="企业" prop="enterpriseId" v-if="!isEnterpriseUser">
        <el-select
          v-model="form.enterpriseId"
          placeholder="请选择企业"
          filterable
          style="width:100%"
          @change="handleEnterpriseChange"
        >
          <el-option
            v-for="e in enterpriseList"
            :key="e.id"
            :label="e.name + ' (' + typeLabel(e.enterpriseType) + ')'"
            :value="e.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="企业" v-if="isEnterpriseUser">
        <el-input :value="userEnterpriseName" disabled />
      </el-form-item>

      <el-form-item label="产品批号" prop="batchId">
        <el-select
          v-model="form.batchId"
          placeholder="请选择产品批号"
          filterable
          style="width:100%"
          @change="handleBatchChange"
        >
          <el-option
            v-for="b in batchList"
            :key="b.id"
            :label="`${b.batchNo} - ${b.productName}`"
            :value="b.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="产品名称" prop="productName">
        <el-input v-model="form.productName" placeholder="选择批号后自动填充" :disabled="!!form.batchId" />
      </el-form-item>
      <el-form-item label="产品品类" prop="productType">
        <el-input v-model="form.productType" placeholder="选择批号后自动填充" :disabled="!!form.batchId" />
      </el-form-item>
      <el-form-item label="数量" prop="quantity">
        <el-input-number v-model="form.quantity" :min="1" :max="999999" :disabled="!!form.batchId" />
      </el-form-item>
      <el-form-item label="来源" prop="source">
        <el-input v-model="form.source" placeholder="来源企业/自繁自养" />
      </el-form-item>
      <el-form-item label="操作人" prop="operator">
        <el-input v-model="form.operator" placeholder="操作人姓名" :disabled="isEnterpriseUser" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ submitting ? '提交中...' : '提交登记' }}
        </el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>

    <!-- 登记成功展示溯源码 -->
    <el-dialog v-model="resultVisible" title="登记成功" width="420px">
      <div style="text-align:center;padding:20px">
        <el-icon style="font-size:48px;color:#67c23a"><SuccessFilled /></el-icon>
        <p style="margin:16px 0;font-size:18px;font-weight:bold">溯源码</p>
        <el-tag style="font-size:20px;padding:8px 24px" type="success">{{ resultCode }}</el-tag>
        <p style="margin-top:12px;color:#999">请妥善保管此码，消费者可凭此码查询溯源信息</p>
      </div>
      <template #footer>
        <el-button @click="resultVisible=false;  $router.push('/trace/record')">返回列表</el-button>
        <el-button type="primary" @click="resultVisible=false; resetForm()">继续登记</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { createTraceRecord } from '@/api/trace'
import { getEnterpriseList } from '@/api/enterprise'
import { getBatchesByEnterprise } from '@/api/productBatch'

const formRef = ref(null)
const submitting = ref(false)
const enterpriseList = ref([])
const batchList = ref([])
const isEnterpriseUser = ref(false)
const userEnterpriseName = ref('')
const resultVisible = ref(false)
const resultCode = ref('')

const form = reactive({
  enterpriseId: '',
  enterpriseType: '',
  batchId: '',
  productName: '',
  productType: '',
  quantity: 1,
  source: '',
  operator: '',
  remark: ''
})

const rules = {
  enterpriseId: [{ required: true, message: '请选择企业', trigger: 'change' }],
  batchId: [{ required: true, message: '请选择产品批号', trigger: 'change' }],
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  operator: [{ required: true, message: '请输入操作人', trigger: 'blur' }]
}

const typeMap = { breeding:'养殖', slaughter:'屠宰', wholesale:'批发', retail:'零售' }
function typeLabel(t) { return typeMap[t] || t }

async function loadBatches(enterpriseId) {
  if (!enterpriseId) return
  try {
    const res = await getBatchesByEnterprise(enterpriseId)
    if (res.code === 200) {
      batchList.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(async () => {
  try {
    const userStr = sessionStorage.getItem('user')
    const currentUser = userStr ? JSON.parse(userStr) : null
    isEnterpriseUser.value = currentUser?.role === 'enterprise'
    form.operator = currentUser?.realName || ''

    const res = await getEnterpriseList()
    if (res.code === 200) {
      enterpriseList.value = res.data || []
      if (isEnterpriseUser.value && enterpriseList.value.length > 0) {
        const ent = enterpriseList.value[0]
        form.enterpriseId = ent.id
        form.enterpriseType = ent.enterpriseType
        userEnterpriseName.value = ent.name
        // 企业用户企业字段必填不用选
        if (form.enterpriseId) {
          rules.enterpriseId = []
        }
        // 加载批次
        await loadBatches(ent.id)
      }
    }
  } catch (e) {
    console.error(e)
  }
})

function handleEnterpriseChange(val) {
  const ent = enterpriseList.value.find(e => e.id === val)
  if (ent) form.enterpriseType = ent.enterpriseType
  // 企业变更后重置批号和产品信息
  form.batchId = ''
  form.productName = ''
  form.productType = ''
  form.quantity = 1
  loadBatches(val)
}

function handleBatchChange(val) {
  const batch = batchList.value.find(b => b.id === val)
  if (batch) {
    form.productName = batch.productName || ''
    form.productType = batch.productType || ''
    form.quantity = batch.quantity || 1
  }
}

function resetForm() {
  form.batchId = ''
  form.productName = ''
  form.productType = ''
  form.quantity = 1
  form.source = ''
  form.operator = ''
  form.remark = ''
  formRef.value?.resetFields()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const res = await createTraceRecord({ ...form })
    if (res.code === 200) {
      resultCode.value = res.data?.traceCode || ''
      resultVisible.value = true
    } else {
      ElMessage.error(res.msg || '登记失败')
    }
  } catch (e) {
    ElMessage.error('登记失败: ' + e.message)
  } finally {
    submitting.value = false
  }
}
</script>