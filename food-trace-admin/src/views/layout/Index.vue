<template>
  <div class="layout-wrapper">
    <el-container style="height: 100vh">
      <el-header class="layout-header">
        <div class="logo">食品溯源管理系统</div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleUserCommand">
            <span class="user-info">
              <el-avatar :size="28" icon="UserFilled" />
              <span class="username">{{ currentUser?.realName || currentUser?.username }}</span>
              <el-tag v-if="roleLabel" size="small" effect="dark" style="margin-left:4px">{{ roleLabel }}</el-tag>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-container class="main-container">
        <el-aside width="220px" class="layout-aside">
          <el-menu :default-active="activeSideMenu" :router="true" class="side-menu">
           <el-menu-item index="/dashboard"><el-icon><DataAnalysis /></el-icon><span>数据概览</span></el-menu-item>

           <el-sub-menu index="enterprise-group" v-if="isSuperAuditor || isAuditor">
             <template #title><el-icon><OfficeBuilding /></el-icon><span>企业管理</span></template>
              <el-sub-menu index="breeding-mgmt">
                <template #title><span>养殖企业管理</span></template>
                <el-menu-item index="/enterprise/list/breeding"><el-icon><List /></el-icon><span>企业列表</span></el-menu-item>
                <el-menu-item index="/enterprise/batch/breeding"><el-icon><Box /></el-icon><span>产品批次管理</span></el-menu-item>
                <el-menu-item v-if="isSuperAuditor" index="/enterprise/supply-chain/breeding"><el-icon><Connection /></el-icon><span>上下游关系管理</span></el-menu-item>
              </el-sub-menu>
              <el-sub-menu index="slaughter-mgmt">
                <template #title><span>屠宰企业管理</span></template>
                <el-menu-item index="/enterprise/list/slaughter"><el-icon><List /></el-icon><span>企业列表</span></el-menu-item>
                <el-menu-item index="/enterprise/batch/slaughter"><el-icon><Box /></el-icon><span>产品批次管理</span></el-menu-item>
                <el-menu-item v-if="isSuperAuditor" index="/enterprise/supply-chain/slaughter"><el-icon><Connection /></el-icon><span>上下游关系管理</span></el-menu-item>
              </el-sub-menu>
              <el-sub-menu index="retail-mgmt">
                <template #title><span>零售企业管理</span></template>
                <el-menu-item index="/enterprise/list/retail"><el-icon><List /></el-icon><span>企业列表</span></el-menu-item>
                <el-menu-item index="/enterprise/batch/retail"><el-icon><Box /></el-icon><span>产品批次管理</span></el-menu-item>
                <el-menu-item v-if="isSuperAuditor" index="/enterprise/supply-chain/retail"><el-icon><Connection /></el-icon><span>上下游关系管理</span></el-menu-item>
              </el-sub-menu>
              <el-sub-menu index="wholesale-mgmt">
                <template #title><span>批发企业管理</span></template>
                <el-menu-item index="/enterprise/list/wholesale"><el-icon><List /></el-icon><span>企业列表</span></el-menu-item>
                <el-menu-item index="/enterprise/batch/wholesale"><el-icon><Box /></el-icon><span>产品批次管理</span></el-menu-item>
                <el-menu-item v-if="isSuperAuditor" index="/enterprise/supply-chain/wholesale"><el-icon><Connection /></el-icon><span>上下游关系管理</span></el-menu-item>
              </el-sub-menu>
            </el-sub-menu>

            <el-sub-menu index="my-enterprise" v-if="isEnterprise">
              <template #title><el-icon><List /></el-icon><span>我的企业</span></template>
              <el-menu-item index="/enterprise"><el-icon><InfoFilled /></el-icon><span>企业信息</span></el-menu-item>
              <el-menu-item index="/enterprise/my/batch"><el-icon><Box /></el-icon><span>产品批次管理</span></el-menu-item>
              <el-menu-item index="/enterprise/my/supply-chain"><el-icon><Connection /></el-icon><span>上下游关系管理</span></el-menu-item>
              <el-menu-item index="/enterprise/my/supply-chain-apply"><el-icon><Plus /></el-icon><span>提交上下游关系申请</span></el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="trace-group" v-if="isSuperAuditor || isAuditor || isEnterprise">
              <template #title><el-icon><Search /></el-icon><span>溯源管理</span></template>
              <el-menu-item index="/trace/record"><el-icon><Document /></el-icon><span>流通记录</span></el-menu-item>
              <el-menu-item index="/trace/create"><el-icon><Edit /></el-icon><span>新增流通记录</span></el-menu-item>
              <el-menu-item v-if="isSuperAuditor" index="/trace/code"><el-icon><Ticket /></el-icon><span>溯源码管理</span></el-menu-item>
            </el-sub-menu>

            <el-menu-item v-if="isUser" index="/trace/chain"><el-icon><Search /></el-icon><span>溯源查询</span></el-menu-item>

            <el-sub-menu index="workflow-group" v-if="isEnterprise || isUser">
              <template #title><el-icon><Finished /></el-icon><span>工作流管理</span></template>
              <el-menu-item index="/workflow/apply"><el-icon><Edit /></el-icon><span>公司申请</span></el-menu-item>
              <el-menu-item index="/workflow/my-applications"><el-icon><List /></el-icon><span>由我发起的申请</span></el-menu-item>
              <el-menu-item index="/workflow/progress"><el-icon><TrendCharts /></el-icon><span>申请进度</span></el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="workflow-audit-group" v-if="isAuditor">
              <template #title><el-icon><Finished /></el-icon><span>工作流管理</span></template>
              <el-menu-item index="/workflow/pending-audit"><el-icon><Clock /></el-icon><span>待审批申请</span></el-menu-item>
              <el-sub-menu index="audit-breeding-group">
                <template #title><span>养殖企业管理</span></template>
                <el-menu-item index="/workflow/audit/breeding"><span>公司申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-audit/breeding"><span>批次修改申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-create-audit/breeding"><span>批次新增申请</span></el-menu-item>
                <el-menu-item index="/workflow/supply-chain-audit/breeding"><span>上下游关系申请</span></el-menu-item>
              </el-sub-menu>              <el-sub-menu index="audit-slaughter-group">
                <template #title><span>屠宰企业管理</span></template>
                <el-menu-item index="/workflow/audit/slaughter"><span>公司申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-audit/slaughter"><span>批次修改申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-create-audit/slaughter"><span>批次新增申请</span></el-menu-item>
                <el-menu-item index="/workflow/supply-chain-audit/slaughter"><span>上下游关系申请</span></el-menu-item>
              </el-sub-menu>              <el-sub-menu index="audit-retail-group">
                <template #title><span>零售企业管理</span></template>
                <el-menu-item index="/workflow/audit/retail"><span>公司申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-audit/retail"><span>批次修改申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-create-audit/retail"><span>批次新增申请</span></el-menu-item>
                <el-menu-item index="/workflow/supply-chain-audit/retail"><span>上下游关系申请</span></el-menu-item>
              </el-sub-menu>              <el-sub-menu index="audit-wholesale-group">
                <template #title><span>批发企业管理</span></template>
                <el-menu-item index="/workflow/audit/wholesale"><span>公司申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-audit/wholesale"><span>批次修改申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-create-audit/wholesale"><span>批次新增申请</span></el-menu-item>
                <el-menu-item index="/workflow/supply-chain-audit/wholesale"><span>上下游关系申请</span></el-menu-item>
              </el-sub-menu>            </el-sub-menu>
            <el-sub-menu index="workflow-super-group" v-if="isSuperAuditor">
              <template #title><el-icon><Finished /></el-icon><span>工作流管理</span></template>
              <el-menu-item index="/workflow/pending-super-audit"><el-icon><Clock /></el-icon><span>待终审申请</span></el-menu-item>
              <el-sub-menu index="super-breeding-group">
                <template #title><span>养殖企业管理</span></template>
                <el-menu-item index="/workflow/audit/breeding"><span>公司申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-audit/breeding"><span>批次修改申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-create-audit/breeding"><span>批次新增申请</span></el-menu-item>
                <el-menu-item index="/workflow/supply-chain-audit/breeding"><span>上下游关系申请</span></el-menu-item>
              </el-sub-menu>              <el-sub-menu index="super-slaughter-group">
                <template #title><span>屠宰企业管理</span></template>
                <el-menu-item index="/workflow/audit/slaughter"><span>公司申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-audit/slaughter"><span>批次修改申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-create-audit/slaughter"><span>批次新增申请</span></el-menu-item>
                <el-menu-item index="/workflow/supply-chain-audit/slaughter"><span>上下游关系申请</span></el-menu-item>
              </el-sub-menu>              <el-sub-menu index="super-retail-group">
                <template #title><span>零售企业管理</span></template>
                <el-menu-item index="/workflow/audit/retail"><span>公司申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-audit/retail"><span>批次修改申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-create-audit/retail"><span>批次新增申请</span></el-menu-item>
                <el-menu-item index="/workflow/supply-chain-audit/retail"><span>上下游关系申请</span></el-menu-item>
              </el-sub-menu>              <el-sub-menu index="super-wholesale-group">
                <template #title><span>批发企业管理</span></template>
                <el-menu-item index="/workflow/audit/wholesale"><span>公司申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-audit/wholesale"><span>批次修改申请</span></el-menu-item>
                <el-menu-item index="/workflow/batch-create-audit/wholesale"><span>批次新增申请</span></el-menu-item>
                <el-menu-item index="/workflow/supply-chain-audit/wholesale"><span>上下游关系申请</span></el-menu-item>
              </el-sub-menu>            </el-sub-menu>

            <el-menu-item v-if="isSuperAuditor" index="/user"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
          </el-menu>
        </el-aside>
        <el-main class="layout-main"><router-view /></el-main>
      </el-container>
    </el-container>
  </div>
</template>

    <script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const currentUser = computed(() => {
  const u = sessionStorage.getItem('user')
  return u ? JSON.parse(u) : null
})
const isSuperAuditor = computed(() => currentUser.value?.role === 'super_auditor')
const isAuditor = computed(() => currentUser.value?.role === 'auditor')
const isEnterprise = computed(() => currentUser.value?.role === 'enterprise')
 const isUser = computed(() => currentUser.value?.role === 'user')
 
 const roleLabels = { super_auditor: '高级管理员', auditor: '审核员', enterprise: '企业用户', user: '普通用户' }
const roleLabel = computed(() => roleLabels[currentUser.value?.role] || '')

const activeSideMenu = ref(route.path)

function handleUserCommand(command) {
  if (command === 'logout') {
    sessionStorage.removeItem('user')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout-wrapper { height: 100vh; display: flex; flex-direction: column; }
.layout-header { display: flex; align-items: center; justify-content: space-between; background: #001529; color: #fff; padding: 0 20px; height: 56px; }
.logo { font-size: 18px; font-weight: bold; letter-spacing: 1px; white-space: nowrap; }
.header-right { display: flex; align-items: center; }
.user-info { display: flex; align-items: center; gap: 6px; cursor: pointer; color: rgba(255,255,255,0.85); font-size: 14px; }
.username { max-width: 120px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.main-container { flex: 1; overflow: hidden; }
.layout-aside { background: #fff; border-right: 1px solid #e8e8e8; overflow-y: auto; }
.side-menu { border-right: none; }
.layout-main { background: #f0f2f5; padding: 20px; overflow-y: auto; }
</style>