<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span style="font-weight:600">{{ pageTitle() }}</span>
          <el-button v-if="isSuperAuditor" type="primary" @click="$router.push('/enterprise/add')">
            <el-icon><Plus /></el-icon> 新增企业
          </el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading" stripe border style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="企业名称" min-width="160" />
        <el-table-column label="企业类型" width="120">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.enterpriseType)" size="small">
              {{ typeLabel(row.enterpriseType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="legalPerson" label="法人" width="100" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-if="isEnterprise" :model-value="row.status === 1" @change="(val) => handleStatusChange(row.id, val ? 1 : 0)" />
            <el-tag v-else :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push('/enterprise/edit/'+row.id+'?mode=detail')">详情</el-button>
            <el-button v-if="isSuperAuditor" size="small" type="primary" @click="$router.push('/enterprise/edit/'+row.id+'?mode=edit')">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top:16px;text-align:right">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="limit"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getEnterprisePage, deleteEnterprise, updateEnterpriseStatus } from '@/api/enterprise'

const route = useRoute()
const userStr = sessionStorage.getItem('user')
const currentUser = userStr ? JSON.parse(userStr) : null
const isAuditor = ref(currentUser?.role === 'auditor')
const isEnterprise = ref(currentUser?.role === 'enterprise')
const isSuperAuditor = ref(currentUser?.role === 'super_auditor')
const list = ref([])
const loading = ref(false)
const page = ref(1)
const limit = ref(10)
const total = ref(0)
const enterpriseType = computed(() => route.params.type || '')

const typeMap = {
  breeding: { label: '养殖企业', tag: 'success' },
  slaughter: { label: '屠宰企业', tag: 'warning' },
  wholesale: { label: '批发企业', tag: 'primary' },
  retail: { label: '零售企业', tag: 'info' }
}
function typeLabel(t) { return typeMap[t]?.label || t }
function typeTag(t) { return typeMap[t]?.tag || '' }
function pageTitle() {
  if (enterpriseType.value) {
    return typeMap[enterpriseType.value]?.label + ' - 企业列表' || '企业列表'
  }
  return '我的企业'
}

onMounted(() => fetchList())
watch(enterpriseType, () => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const params = { page: page.value, limit: limit.value }
    if (enterpriseType.value) {
      params.enterpriseType = enterpriseType.value
    }
    const res = await getEnterprisePage(params)
    list.value = res.data || []
    total.value = res.count || 0
  } catch (e) {
    ElMessage.error('加载失败: ' + e.message)
  } finally {
    loading.value = false
  }
}

async function handleStatusChange(id, status) {
  try {
    await updateEnterpriseStatus({ id, status })
    ElMessage.success('状态已更新')
    fetchList()
  } catch (e) {
    ElMessage.error('状态更新失败')
  }
}

async function handleDelete(id) {
  try {
    await deleteEnterprise(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    ElMessage.error('删除失败: ' + e.message)
  }
}
</script>
