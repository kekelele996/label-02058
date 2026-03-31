import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled', menuKey: 'dashboard' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/user/UserList.vue'),
        meta: { title: '用户管理', icon: 'User', menuKey: 'users', roles: ['ADMIN'] }
      },
      {
        path: 'repairs',
        name: 'Repairs',
        component: () => import('@/views/repair/RepairList.vue'),
        meta: { title: '报修服务', icon: 'Tools', menuKey: 'repairs', roles: ['ADMIN', 'STUDENT', 'TEACHER', 'REPAIR'] }
      },
      {
        path: 'repairs/create',
        name: 'RepairCreate',
        component: () => import('@/views/repair/RepairForm.vue'),
        meta: { title: '提交报修', hidden: true, roles: ['ADMIN', 'STUDENT', 'TEACHER'] }
      },
      {
        path: 'dorms',
        name: 'Dorms',
        component: () => import('@/views/dorm/DormList.vue'),
        meta: { title: '宿舍管理', icon: 'House', menuKey: 'dorms', roles: ['ADMIN', 'STUDENT', 'TEACHER', 'DORM_ADMIN'] }
      },
      {
        path: 'dorms/applications',
        name: 'DormApplications',
        component: () => import('@/views/dorm/ApplicationList.vue'),
        meta: { title: '宿舍申请', hidden: true, roles: ['ADMIN', 'STUDENT', 'TEACHER', 'DORM_ADMIN'] }
      },
      {
        path: 'assets',
        name: 'Assets',
        component: () => import('@/views/asset/AssetList.vue'),
        meta: { title: '资产管理', icon: 'Box', menuKey: 'assets', roles: ['ADMIN', 'STUDENT', 'TEACHER', 'ASSET_ADMIN'] }
      },
      {
        path: 'assets/borrows',
        name: 'AssetBorrows',
        component: () => import('@/views/asset/BorrowList.vue'),
        meta: { title: '借用记录', hidden: true, roles: ['ADMIN', 'STUDENT', 'TEACHER', 'ASSET_ADMIN'] }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('@/views/announcement/AnnouncementList.vue'),
        meta: { title: '公告通知', icon: 'Bell', menuKey: 'announcements', roles: ['ADMIN', 'STUDENT', 'TEACHER', 'REPAIR', 'DORM_ADMIN', 'ASSET_ADMIN'] }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/StatisticsView.vue'),
        meta: { title: '数据统计', icon: 'DataAnalysis', menuKey: 'statistics', roles: ['ADMIN', 'ASSET_ADMIN'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  // 先检查并清除过期token（避免在computed中产生副作用）
  userStore.clearIfExpired()
  
  // 检查是否需要认证（默认需要认证，除非明确设置为false）
  const requiresAuth = to.matched.some(record => 
    record.meta.requiresAuth !== false
  )
  
  // 不需要认证的页面（明确设置为false）
  if (to.meta.requiresAuth === false) {
    // 已登录用户访问登录页，重定向到首页
    if (to.path === '/login' && userStore.isLoggedIn) {
      next('/dashboard')
      return
    }
    next()
    return
  }
  
  // 需要认证但未登录（包括token过期的情况）
  if (requiresAuth && !userStore.isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  // 检查是否为有效角色
  if (!userStore.isValidRole) {
    // 未知角色，登出并跳转登录页
    userStore.logout()
    next({ path: '/login', query: { error: 'invalid_role' } })
    return
  }
  
  // 检查角色权限
  if (to.meta.roles && to.meta.roles.length > 0) {
    if (!to.meta.roles.includes(userStore.roleCode)) {
      // 无权限，跳转到首页
      next('/dashboard')
      return
    }
  }
  
  next()
})

export default router
