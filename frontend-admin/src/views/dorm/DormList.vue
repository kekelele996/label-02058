<template>
  <div class="dorm-list">
    <!-- 我的住宿信息 -->
    <div class="my-dorm card" v-if="myDormInfo && !hasPendingCheckout">
      <h3>我的住宿信息</h3>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="宿舍楼">{{ myDormInfo.buildingName }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ myDormInfo.roomNo }}</el-descriptions-item>
        <el-descriptions-item label="楼层">{{ myDormInfo.floor }}层</el-descriptions-item>
        <el-descriptions-item label="容纳人数">{{ myDormInfo.capacity }}人</el-descriptions-item>
        <el-descriptions-item label="当前人数">{{ myDormInfo.currentCount }}人</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="myDormInfo.status === 1 ? 'success' : 'danger'">
            {{ myDormInfo.status === 1 ? '正常' : '不可用' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <div class="actions" style="margin-top: 16px">
        <el-button type="primary" @click="handleApply(1)">申请调宿</el-button>
        <el-button type="warning" @click="handleApply(2)">申请退宿</el-button>
        <el-button @click="$router.push('/dorms/applications')">我的申请</el-button>
      </div>
    </div>
    <!-- 待审批退宿申请提示 -->
    <div class="my-dorm card" v-else-if="hasPendingCheckout">
      <h3>我的住宿信息</h3>
      <el-alert type="warning" :closable="false" show-icon style="margin-bottom: 16px">
        <template #title>
          您有一个退宿申请正在审批中，审批通过后将自动退宿
        </template>
      </el-alert>
      <div class="actions">
        <el-button @click="$router.push('/dorms/applications')">查看申请进度</el-button>
      </div>
    </div>
    <div class="my-dorm card" v-else-if="!userStore.hasRole('ADMIN', 'DORM_ADMIN')">
      <h3>我的住宿信息</h3>
      <el-empty description="暂无住宿信息">
        <el-button type="primary" @click="handleApplyCheckIn">申请入住</el-button>
      </el-empty>
      <div class="actions" style="margin-top: 16px">
        <el-button @click="$router.push('/dorms/applications')">我的申请</el-button>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar" v-if="userStore.hasRole('ADMIN', 'DORM_ADMIN')">
      <el-select v-model="searchParams.buildingId" placeholder="选择楼栋" clearable style="width: 150px">
        <el-option v-for="b in buildings" :key="b.id" :label="b.buildingName" :value="b.id" />
      </el-select>
      <el-input v-model="searchParams.keyword" placeholder="搜索房间号" clearable style="width: 150px" 
                @keyup.enter="handleSearch" />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handleAddRoom">新增房间</el-button>
      <el-button @click="$router.push('/dorms/applications')">申请管理</el-button>
    </div>

    <!-- 房间列表 -->
    <div class="table-container" v-if="userStore.hasRole('ADMIN', 'DORM_ADMIN')">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="buildingName" label="楼栋" min-width="130" />
        <el-table-column prop="roomNo" label="房间号" min-width="110" />
        <el-table-column prop="floor" label="楼层" min-width="80" />
        <el-table-column prop="capacity" label="容纳人数" min-width="100" />
        <el-table-column prop="currentCount" label="当前人数" min-width="100" />
        <el-table-column label="入住率" min-width="150">
          <template #default="{ row }">
            <el-progress :percentage="Math.round(row.currentCount / row.capacity * 100)" :stroke-width="10" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '可用' : '不可用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEditRoom(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size"
                       :total="pagination.total" :page-sizes="[10, 20, 50]"
                       layout="total, sizes, prev, pager, next" @change="loadData" />
      </div>
    </div>

    <!-- 新增/编辑房间对话框 -->
    <el-dialog v-model="roomDialogVisible" :title="isEditRoom ? '编辑房间' : '新增房间'" width="450px">
      <el-form ref="roomFormRef" :model="roomForm" :rules="roomRules" label-width="80px">
        <el-form-item label="楼栋" prop="buildingId">
          <el-select v-model="roomForm.buildingId" style="width: 100%">
            <el-option v-for="b in buildings" :key="b.id" :label="b.buildingName" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号" prop="roomNo">
          <el-input v-model="roomForm.roomNo" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="roomForm.floor" :min="1" :max="30" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="roomForm.capacity" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roomForm.status">
            <el-radio :value="1">可用</el-radio>
            <el-radio :value="0">不可用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roomDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoom">确定</el-button>
      </template>
    </el-dialog>

    <!-- 申请对话框 -->
    <el-dialog v-model="applyDialogVisible" :title="getApplyTitle()" width="450px">
      <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-width="100px">
        <el-form-item label="目标房间" prop="toRoomId" v-if="applyType === 0 || applyType === 1">
          <el-select v-model="applyForm.toRoomId" style="width: 100%" placeholder="选择目标房间">
            <el-option v-for="room in availableRooms" :key="room.id" 
                       :label="room.fullRoomNo + ' (剩余' + (room.capacity - room.currentCount) + '床位)'" 
                       :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请原因" prop="reason">
          <el-input v-model="applyForm.reason" type="textarea" :rows="3" placeholder="请说明申请原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApply">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getBuildings, getRooms, createRoom, updateRoom, getAvailableRooms, createApplication, getMyDormInfo, getApplications } from '@/api/dorm'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const buildings = ref([])
const availableRooms = ref([])
const myDormInfo = ref(null)
const pendingCheckoutApplication = ref(null)

// 是否有待审批的退宿申请
const hasPendingCheckout = computed(() => {
  return pendingCheckoutApplication.value !== null
})

const searchParams = reactive({
  buildingId: null,
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 房间表单
const roomDialogVisible = ref(false)
const isEditRoom = ref(false)
const roomFormRef = ref()
const roomForm = reactive({
  id: null,
  buildingId: null,
  roomNo: '',
  floor: 1,
  capacity: 4,
  status: 1
})
const roomRules = {
  buildingId: [{ required: true, message: '请选择楼栋', trigger: 'change' }],
  roomNo: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }]
}

// 申请表单
const applyDialogVisible = ref(false)
const applyType = ref(1)
const applyFormRef = ref()
const applyForm = reactive({
  toRoomId: null,
  reason: ''
})
const applyRules = {
  toRoomId: [{ required: true, message: '请选择目标房间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入申请原因', trigger: 'blur' }]
}

async function loadData() {
  if (!userStore.hasRole('ADMIN', 'DORM_ADMIN')) return
  loading.value = true
  try {
    const res = await getRooms({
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

async function loadBuildings() {
  const res = await getBuildings()
  buildings.value = res.data
}

async function loadMyDormInfo() {
  try {
    const res = await getMyDormInfo()
    myDormInfo.value = res.data
    // 检查是否有待审批的退宿申请
    if (res.data) {
      await checkPendingCheckout()
    } else {
      pendingCheckoutApplication.value = null
    }
  } catch (e) {
    myDormInfo.value = null
    pendingCheckoutApplication.value = null
  }
}

async function checkPendingCheckout() {
  try {
    const res = await getApplications({ page: 1, size: 1, type: 2, status: 0 })
    if (res.data.records && res.data.records.length > 0) {
      pendingCheckoutApplication.value = res.data.records[0]
    } else {
      pendingCheckoutApplication.value = null
    }
  } catch (e) {
    pendingCheckoutApplication.value = null
  }
}

async function loadAvailableRooms() {
  const res = await getAvailableRooms()
  availableRooms.value = res.data
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

function handleReset() {
  searchParams.buildingId = null
  searchParams.keyword = ''
  handleSearch()
}

function handleAddRoom() {
  isEditRoom.value = false
  Object.assign(roomForm, {
    id: null,
    buildingId: null,
    roomNo: '',
    floor: 1,
    capacity: 4,
    status: 1
  })
  roomDialogVisible.value = true
}

function handleEditRoom(row) {
  isEditRoom.value = true
  Object.assign(roomForm, {
    id: row.id,
    buildingId: row.buildingId,
    roomNo: row.roomNo,
    floor: row.floor,
    capacity: row.capacity,
    status: row.status
  })
  roomDialogVisible.value = true
}

async function submitRoom() {
  const valid = await roomFormRef.value.validate().catch(() => false)
  if (!valid) return

  if (isEditRoom.value) {
    await updateRoom(roomForm.id, roomForm)
  } else {
    await createRoom(roomForm)
  }
  ElMessage.success(isEditRoom.value ? '更新成功' : '创建成功')
  roomDialogVisible.value = false
  loadData()
}

async function handleApply(type) {
  applyType.value = type
  applyForm.toRoomId = null
  applyForm.reason = ''
  if (type === 0 || type === 1) {
    await loadAvailableRooms()
    // 调宿时过滤掉当前房间
    if (type === 1 && myDormInfo.value) {
      availableRooms.value = availableRooms.value.filter(room => room.id !== myDormInfo.value.id)
    }
  }
  applyDialogVisible.value = true
}

// 申请入住
async function handleApplyCheckIn() {
  await handleApply(0)
}

// 获取申请对话框标题
function getApplyTitle() {
  const titles = { 0: '申请入住', 1: '申请调宿', 2: '申请退宿' }
  return titles[applyType.value] || '申请'
}

async function submitApply() {
  const valid = await applyFormRef.value.validate().catch(() => false)
  if (!valid) return

  await createApplication({
    type: applyType.value,
    toRoomId: (applyType.value === 0 || applyType.value === 1) ? applyForm.toRoomId : null,
    reason: applyForm.reason
  })
  ElMessage.success('申请提交成功')
  applyDialogVisible.value = false
  // 刷新住宿信息
  await loadMyDormInfo()
}

onMounted(() => {
  loadBuildings()
  loadMyDormInfo()
  loadData()
})
</script>

<style lang="scss" scoped>
.dorm-list {
  .my-dorm {
    margin-bottom: 24px;

    h3 {
      margin: 0 0 16px;
      font-size: 16px;
      color: #2E3634;
    }
  }

  .card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  }

  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
    flex-wrap: nowrap;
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
</style>
