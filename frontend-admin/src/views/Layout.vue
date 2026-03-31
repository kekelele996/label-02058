<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="logo">
        <span class="logo-icon">后</span>
        <span class="logo-text">后勤服务</span>
      </div>
      <el-menu :default-active="activeMenu" router class="sidebar-menu" background-color="#2E3634"
               text-color="#A0B0AD" active-text-color="#7FB8B0">
        <template v-for="item in filteredMenuItems" :key="item.path">
          <el-menu-item v-if="!item.hidden" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </aside>
    
    <main class="main-content">
      <header class="header">
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRoute.meta.title !== '首页'">
              {{ currentRoute.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag size="small" type="info" class="role-tag">{{ getRoleName(userStore.roleCode) }}</el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" class="avatar">{{ userStore.userInfo.realName?.charAt(0) || 'U' }}</el-avatar>
              <span class="username">{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <div class="page-wrapper">
        <router-view />
      </div>
    </main>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="80px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import { changePassword } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const permissionStore = usePermissionStore()

const activeMenu = computed(() => '/' + route.path.split('/')[1])
const currentRoute = computed(() => route)

const menuItems = [
  { path: '/dashboard', title: '首页', icon: 'HomeFilled', menuKey: 'dashboard' },
  { path: '/users', title: '用户管理', icon: 'User', menuKey: 'users' },
  { path: '/repairs', title: '报修服务', icon: 'Tools', menuKey: 'repairs' },
  { path: '/dorms', title: '宿舍管理', icon: 'House', menuKey: 'dorms' },
  { path: '/assets', title: '资产管理', icon: 'Box', menuKey: 'assets' },
  { path: '/announcements', title: '公告通知', icon: 'Bell', menuKey: 'announcements' },
  { path: '/statistics', title: '数据统计', icon: 'DataAnalysis', menuKey: 'statistics' }
]

// 根据权限过滤菜单
const filteredMenuItems = computed(() => {
  return menuItems.filter(item => permissionStore.hasMenuPermission(item.menuKey))
})

// 角色名称映射
function getRoleName(roleCode) {
  const roleNames = {
    'ADMIN': '系统管理员',
    'STUDENT': '学生',
    'TEACHER': '教职工',
    'REPAIR': '维修人员',
    'DORM_ADMIN': '宿舍管理员',
    'ASSET_ADMIN': '资产管理员'
  }
  return roleNames[roleCode] || roleCode
}

// 修改密码
const passwordDialogVisible = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref()
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

async function handleChangePassword() {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return

  passwordLoading.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    passwordDialogVisible.value = false
    userStore.logout()
    router.push('/login')
  } catch (error) {
    // 错误已处理
  } finally {
    passwordLoading.value = false
  }
}

function handleCommand(command) {
  if (command === 'password') {
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordDialogVisible.value = true
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}
</script>

<style lang="scss" scoped>
.layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 200px;
  background: #2E3634;
  flex-shrink: 0;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    padding: 0 20px;
    
    .logo-icon {
      width: 32px;
      height: 32px;
      background: #7FB8B0;
      border-radius: 6px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 16px;
      font-weight: 600;
    }
    
    .logo-text {
      margin-left: 10px;
      color: #fff;
      font-size: 16px;
      font-weight: 500;
    }
  }
  
  .sidebar-menu {
    border-right: none;
    
    .el-menu-item {
      height: 48px;
      line-height: 48px;
      
      &.is-active {
        background: rgba(127, 184, 176, 0.15);
      }
      
      &:hover {
        background: rgba(127, 184, 176, 0.1);
      }
    }
  }
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  flex-shrink: 0;
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
  }
  
  .role-tag {
    font-size: 12px;
  }
  
  .user-info {
    display: flex;
    align-items: center;
    cursor: pointer;
    
    .avatar {
      background: #7FB8B0;
    }
    
    .username {
      margin: 0 8px;
      color: #2E3634;
    }
  }
}

.page-wrapper {
  flex: 1;
  overflow: auto;
  padding: 24px;
  background: #F2F7F6;
}
</style>
