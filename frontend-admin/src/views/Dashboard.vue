<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stat-cards" v-if="userStore.isAdmin">
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-title">用户总数</div>
          <div class="stat-value">{{ stats.userCount || 0 }}</div>
        </div>
        <el-icon class="stat-icon"><User /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-title">待处理报修</div>
          <div class="stat-value">{{ stats.repairPending || 0 }}</div>
        </div>
        <el-icon class="stat-icon"><Tools /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-title">宿舍入住率</div>
          <div class="stat-value">{{ occupancyRate }}%</div>
        </div>
        <el-icon class="stat-icon"><House /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-title">可用资产</div>
          <div class="stat-value">{{ stats.assetAvailable || 0 }}</div>
        </div>
        <el-icon class="stat-icon"><Box /></el-icon>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="quick-actions card" v-if="hasAnyQuickAction">
      <h3>快捷操作</h3>
      <div class="action-buttons">
        <el-button type="primary" @click="$router.push('/repairs/create')" v-if="permissionStore.hasActionPermission('repair:create')">
          <el-icon><Plus /></el-icon>提交报修
        </el-button>
        <el-button @click="$router.push('/dorms')" v-if="permissionStore.hasActionPermission('dorm:apply')">
          <el-icon><Document /></el-icon>宿舍管理
        </el-button>
        <el-button @click="$router.push('/assets')" v-if="permissionStore.hasActionPermission('asset:borrow')">
          <el-icon><Box /></el-icon>资产借用
        </el-button>
        <el-button @click="$router.push('/announcements')" v-if="permissionStore.hasMenuPermission('announcements')">
          <el-icon><Bell /></el-icon>查看公告
        </el-button>
      </div>
    </div>

    <!-- 最新公告 -->
    <div class="announcements card">
      <div class="card-header">
        <h3>最新公告</h3>
        <el-button link type="primary" @click="$router.push('/announcements')">查看更多</el-button>
      </div>
      <el-table :data="announcements" style="width: 100%">
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="publishTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewAnnouncement(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 我的报修 -->
    <div class="my-repairs card" v-if="permissionStore.hasMenuPermission('repairs') && !userStore.isAdmin">
      <div class="card-header">
        <h3>我的报修</h3>
        <el-button link type="primary" @click="$router.push('/repairs')">查看更多</el-button>
      </div>
      <el-table :data="myRepairs" style="width: 100%">
        <el-table-column prop="orderNo" label="工单号" width="180" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 公告详情对话框 -->
    <el-dialog v-model="announcementDialogVisible" :title="currentAnnouncement.title" width="600px"
               class="announcement-dialog" :append-to-body="false">
      <div class="announcement-view">
        <div class="announcement-header">
          <div class="announcement-info">
            <el-tag :type="getTypeTag(currentAnnouncement.type)" size="small">
              {{ getTypeText(currentAnnouncement.type) }}
            </el-tag>
            <el-tag v-if="currentAnnouncement.isTop" type="danger" size="small">置顶</el-tag>
          </div>
          <div class="announcement-meta">
            <span class="meta-item">
              <el-icon><User /></el-icon>
              {{ currentAnnouncement.publisherName }}
            </span>
            <span class="meta-item">
              <el-icon><Clock /></el-icon>
              {{ formatDate(currentAnnouncement.publishTime) }}
            </span>
          </div>
        </div>
        <div class="announcement-body">
          <div class="announcement-content" v-html="currentAnnouncement.content"></div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import { getDashboardData } from '@/api/statistics'
import { getAnnouncements } from '@/api/announcement'
import { getRepairOrders } from '@/api/repair'
import { User, Clock } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const userStore = useUserStore()
const permissionStore = usePermissionStore()

const stats = ref({})
const announcements = ref([])
const myRepairs = ref([])
const announcementDialogVisible = ref(false)
const currentAnnouncement = ref({})

const occupancyRate = computed(() => {
  if (!stats.value.dormTotal) return 0
  return Math.round((stats.value.dormOccupied / stats.value.dormTotal) * 100)
})

// 是否有任何快捷操作权限
const hasAnyQuickAction = computed(() => {
  return permissionStore.hasActionPermission('repair:create') ||
         permissionStore.hasActionPermission('dorm:apply') ||
         permissionStore.hasActionPermission('asset:borrow') ||
         permissionStore.hasMenuPermission('announcements')
})

function formatDate(date) {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

function getStatusType(status) {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已取消' }
  return texts[status] || '未知'
}

function getTypeTag(type) {
  const types = { 1: 'primary', 2: 'success', 3: 'info' }
  return types[type] || 'info'
}

function getTypeText(type) {
  const texts = { 1: '通知', 2: '公告', 3: '新闻' }
  return texts[type] || '未知'
}

function viewAnnouncement(row) {
  currentAnnouncement.value = row
  announcementDialogVisible.value = true
}

async function loadData() {
  try {
    if (userStore.isAdmin) {
      const res = await getDashboardData()
      stats.value = res.data
    }

    const announcementRes = await getAnnouncements({ page: 1, size: 5, status: 1 })
    announcements.value = announcementRes.data.records

    // 只有有报修菜单权限且不是管理员的用户才加载报修数据
    if (permissionStore.hasMenuPermission('repairs') && !userStore.isAdmin) {
      const repairRes = await getRepairOrders({ page: 1, size: 5 })
      myRepairs.value = repairRes.data.records
    }
  } catch (error) {
    console.error('加载数据失败', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 24px;
  }

  .stat-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

    .stat-content {
      .stat-title {
        font-size: 14px;
        color: #757E7B;
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 28px;
        font-weight: 600;
        color: #2E3634;
      }
    }

    .stat-icon {
      font-size: 48px;
      color: #7FB8B0;
      opacity: 0.8;
    }
  }

  .card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 24px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

    h3 {
      margin: 0 0 16px;
      font-size: 16px;
      color: #2E3634;
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      h3 {
        margin: 0;
      }
    }
  }

  .quick-actions {
    .action-buttons {
      display: flex;
      gap: 12px;
    }
  }
}

:deep(.announcement-dialog) {
  max-width: 90vw;
  border-radius: 8px;

  .el-dialog__header {
    padding: 16px 24px;
    border-bottom: 1px solid #E9ECEF;
    margin-right: 0;

    .el-dialog__title {
      font-size: 16px;
      font-weight: 600;
      color: #2E3634;
    }
  }

  .el-dialog__body {
    padding: 0;
  }
}

.announcement-view {
  margin: 20px 16px;
  padding: 24px;
  background: #F8F9FA;
  border: 1px solid #E9ECEF;
  border-radius: 8px;

  .announcement-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
    padding-bottom: 16px;
    border-bottom: 1px solid #E9ECEF;

    .announcement-info {
      display: flex;
      gap: 8px;
    }

    .announcement-meta {
      display: flex;
      gap: 20px;
      color: #757E7B;
      font-size: 13px;

      .meta-item {
        display: flex;
        align-items: center;
        gap: 4px;

        .el-icon {
          font-size: 14px;
        }
      }
    }
  }

  .announcement-body {
    min-height: 120px;
    max-height: 400px;
    overflow-y: auto;
    margin-top: 16px;

    .announcement-content {
      line-height: 1.8;
      color: #2E3634;
      white-space: pre-wrap;
      word-break: break-word;
      font-size: 14px;
    }
  }
}
</style>
