<template>
  <el-card shadow="never" style="max-width:600px">
    <template #header><span style="font-weight:600">公司申请</span></template>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="公司名称" prop="companyName">
        <el-input v-model="form.companyName" placeholder="如：新希望养殖场" />
      </el-form-item>
      <el-form-item label="企业类型" prop="enterpriseType">
        <el-select v-model="form.enterpriseType" placeholder="请选择" style="width:100%">
          <el-option label="养殖企业" value="breeding" />
          <el-option label="屠宰企业" value="slaughter" />
          <el-option label="批发企业" value="wholesale" />
          <el-option label="零售企业" value="retail" />
        </el-select>
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="form.address" placeholder="公司地址" />
      </el-form-item>
      <el-form-item label="营业执照号">
        <el-input v-model="form.licenseNo" />
      </el-form-item>
      <el-form-item label="法人代表">
        <el-input v-model="form.legalPerson" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ submitting ? '提交中...' : '提交申请' }}
        </el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
    <el-dialog v-model="resultVisible" title="提交成功" width="380px">
      <div style="text-align:center;padding:16px">
        <el-icon style="font-size:48px;color:#67c23a"><SuccessFilled /></el-icon>
        <p style="margin:12px 0;font-size:16px">申请已提交，等待审核</p>
      </div>
      <template #footer>
        <el-button @click="$router.push('/workflow/my-applications')">查看我的申请</el-button>
        <el-button type="primary" @click="resultVisible=false; resetForm()">继续申请</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { submitApplication } from '@/api/workflow'
const formRef = ref(null)
const submitting = ref(false)
const resultVisible = ref(false)
const form = reactive({ companyName:'', enterpriseType:'', address:'', licenseNo:'', legalPerson:'', phone:'' })
const rules = { companyName:[{required:true,message:'请输入公司名称',trigger:'blur'}], enterpriseType:[{required:true,message:'请选择企业类型',trigger:'change'}] }
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const res = await submitApplication(form)
    if (res.code === 200) { resultVisible.value = true }
    else { ElMessage.error(res.msg || '提交失败') }
  } catch (e) { ElMessage.error('提交失败: ' + e.message) }
  finally { submitting.value = false }
}
function resetForm() {
  form.companyName=''; form.enterpriseType=''; form.address=''; form.licenseNo=''; form.legalPerson=''; form.phone=''
  formRef.value?.resetFields()
}
</script>
