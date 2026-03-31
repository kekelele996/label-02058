<template>
  <div class="repair-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="searchParams.keyword" placeholder="搜索工单号/标题" clearable style="width: 200px" 
                @keyup.enter="handleSearch" />
      <el-select v-model="searchParams.typeId" placeholder="报修类型" clearable style="width: 150px">
        <el-option v-for="type in repairTypes" :key="type.id" :label="type.typeName" :value="type.id" />
      </el-select>
      <el-select v-model="searchParams.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="待处理" :value="0" />
        <el-option label="处理中" :value="1" />
        <el-option label="已完成" :value="2" />
        <el-option label="已取消" :value="3" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="$router.push('/repairs/create')" v-if="permissionStore.hasActionPermission('repair:create')">提交报修</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="工单号" width="180" />
        <el-table-column prop="title" label="标题" min-width="150" />
        <el-table-column prop="typeName" label="类型" width="100" />
        <el-table-column prop="location" label="地点" width="150" />
        <el-table-column prop="userName" label="报修人" width="100" v-if="userStore.hasRole('ADMIN', 'REPAIR')" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handlerName" label="处理人" width="100" />
        <el-table-column prop="createTime" label="提交时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
            <el-button link type="primary" @click="handleAssign(row)" 
                       v-if="userStore.hasRole('ADMIN') && row.status === 0">分配</el-button>
            <el-button link type="success" @click="handleComplete(row)" 
                       v-if="row.status === 1 && (userStore.hasRole('ADMIN') || (userStore.hasRole('REPAIR') && row.handlerId === userStore.userInfo.userId))">完成</el-button>
            <el-button link type="warning" @click="handleFeedback(row)" 
                       v-if="row.status === 2 && !row.feedback && row.userId === userStore.userInfo.userId">评价</el-button>
            <el-button link type="danger" @click="handleCancel(row)" 
                       v-if="(row.status === 0 || row.status === 1) && (row.userId === userStore.userInfo.userId || userStore.hasRole('ADMIN') || (row.handlerId === userStore.userInfo.userId && userStore.hasRole('REPAIR')))">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size"
                       :total="pagination.total" :page-sizes="[10, 20, 50]"
                       layout="total, sizes, prev, pager, next" @change="loadData" />
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="报修详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="报修类型">{{ currentOrder.typeName }}</el-descriptions-item>
        <el-descriptions-item label="报修地点">{{ currentOrder.location }}</el-descriptions-item>
        <el-descriptions-item label="报修人">{{ currentOrder.userName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.userPhone }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentOrder.title }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ currentOrder.description || '无' }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentOrder.handlerName || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDate(currentOrder.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="分配时间">{{ formatDate(currentOrder.assignTime) }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ formatDate(currentOrder.completeTime) }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="currentOrder.feedback" class="feedback-section">
        <h4>评价信息</h4>
        <el-rate v-model="currentOrder.feedback.rating" disabled />
        <p>{{ currentOrder.feedback.content || '无评价内容' }}</p>
      </div>
    </el-dialog>

    <!-- 分配对话框 -->
    <el-dialog v-model="assignDialogVisible" title="分配处理人" width="400px">
      <el-form label-width="80px">
        <el-form-item label="处理人">
          <el-select v-model="assignHandlerId" style="width: 100%" placeholder="选择处理人">
            <el-option v-for="user in repairUsers" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssign">确定</el-button>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog v-model="feedbackDialogVisible" title="评价服务" width="400px">
      <el-form label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="feedbackForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="feedbackForm.content" type="textarea" :rows="3" placeholder="请输入评价内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feedbackDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitFeedback">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import { getRepairOrders, getRepairTypes, assignRepairOrder, completeRepairOrder, cancelRepairOrder, submitFeedback as submitFeedbackApi } from '@/api/repair'
import { getUsers } from '@/api/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const permissionStore = usePermissionStore()
const loading = ref(false)
const tableData = ref([])
const repairTypes = ref([])
const repairUsers = ref([])

const searchParams = reactive({
  keyword: '',
  typeId: null,
  status: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailDialogVisible = ref(false)
const currentOrder = ref({})

const assignDialogVisible = ref(false)
const assignOrderId = ref(null)
const assignHandlerId = ref(null)

const feedbackDialogVisible = ref(false)
const feedbackOrderId = ref(null)
const feedbackForm = reactive({
  rating: 5,
  content: ''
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

async function loadData() {
  loading.value = true
  try {
    const res = await getRepairOrders({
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

async function loadRepairTypes() {
  const res = await getRepairTypes()
  repairTypes.value = res.data
}

async function loadRepairUsers() {
  // 只有管理员才能分配工单，所以只有管理员需要加载维修人员列表
  if (userStore.hasRole('ADMIN')) {
    const res = await getUsers({ roleId: 4, size: 100 })
    repairUsers.value = res.data.records
  }
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

function handleReset() {
  searchParams.keyword = ''
  searchParams.typeId = null
  searchParams.status = null
  handleSearch()
}

function handleView(row) {
  currentOrder.value = row
  detailDialogVisible.value = true
}

function handleAssign(row) {
  assignOrderId.value = row.id
  assignHandlerId.value = null
  assignDialogVisible.value = true
}

async function submitAssign() {
  if (!assignHandlerId.value) {
    ElMessage.warning('请选择处理人')
    return
  }
  await assignRepairOrder(assignOrderId.value, assignHandlerId.value)
  ElMessage.success('分配成功')
  assignDialogVisible.value = false
  loadData()
}

async function handleComplete(row) {
  await ElMessageBox.confirm('确定要完成该工单吗？', '提示', { type: 'warning' })
  await completeRepairOrder(row.id)
  ElMessage.success('操作成功')
  loadData()
}

async function handleCancel(row) {
  await ElMessageBox.confirm('确定要取消该工单吗？', '提示', { type: 'warning' })
  await cancelRepairOrder(row.id)
  ElMessage.success('取消成功')
  loadData()
}

function handleFeedback(row) {
  feedbackOrderId.value = row.id
  feedbackForm.rating = 5
  feedbackForm.content = ''
  feedbackDialogVisible.value = true
}

async function submitFeedback() {
  if (!feedbackForm.rating) {
    ElMessage.warning('请选择评分')
    return
  }
  await submitFeedbackApi(feedbackOrderId.value, feedbackForm)
  ElMessage.success('评价成功')
  feedbackDialogVisible.value = false
  loadData()
}

onMounted(() => {
  loadRepairTypes()
  loadRepairUsers()
  loadData()
})
</script>

<style lang="scss" scoped>
.repair-list {
  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
    flex-wrap: wrap;
    align-items: center;
    background: #fff;
    padding: 16px;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  }

  .table-container {
    background: #fff;
    border-radius: 8px;
    padding: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

    :deep(.el-table) {
      width: 100% !important;
    }
  }

  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 16px;
  }
}

.feedback-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #DCE4E2;

  h4 {
    margin: 0 0 12px;
    font-size: 14px;
    color: #2E3634;
  }

  p {
    margin: 8px 0 0;
    color: #757E7B;
  }
}
</style>
