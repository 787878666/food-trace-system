<template>
  <el-card shadow="never">
    <template #header>
      <span style="font-weight:600">{{ isDetail ? '企业详情' : isEdit ? '编辑企业' : '新增企业' }}</span>
    </template>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width:600px">
      <el-form-item label="企业名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入企业名称" :disabled="isDetail" />
      </el-form-item>
      <el-form-item label="企业类型" prop="enterpriseType">
        <el-select v-model="form.enterpriseType" placeholder="请选择" style="width:100%" :disabled="isDetail">
          <el-option label="养殖企业" value="breeding" />
          <el-option label="屠宰企业" value="slaughter" />
          <el-option label="批发企业" value="wholesale" />
          <el-option label="零售企业" value="retail" />
        </el-select>
      </el-form-item>
      <el-form-item label="地址" prop="address">
        <el-input v-model="form.address" placeholder="请输入地址" :disabled="isDetail" />
      </el-form-item>
      <el-form-item label="营业执照号" prop="licenseNo">
        <el-input v-model="form.licenseNo" placeholder="请输入营业执照号" :disabled="isDetail" />
      </el-form-item>
      <el-form-item label="法人代表" prop="legalPerson">
        <el-input v-model="form.legalPerson" placeholder="请输入法人代表" :disabled="isDetail" />
      </el-form-item>
      <el-form-item label="联系电话" prop="phone">
        <el-input v-model="form.phone" placeholder="请输入联系电话" :disabled="isDetail" />
      </el-form-item>
      <el-form-item label="营业执照" v-if="form.licenseImg || isEnterprise">
        <div>
          <img v-if="form.licenseImg" :src="licenseImgUrl" style="max-width:300px;max-height:300px;border:1px solid #ddd;border-radius:4px;display:block;margin-bottom:8px" />
          <div v-else style="color:#999;margin-bottom:8px">暂未上传营业执照</div>
          <template v-if="isEnterprise">
            <input type="file" ref="fileInput" accept=".png" style="display:none" @change="handleFileChange" />
            <el-button size="small" type="primary" @click="$refs.fileInput.click()">
              {{ form.licenseImg ? '重新上传' : '上传营业执照' }}
            </el-button>
            <span v-if="uploading" style="margin-left:8px;color:#999">上传中...</span>
          </template>
        </div>
      </el-form-item>
      <el-form-item v-if="isSuperAuditor" label="状态" prop="status">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" :disabled="isDetail" />
      </el-form-item>
      <el-form-item>
        <template v-if="isDetail">
          <el-button @click="$router.back()">返回</el-button>
        </template>
        <template v-else>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ submitting ? '提交中...' : '保存' }}</el-button>
          <el-button v-if="isSuperAuditor && isEdit" type="danger" @click="handleDelete">删除</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </template>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEnterpriseById, addEnterprise, updateEnterprise, deleteEnterprise, uploadLicense } from '@/api/enterprise'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const fileInput = ref(null)
const uploading = ref(false)
const isDetail = computed(() => route.query.mode === 'detail')
const isEdit = computed(() => !!route.params.id)
const currentUser = JSON.parse(sessionStorage.getItem('user') || '{}')
const isSuperAuditor = ref(currentUser?.role === 'super_auditor')
const isEnterprise = ref(currentUser?.role === 'enterprise')

const licenseImgUrl = computed(() => {
  if (form.value.licenseImg) {
    return `/api/enterprise/get-license-img?imgName=${form.value.licenseImg}`
  }
  return ''
})

const form = ref({
  name: '',
  enterpriseType: '',
  address: '',
  licenseNo: '',
  legalPerson: '',
  phone: '',
  licenseImg: '',
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  enterpriseType: [{ required: true, message: '请选择企业类型', trigger: 'change' }]
}

onMounted(() => {
  if (isEdit.value) loadEnterprise(route.params.id)
})

async function loadEnterprise(id) {
  try {
    const res = await getEnterpriseById(id)
    if (res.code === 200 && res.data) form.value = { ...res.data }
  } catch (e) { ElMessage.error('加载企业信息失败') }
}

async function handleFileChange(e) {
  const file = e.target.files[0]
  if (!file) return
  if (!file.name.toLowerCase().endsWith('.png')) {
    ElMessage.error('仅支持PNG格式')
    return
  }
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    const res = await uploadLicense(fd)
    if (res.code === 200 && res.imgName) {
      form.value.licenseImg = res.imgName
      ElMessage.success('营业执照上传成功')
    } else {
      ElMessage.error(res.msg || '上传失败')
    }
  } catch (e) {
    ElMessage.error('上传失败: ' + e.message)
  } finally {
    uploading.value = false
    fileInput.value.value = ''
  }
}

async function handleDelete() {
  try {
    await ElMessageBox.confirm('确认删除该企业？删除后不可恢复')
    await deleteEnterprise(route.params.id)
    ElMessage.success('删除成功')
    router.push('/enterprise')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) { await updateEnterprise(form.value); ElMessage.success('更新成功') }
    else { await addEnterprise(form.value); ElMessage.success('新增成功') }
    router.push('/enterprise')
  } catch (e) { ElMessage.error('操作失败: ' + e.message) }
  finally { submitting.value = false }
}
</script>