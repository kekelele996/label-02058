import { usePermissionStore } from '@/stores/permission'

export const permission = {
  mounted(el, binding) {
    const permissionStore = usePermissionStore()
    const { value } = binding
    
    if (value && typeof value === 'string') {
      // 单个权限检查
      if (!permissionStore.hasActionPermission(value)) {
        el.parentNode?.removeChild(el)
      }
    } else if (Array.isArray(value)) {
      // 多个权限检查（满足任一即可）
      if (!permissionStore.hasAnyPermission(value)) {
        el.parentNode?.removeChild(el)
      }
    }
  }
}

export default {
  install(app) {
    app.directive('permission', permission)
  }
}
