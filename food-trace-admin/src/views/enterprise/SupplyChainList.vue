<template>
  <el-card shadow="never">
    <template #header><span style="font-weight:600">{{ typeLabel }} - 上下游关系管理</span></template>
    <el-tabs v-model="activeTab" type="border-card" @tab-change="onTabChange" style="margin-bottom:16px">
      <el-tab-pane label="上游企业" name="upstream" />
      <el-tab-pane label="下游企业" name="downstream" />
    </el-tabs>
    <el-table :data="chainList" v-loading="loading" stripe border style="width:100%">
      <el-table-column label="上游企业" min-width="160" v-if="activeTab === 'upstream'">
        <template #default="{ row }">{{ enterpriseMap[row.upstreamEnterpriseId] || '' }}</template>
      </el-table-column>
      <el-table-column label="本企业" min-width="160" v-if="activeTab === 'upstream'">
        <template #default="{ row }">{{ enterpriseMap[row.downstreamEnterpriseId] || '' }}</template>
      </el-table-column>
      <el-table-column label="本企业" min-width="160" v-if="activeTab === 'downstream'">
        <template #default="{ row }">{{ enterpriseMap[row.upstreamEnterpriseId] || '' }}</template>
      </el-table-column>
      <el-table-column label="下游企业" min-width="160" v-if="activeTab === 'downstream'">
        <template #default="{ row }">{{ enterpriseMap[row.downstreamEnterpriseId] || '' }}</template>
      </el-table-column>
      <el-table-column label="类型" width="120">
        <template #default="{ row }">
          <el-tag :type="typeTag(activeTab === 'upstream' ? getEntType(row.upstreamEnterpriseId) : getEntType(row.downstreamEnterpriseId))" size="small">
            {{ typeLabelMap[activeTab === 'upstream' ? getEntType(row.upstreamEnterpriseId) : getEntType(row.downstreamEnterpriseId)] || '-' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="contactPerson" label="联系人" width="100" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column label="关联批次" width="150">
        <template #default="{ row }">{{ batchMap[row.batchId] || '-' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted, watch } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import { getSupplyChainPage } from "@/api/supplyChain";
import { getEnterpriseAll } from "@/api/enterprise";
import { getBatchPage } from "@/api/productBatch";

const route = useRoute();
const type = computed(() => route.params.type);
const typeMap = { breeding: "养殖企业", slaughter: "屠宰企业", wholesale: "批发企业", retail: "零售企业" };
const typeLabel = computed(() => typeMap[type.value] || type.value);
const typeLabelMap = { breeding: "养殖企业", slaughter: "屠宰企业", wholesale: "批发企业", retail: "零售企业" };
function typeTag(t) { const m = { breeding: "success", slaughter: "warning", wholesale: "primary", retail: "info" }; return m[t] || ""; }

const activeTab = ref("downstream");
const chainList = ref([]);
const loading = ref(false);
const enterpriseMap = ref({});
const enterpriseTypeMap = ref({});
const batchMap = ref({});

onMounted(() => { loadEnterprises(); loadBatches(); fetchList(); });
watch(type, () => { loadEnterprises(); loadBatches(); fetchList(); });

function onTabChange() { fetchList(); }

function getEntType(eid) { return enterpriseTypeMap.value[eid] || ""; }

async function loadEnterprises() {
  try {
    const res = await getEnterpriseAll();
    const list = res.data || [];
    list.forEach(e => { enterpriseMap.value[e.id] = e.name; enterpriseTypeMap.value[e.id] = e.enterpriseType; });
    const all = await getEnterpriseAll();
    (all.data || []).forEach(e => {
      if (!enterpriseMap.value[e.id]) enterpriseMap.value[e.id] = e.name;
      if (!enterpriseTypeMap.value[e.id]) enterpriseTypeMap.value[e.id] = e.enterpriseType;
    });
  } catch (e) {}
}

async function loadBatches() {
  try {
    const res = await getBatchPage({ page: 1, limit: 999 });
    (res.data || []).forEach(b => { batchMap.value[b.id] = b.batchNo; });
  } catch (e) {}
}

async function fetchList() {
  loading.value = true;
  try {
    const res = await getSupplyChainPage({ page: 1, limit: 999, enterpriseType: type.value });
    const all = res.data || [];
    if (activeTab.value === "upstream") {
      chainList.value = all.filter(r => {
        const t = enterpriseTypeMap.value[r.downstreamEnterpriseId];
        return type.value === "breeding" ? t === "breeding" : type.value === "slaughter" ? t === "slaughter" : type.value === "wholesale" ? t === "wholesale" : type.value === "retail" ? t === "retail" : true;
      }).filter(r => enterpriseTypeMap.value[r.upstreamEnterpriseId]);
    } else {
      chainList.value = all.filter(r => {
        const t = enterpriseTypeMap.value[r.upstreamEnterpriseId];
        return type.value === "breeding" ? t === "breeding" : type.value === "slaughter" ? t === "slaughter" : type.value === "wholesale" ? t === "wholesale" : type.value === "retail" ? t === "retail" : true;
      }).filter(r => enterpriseTypeMap.value[r.downstreamEnterpriseId]);
    }
  } catch (e) { ElMessage.error("加载失败: " + e.message); }
  finally { loading.value = false; }
}
</script>