import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useUserStore } from './user'

// 权限配置
const permissionConfig = {
  // 菜单权限
  menus: {
    dashboard: ['ADMIN', 'STUDENT', 'TEACHER', 'REPAIR', 'DORM_ADMIN', 'ASSET_ADMIN'],
    users: ['ADMIN'],
    repairs: ['ADMIN', 'STUDENT', 'TEACHER', 'REPAIR'],
    dorms: ['ADMIN', 'STUDENT', 'TEACHER', 'DORM_ADMIN'],
    assets: ['ADMIN', 'STUDENT', 'TEACHER', 'ASSET_ADMIN'],
    announcements: ['ADMIN', 'STUDENT', 'TEACHER', 'REPAIR', 'DORM_ADMIN', 'ASSET_ADMIN'],
    statistics: ['ADMIN', 'ASSET_ADMIN']
  },
  // 操作权限
  actions: {
    // 用户管理
    'user:create': ['ADMIN'],
    'user:edit': ['ADMIN'],
    'user:delete': ['ADMIN'],
    'user:resetPassword': ['ADMIN'],
    // 报修管理
    'repair:create': ['ADMIN', 'STUDENT', 'TEACHER'],
    'repair:assign': ['ADMIN'],
    'repair:complete': ['ADMIN', 'REPAIR'],
    'repair:cancel': ['ADMIN', 'STUDENT', 'TEACHER'],
    'repair:feedback': ['STUDENT', 'TEACHER'],
    // 宿舍管理
    'dorm:createRoom': ['ADMIN', 'DORM_ADMIN'],
    'dorm:editRoom': ['ADMIN', 'DORM_ADMIN'],
    'dorm:apply': ['STUDENT', 'TEACHER'],
    'dorm:approve': ['ADMIN', 'DORM_ADMIN'],
    // 资产管理
    'asset:create': ['ADMIN', 'ASSET_ADMIN'],
    'asset:edit': ['ADMIN', 'ASSET_ADMIN'],
    'asset:delete': ['ADMIN', 'ASSET_ADMIN'],
    'asset:borrow': ['ADMIN', 'STUDENT', 'TEACHER', 'ASSET_ADMIN'],
    'asset:return': ['ADMIN', 'STUDENT', 'TEACHER', 'ASSET_ADMIN'],
    'asset:maintenance': ['ADMIN', 'ASSET_ADMIN'],
    // 公告管理
    'announcement:create': ['ADMIN'],
    'announcement:edit': ['ADMIN'],
    'announcement:delete': ['ADMIN'],
    'announcement:publish': ['ADMIN']
  }
}

export const usePermissionStore = defineStore('permission', () => {
  const userStore = useUserStore()

  // 检查菜单权限
  function hasMenuPermission(menuKey) {
    const roleCode = userStore.roleCode
    const allowedRoles = permissionConfig.menus[menuKey]
    return allowedRoles ? allowedRoles.includes(roleCode) : false
  }

  // 检查操作权限
  function hasActionPermission(actionKey) {
    const roleCode = userStore.roleCode
    const allowedRoles = permissionConfig.actions[actionKey]
    return allowedRoles ? allowedRoles.includes(roleCode) : false
  }

  // 获取当前用户可访问的菜单
  const accessibleMenus = computed(() => {
    const roleCode = userStore.roleCode
    return Object.entries(permissionConfig.menus)
      .filter(([_, roles]) => roles.includes(roleCode))
      .map(([key]) => key)
  })

  // 批量检查权限
  function hasAnyPermission(actions) {
    return actions.some(action => hasActionPermission(action))
  }

  function hasAllPermissions(actions) {
    return actions.every(action => hasActionPermission(action))
  }

  return {
    hasMenuPermission,
    hasActionPermission,
    hasAnyPermission,
    hasAllPermissions,
    accessibleMenus
  }
})
