import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Index.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue')
  },
  {
    path: '/',
    component: () => import('@/views/layout/Index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'enterprise',
        name: 'Enterprise',
        component: () => import('@/views/enterprise/List.vue'),
        meta: { title: '我的企业' }
      },
      {
        path: 'enterprise/list/:type',
        name: 'EnterpriseListByType',
        component: () => import('@/views/enterprise/List.vue'),
        meta: { title: '企业列表' }
      },
      {
        path: 'enterprise/edit/:id',
        name: 'EnterpriseEdit',
        component: () => import('@/views/enterprise/Form.vue'),
        meta: { title: '编辑企业' }
      },
      {
        path: 'enterprise/batch/:type',
        name: 'BatchListByType',
        component: () => import('@/views/enterprise/BatchList.vue'),
        meta: { title: '产品批次管理' }
      },
      {
        path: 'enterprise/supply-chain/:type',
        name: 'SupplyChainListByType',
        component: () => import('@/views/enterprise/SupplyChainList.vue'),
        meta: { title: '上下游关系管理' }
      },
      {
        path: 'enterprise/supply-chain/add/:type',
        name: 'SupplyChainAdd',
        component: () => import('@/views/enterprise/SupplyChainForm.vue'),
        meta: { title: '新增上下游关系' }
      },
      {
        path: 'enterprise/supply-chain/edit/:type/:id',
        name: 'SupplyChainEdit',
        component: () => import('@/views/enterprise/SupplyChainForm.vue'),
        meta: { title: '编辑上下游关系' }
      },
      {
        path: 'enterprise/my/batch',
        name: 'MyBatch',
        component: () => import('@/views/enterprise/MyBatch.vue'),
        meta: { title: '产品批次管理' }
      },
      {
        path: 'enterprise/my/supply-chain',
        name: 'MySupplyChain',
        component: () => import('@/views/enterprise/MySupplyChain.vue'),
        meta: { title: '上下游关系管理' }
      },
      {
        path: 'enterprise/my/supply-chain/add',
        name: 'MySupplyChainAdd',
        component: () => import('@/views/enterprise/SupplyChainForm.vue'),
        meta: { title: '新增上下游关系' }
      },
      {
        path: 'enterprise/my/supply-chain/edit/:id',
        name: 'MySupplyChainEdit',
        component: () => import('@/views/enterprise/SupplyChainForm.vue'),
        meta: { title: '编辑上下游关系' }
      },
      {
        path: 'enterprise/batch-modify/:id',
        name: 'BatchModify',
        component: () => import('@/views/enterprise/BatchModify.vue'),
        meta: { title: '申请修改批次' }
      },
      {
        path: 'workflow/audit/:type',
        name: 'WorkflowAuditByType',
        component: () => import('@/views/workflow/AuditByType.vue'),
        meta: { title: '公司申请审核' }
      },
      {
        path: 'trace/record',
        name: 'TraceRecord',
        component: () => import('@/views/trace/RecordList.vue'),
        meta: { title: '流通记录' }
      },
      {
        path: 'trace/create',
        name: 'TraceCreate',
        component: () => import('@/views/trace/CreateRecord.vue'),
        meta: { title: '新增流通记录' }
      },
      {
        path: 'trace/edit/:id',
        name: 'TraceEdit',
        component: () => import('@/views/trace/EditRecord.vue'),
        meta: { title: '编辑流通信息' }
      },
      {
        path: 'trace/batch-edit/:id',
        name: 'BatchEdit',
        component: () => import('@/views/trace/BatchEdit.vue'),
        meta: { title: '申请修改批次' }
      },
      {
        path: 'trace/chain',
        name: 'TraceChain',
        component: () => import('@/views/trace/ChainQuery.vue'),
        meta: { title: '溯源查询' }
      },
      {
        path: 'trace/code',
        name: 'TraceCode',
        component: () => import('@/views/trace/CodeList.vue'),
        meta: { title: '溯源码管理' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/List.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'workflow/apply',
        name: 'WorkflowApply',
        component: () => import('@/views/workflow/Application.vue'),
        meta: { title: '公司申请' }
      },
      {
        path: 'workflow/my-applications',
        name: 'WorkflowMyApps',
        component: () => import('@/views/workflow/MyApplications.vue'),
        meta: { title: '我的申请' }
      },
      {
        path: 'workflow/progress',
        name: 'WorkflowProgress',
        component: () => import('@/views/workflow/Progress.vue'),
        meta: { title: '申请进度' }
      },
      {
        path: 'workflow/batch-audit/:type',
        name: 'WorkflowBatchAuditByType',
        component: () => import('@/views/workflow/BatchAuditByType.vue'),
        meta: { title: '批次修改申请' }
      },
      {
        path: 'workflow/code-audit/:type',
        name: 'WorkflowCodeAuditByType',
        component: () => import('@/views/workflow/CodeAuditByType.vue'),
        meta: { title: '溯源码修改申请' }
      },
      {
        path: 'workflow/batch-create-audit/:type',
        name: 'WorkflowBatchCreateAuditByType',
        component: () => import('@/views/workflow/BatchCreateAuditByType.vue'),
        meta: { title: '批次新增申请' }
      },
      {
        path: 'workflow/supply-chain-audit/:type',
        name: 'WorkflowSupplyChainAuditByType',
        component: () => import('@/views/workflow/SupplyChainAuditByType.vue'),
        meta: { title: '上下游关系申请' }
      },
      {
        path: 'enterprise/my/supply-chain-apply',
        name: 'SupplyChainApply',
        component: () => import('@/views/enterprise/SupplyChainApply.vue'),
        meta: { title: '提交上下游关系申请' }
      },
      {
        path: 'workflow/pending-audit',
        name: 'WorkflowPendingAudit',
        component: () => import('@/views/workflow/PendingAudit.vue'),
        meta: { title: '待审批' }
      },
      {
        path: 'workflow/pending-super-audit',
        name: 'WorkflowPendingSuperAudit',
        component: () => import('@/views/workflow/PendingFinalAudit.vue'),
        meta: { title: '待终审' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path !== '/login' && to.path !== '/register') {
    const user = sessionStorage.getItem('user')
    if (!user) {
      return next('/login')
    }
    const role = JSON.parse(user).role
    const userPaths = ['/trace/chain', '/workflow/apply', '/workflow/my-applications', '/workflow/progress']
    if (role === 'user' && !userPaths.includes(to.path) && !to.path.startsWith('/trace/chain') && !to.path.startsWith('/workflow') && to.path !== '/dashboard') {
      return next('/trace/chain')
    }
  }
  next()
})

export default router