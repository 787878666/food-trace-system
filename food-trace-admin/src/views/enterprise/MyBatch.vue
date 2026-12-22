<template>
  <el-card shadow="never">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span style="font-weight:600">产品批次管理</span>
        <el-button type="primary" @click="openCreateDialog">新增产品批次</el-button>
      </div>
    </template>
    <el-table :data="list" v-loading="loading" stripe border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="batchNo" label="批次号" min-width="150" />
      <el-table-column prop="productName" label="产品名称" min-width="140" />
      <el-table-column prop="productType" label="品类" width="100" />
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column prop="traceCode" label="溯源码" width="160" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'info'" size="small">
            {{ row.status === 1 ? "已通过" : row.status === 2 ? "已驳回" : "待审" }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="warning" @click='$router.push("/enterprise/batch-modify/" + row.id)'>修改</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="createDialogVisible" title="新增产品批次" width="500px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="createForm.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="产品品类" prop="productType">
          <el-input v-model="createForm.productType" placeholder="如：活猪、白条猪、分割肉" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="createForm.quantity" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="生产日期">
          <el-date-picker v-model="createForm.productionDate" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="保质期">
          <el-date-picker v-model="createForm.expiryDate" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="产地">
          <el-input v-model="createForm.origin" placeholder="请输入产地" />
        </el-form-item>
        <el-form-item label="批次描述">
          <el-input v-model="createForm.description" type="textarea" :rows="2" placeholder="可选，批次备注说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreate">提交申请</el-button>
      </template>
    </el-dialog>

    <div style="margin-top:16px;text-align:right">
      <el-pagination
        v-model:current-page="page" v-model:page-size="limit" :total="total"
        layout="total, prev, pager, next" @current-change="fetchList" />
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { ElMessage } from "element-plus"
import { getBatchPage } from "@/api/productBatch"
import { submitBatchCreate } from "@/api/workflow"

const list = ref([])
const loading = ref(false)
const page = ref(1)
const limit = ref(10)
const total = ref(0)

const createDialogVisible = ref(false)
const createFormRef = ref(null)
const creating = ref(false)
const createForm = ref({
  productName: "", productType: "", quantity: 1,
  productionDate: "", expiryDate: "", origin: "", description: ""
})
const createRules = {
  productName: [{ required: true, message: "请输入产品名称", trigger: "blur" }],
  productType: [{ required: true, message: "请输入产品品类", trigger: "blur" }],
  quantity: [{ required: true, message: "请输入数量", trigger: "blur" }]
}

onMounted(() => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const res = await getBatchPage({ page: page.value, limit: limit.value })
    list.value = res.data || []
    total.value = res.count || 0
  } catch (e) { ElMessage.error("加载失败: " + e.message) }
  finally { loading.value = false }
}

function openCreateDialog() {
  createForm.value = {
    productName: "", productType: "", quantity: 1,
    productionDate: "", expiryDate: "", origin: "", description: ""
  }
  createDialogVisible.value = true
}

async function handleCreate() {
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return
  creating.value = true
  try {
    const jsonData = JSON.stringify({
      productName: createForm.value.productName,
      productType: createForm.value.productType,
      quantity: createForm.value.quantity,
      productionDate: createForm.value.productionDate || "",
      expiryDate: createForm.value.expiryDate || "",
      origin: createForm.value.origin || "",
      description: createForm.value.description || ""
    })
    const res = await submitBatchCreate({ jsonData })
    if (res.code === 200) {
      ElMessage.success("批次创建申请已提交，等待审核")
      createDialogVisible.value = false
      fetchList()
    } else {
      ElMessage.error(res.msg || "提交失败")
    }
  } catch (e) { ElMessage.error("提交失败: " + e.message) }
  finally { creating.value = false }
}
</script>