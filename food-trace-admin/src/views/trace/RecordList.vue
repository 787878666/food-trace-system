<template>
  <el-card shadow="never">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span style="font-weight:600">流通记录</span>
        <el-button type="primary" @click="$router.push('/trace/create')">
          <el-icon><Plus /></el-icon> 新增流通记录
        </el-button>
      </div>
    </template>

    <div style="margin-bottom:16px">
      <el-input
        v-model="searchTraceCode"
        placeholder="搜索溯源码"
        clearable
        style="width:200px;margin-right:12px"
        @clear="fetchList"
      />
      <el-button type="primary" @click="fetchList">查询</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="traceCode" label="溯源码" width="180" />
      <el-table-column prop="productName" label="产品名称" min-width="120" />
      <el-table-column prop="enterpriseType" label="节点类型" width="100">
        <template #default="{ row }">
          <el-tag size="small">{{ typeLabel(row.enterpriseType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column prop="operator" label="操作人" width="100" />
      <el-table-column prop="createTime" label="登记时间" width="170" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button v-if="isEnterpriseUser" size="small" type="warning" @click="$router.push('/trace/batch-edit/' + row.id)">
            <el-icon><Edit /></el-icon> 申请修改
          </el-button>
          <template v-if="isSuperAuditor">
            <el-button type="primary" size="small" @click="$router.push('/trace/edit/' + row.id)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row.id)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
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
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRecordPage, deleteRecord } from '@/api/trace'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const loading = ref(false)
const page = ref(1)
const limit = ref(10)
const total = ref(0)
const searchTraceCode = ref('')
const isSuperAuditor = ref(false)
const isEnterpriseUser = ref(false)

const typeMap = { breeding:'养殖', slaughter:'屠宰', wholesale:'批发', retail:'零售' }
function typeLabel(t) { return typeMap[t] || t }

// 从 sessionStorage 获取当前用户
;(() => {
  const userStr = sessionStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    isSuperAuditor.value = user.role === 'super_auditor'
    isEnterpriseUser.value = user.role === 'enterprise'
  }
})()

onMounted(() => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const params = { page: page.value, limit: limit.value }
    if (searchTraceCode.value) params.traceCode = searchTraceCode.value
    const res = await getRecordPage(params)
    list.value = res.data || []
    total.value = res.count || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除该流通记录吗？此操作不可恢复。', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteRecord(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}
</script>