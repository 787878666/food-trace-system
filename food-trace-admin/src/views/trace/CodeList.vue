<template>
  <el-card shadow="never">
    <template #header>
      <span style="font-weight:600">溯源码管理</span>
    </template>
    <el-table :data="list" v-loading="loading" stripe border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="code" label="溯源码" width="200">
        <template #default="{ row }">
          <el-tag type="success">{{ row.code }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="productName" label="产品名称" min-width="150" />
      <el-table-column prop="origin" label="产地" min-width="150" />
      <el-table-column prop="createTime" label="生成时间" width="170" />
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
import { getCodePage } from '@/api/trace'

const list = ref([])
const loading = ref(false)
const page = ref(1)
const limit = ref(10)
const total = ref(0)

onMounted(() => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const res = await getCodePage({ page: page.value, limit: limit.value })
    list.value = res.data || []
    total.value = res.count || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>
