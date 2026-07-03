import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { getToken } from '@/utils/storage'
import { useAuthStore } from '@/stores/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '工作台' },
      },
      {
        path: 'system/users',
        name: 'SystemUserList',
        component: () => import('@/views/system/user/UserList.vue'),
        meta: { title: '用户管理' },
      },
      {
        path: 'system/roles',
        name: 'SystemRoleList',
        component: () => import('@/views/system/role/RoleList.vue'),
        meta: { title: '角色管理' },
      },
      {
        path: 'system/permissions',
        name: 'SystemPermissionList',
        component: () => import('@/views/system/permission/PermissionList.vue'),
        meta: { title: '权限管理' },
      },
      {
        path: 'system/login-logs',
        name: 'SystemLoginLogList',
        component: () => import('@/views/system/login-log/LoginLogList.vue'),
        meta: { title: '登录日志' },
      },
      {
        path: 'system/operation-logs',
        name: 'SystemOperationLogList',
        component: () => import('@/views/system/operation-log/OperationLogList.vue'),
        meta: { title: '操作日志' },
      },
      {
        path: 'farm/bases',
        name: 'FarmBaseList',
        component: () => import('@/views/farm/base/FarmBaseList.vue'),
        meta: { title: '农场基地管理' },
      },
      {
        path: 'farm/greenhouses',
        name: 'GreenhouseList',
        component: () => import('@/views/farm/greenhouse/GreenhouseList.vue'),
        meta: { title: '温室管理' },
      },
      {
        path: 'farm/plots',
        name: 'PlotList',
        component: () => import('@/views/farm/plot/PlotList.vue'),
        meta: { title: '地块管理' },
      },
      {
        path: 'farm/crop-batches',
        name: 'CropBatchList',
        component: () => import('@/views/farm/crop-batch/CropBatchList.vue'),
        meta: { title: '作物批次管理' },
      },
      {
        path: 'diagnosis/diseases',
        name: 'DiseaseCategoryList',
        component: () => import('@/views/diagnosis/disease/DiseaseCategoryList.vue'),
        meta: { title: '病害类别管理' },
      },
      {
        path: 'diagnosis/upload',
        name: 'DiagnosisUpload',
        component: () => import('@/views/diagnosis/upload/DiagnosisUpload.vue'),
        meta: { title: '图片上传诊断' },
      },
      {
        path: 'diagnosis/records',
        name: 'DiagnosisRecordList',
        component: () => import('@/views/diagnosis/record/DiagnosisRecordList.vue'),
        meta: { title: '诊断记录管理' },
      },
      {
        path: 'diagnosis/reviews',
        name: 'DiagnosisReviewList',
        component: () => import('@/views/diagnosis/review/DiagnosisReviewList.vue'),
        meta: { title: '专家审核管理' },
      },
      {
        path: 'workorders/orders',
        name: 'WorkOrderList',
        component: () => import('@/views/workorder/order/WorkOrderList.vue'),
        meta: { title: '农事工单管理' },
      },
      {
        path: 'knowledge/articles',
        name: 'KnowledgeArticleList',
        component: () => import('@/views/knowledge/article/KnowledgeArticleList.vue'),
        meta: { title: '病害知识库' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/NotFound.vue'),
    meta: { title: '页面不存在', public: true },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, _from, next) => {
  document.title = `${to.meta.title || '页面'} - ${import.meta.env.VITE_APP_TITLE}`

  if (to.meta.public) {
    if (to.path === '/login' && getToken()) {
      next('/dashboard')
      return
    }
    next()
    return
  }

  const token = getToken()
  if (!token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  const authStore = useAuthStore()
  if (!authStore.userInfo) {
    try {
      await authStore.fetchProfile()
    } catch {
      authStore.resetAuth()
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }
  }

  next()
})

export default router
