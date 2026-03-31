<template>
  <div class="application-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="searchParams.type" placeholder="申请类型" clearable style="width: 120px">
        <el-option label="入住" :value="0" />
        <el-option label="调宿" :value="1" />
        <el-option label="退宿" :value="2" />
      </el-select>
      <el-select v-model="searchParams.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="待审批" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button @click="$router.push('/dorms')">返回</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="applicationNo" label="申请编号" min-width="180" />
        <el-table-column prop="userName" label="申请人" min-width="100" v-if="userStore.hasRole('ADMIN', 'DORM_ADMIN')" />
        <el-table-column prop="type" label="类型" min-width="80">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fromRoomInfo" label="原房间" min-width="120" />
        <el-table-column prop="toRoomInfo" label="目标房间" min-width="120" />
        <el-table-column prop="reason" label="申请原因" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0 && userStore.hasRole('ADMIN', 'DORM_ADMIN')">
              <el-button link type="success" @click="handleApprove(row, true)">通过</el-button>
              <el-button link type="danger" @click="handleApprove(row, false)">拒绝</el-button>
            </template>
            <template v-else-if="row.status !== 0">
              <el-button link type="primary" @click="handleViewResult(row)">查看结果</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size"
                       :total="pagination.total" :page-sizes="[10, 20, 50]"
                       layout="total, sizes, prev, pager, next" @change="loadData" />
      </div>
    </div>

    <!-- 审批对话框 -->
    <el-dialog v-model="approveDialogVisible" :title="approveAction ? '通过申请' : '拒绝申请'" width="400px">
      <el-form ref="approveFormRef" :model="approveForm" :rules="approveRules" label-width="80px">
        <el-form-item :label="approveAction ? '备注' : '拒绝理由'" :prop="approveAction ? '' : 'remark'">
          <el-input v-model="approveForm.remark" type="textarea" :rows="3" 
                    :placeholder="approveAction ? '请输入审批备注（选填）' : '请输入拒绝理由（必填）'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button :type="approveAction ? 'success' : 'danger'" @click="submitApprove">
          {{ approveAction ? '通过' : '拒绝' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 查看审批结果对话框 -->
    <el-dialog v-model="resultDialogVisible" title="审批结果" width="500px" class="result-dialog">
      <div class="result-content" v-if="currentApplication">
        <div class="result-header" :class="currentApplication.status === 1 ? 'approved' : 'rejected'">
          <el-icon class="result-icon" :size="48">
            <CircleCheckFilled v-if="currentApplication.status === 1" />
            <CircleCloseFilled v-else />
          </el-icon>
          <div class="result-status">
            {{ currentApplication.status === 1 ? '申请已通过' : '申请已拒绝' }}
          </div>
        </div>
        <el-descriptions :column="1" border class="result-details">
          <el-descriptions-item label="申请编号">{{ currentApplication.applicationNo }}</el-descriptions-item>
          <el-descriptions-item label="申请类型">
            <el-tag :type="getTypeTagType(currentApplication.type)" size="small">
              {{ getTypeText(currentApplication.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="原房间">{{ currentApplication.fromRoomInfo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="目标房间" v-if="currentApplication.type === 0 || currentApplication.type === 1">
            {{ currentApplication.toRoomInfo || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="申请原因">{{ currentApplication.reason }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ formatDate(currentApplication.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="审批人">{{ currentApplication.handlerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批时间">{{ formatDate(currentApplication.handleTime) }}</el-descriptions-item>
          <el-descriptions-item :label="currentApplication.status === 1 ? '审批备注' : '拒绝理由'">
            <div class="remark-content" :class="currentApplication.status === 2 ? 'rejected-remark' : ''">
              {{ currentApplication.handleRemark || '无' }}
            </div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button type="primary" @click="resultDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getApplications, approveApplication } from '@/api/dorm'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])

const searchParams = reactive({
  type: null,
  status: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const approveDialogVisible = ref(false)
const approveFormRef = ref()
const approveId = ref(null)
const approveAction = ref(true)
const approveForm = reactive({
  remark: ''
})
const approveRules = {
  remark: [{ required: true, message: '请输入拒绝理由', trigger: 'blur' }]
}

// 查看结果
const resultDialogVisible = ref(false)
const currentApplication = ref(null)

function formatDate(date) {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

function getStatusType(status) {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '待审批', 1: '已通过', 2: '已拒绝' }
  return texts[status] || '未知'
}

function getTypeTagType(type) {
  const types = { 0: 'success', 1: 'primary', 2: 'warning' }
  return types[type] || 'info'
}

function getTypeText(type) {
  const texts = { 0: '入住', 1: '调宿', 2: '退宿' }
  return texts[type] || '未知'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getApplications({
      page: pagination.page,
      size: pagination.size,
      ...searchParams
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

function handleReset() {
  searchParams.type = null
  searchParams.status = null
  handleSearch()
}

function handleApprove(row, action) {
  approveId.value = row.id
  approveAction.value = action
  approveForm.remark = ''
  approveDialogVisible.value = true
}

async function submitApprove() {
  // 拒绝时需要验证表单
  if (!approveAction.value) {
    const valid = await approveFormRef.value.validate().catch(() => false)
    if (!valid) return
  }
  
  await approveApplication(approveId.value, approveAction.value, approveForm.remark)
  ElMessage.success(approveAction.value ? '审批通过' : '已拒绝')
  approveDialogVisible.value = false
  loadData()
}

function handleViewResult(row) {
  currentApplication.value = row
  resultDialogVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.text-secondary {
  color: #757E7B;
  font-size: 12px;
}

.result-dialog {
  :deep(.el-dialog__body) {
    padding: 0;
  }
}

.result-content {
  .result-header {
    padding: 32px 24px;
    text-align: center;
    
    &.approved {
      background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
      
      .result-icon {
        color: #67c23a;
      }
      
      .result-status {
        color: #67c23a;
      }
    }
    
    &.rejected {
      background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
      
      .result-icon {
        color: #f56c6c;
      }
      
      .result-status {
        color: #f56c6c;
      }
    }
    
    .result-icon {
      margin-bottom: 12px;
    }
    
    .result-status {
      font-size: 20px;
      font-weight: 600;
    }
  }
  
  .result-details {
    margin: 20px;
    
    :deep(.el-descriptions__label) {
      width: 100px;
      font-weight: 500;
    }
  }
  
  .remark-content {
    line-height: 1.6;
    color: #606266;
    
    &.rejected-remark {
      color: #f56c6c;
      font-weight: 500;
    }
  }
}
</style>
