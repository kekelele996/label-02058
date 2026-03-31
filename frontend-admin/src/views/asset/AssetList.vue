<template>
  <div class="asset-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="searchParams.keyword" placeholder="搜索资产编码/名称" clearable style="width: 200px" 
                @keyup.enter="handleSearch" />
      <el-select v-model="searchParams.categoryId" placeholder="资产分类" clearable style="width: 150px">
        <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
      </el-select>
      <el-select v-model="searchParams.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="报废" :value="0" />
        <el-option label="闲置" :value="1" />
        <el-option label="在用" :value="2" />
        <el-option label="借出" :value="3" />
        <el-option label="维修中" :value="4" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handleAdd" v-if="userStore.hasRole('ADMIN', 'ASSET_ADMIN')">新增资产</el-button>
      <el-button @click="$router.push('/assets/borrows')">借用记录</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="assetCode" label="资产编码" min-width="120" />
        <el-table-column prop="assetName" label="资产名称" min-width="150" />
        <el-table-column prop="categoryName" label="分类" min-width="100" />
        <el-table-column prop="specification" label="规格型号" min-width="150" />
        <el-table-column prop="location" label="存放位置" min-width="120" />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="purchasePrice" label="购买价格" min-width="100">
          <template #default="{ row }">
            {{ row.purchasePrice ? '¥' + row.purchasePrice : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleBorrow(row)" v-if="row.status === 1">借用</el-button>
            <el-button link type="success" @click="handleCompleteMaintenance(row)" 
                       v-if="userStore.hasRole('ADMIN', 'ASSET_ADMIN') && row.status === 4">完成维护</el-button>
            <el-button link type="primary" @click="handleEdit(row)" v-if="userStore.hasRole('ADMIN', 'ASSET_ADMIN')">
              编辑
            </el-button>
            <el-button link type="warning" @click="handleMaintenance(row)" 
                       v-if="userStore.hasRole('ADMIN', 'ASSET_ADMIN') && row.status === 1">维护</el-button>
            <el-button link type="danger" @click="handleDelete(row)" 
                       v-if="userStore.hasRole('ADMIN', 'ASSET_ADMIN') && row.status !== 3">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size"
                       :total="pagination.total" :page-sizes="[10, 20, 50]"
                       layout="total, sizes, prev, pager, next" @change="loadData" />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑资产' : '新增资产'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="资产编码" prop="assetCode">
          <el-input v-model="form.assetCode" />
        </el-form-item>
        <el-form-item label="资产名称" prop="assetName">
          <el-input v-model="form.assetName" />
        </el-form-item>
        <el-form-item label="资产分类" prop="categoryId">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="规格型号" prop="specification">
          <el-input v-model="form.specification" />
        </el-form-item>
        <el-form-item label="存放位置" prop="location">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="购买价格" prop="purchasePrice">
          <el-input-number v-model="form.purchasePrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="购买日期" prop="purchaseDate">
          <el-date-picker v-model="form.purchaseDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="报废" :value="0" />
            <el-option label="闲置" :value="1" />
            <el-option label="在用" :value="2" />
            <el-option label="借出" :value="3" v-if="form.status === 3" disabled />
            <el-option label="维修中" :value="4" v-if="form.status === 4" disabled />
          </el-select>
          <div v-if="form.status === 3" style="color: #E6A23C; font-size: 12px;">修改状态将自动归还该资产的借用记录</div>
          <div v-if="form.status === 4" style="color: #909399; font-size: 12px;">修改状态将自动完成该资产的维护记录</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 借用对话框 -->
    <el-dialog v-model="borrowDialogVisible" title="借用资产" width="500px">
      <el-form ref="borrowFormRef" :model="borrowForm" :rules="borrowRules" label-width="120px">
        <el-form-item label="资产">
          <el-input :value="currentAsset.assetName" disabled />
        </el-form-item>
        <el-form-item label="预计归还时间" prop="expectedReturnTime">
          <el-date-picker v-model="borrowForm.expectedReturnTime" type="datetime" style="width: 100%"
                          placeholder="选择归还时间" :disabled-date="disablePastDate" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="borrowForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="borrowDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBorrow">确定借用</el-button>
      </template>
    </el-dialog>

    <!-- 维护对话框 -->
    <el-dialog v-model="maintenanceDialogVisible" title="资产维护" width="450px">
      <el-form ref="maintenanceFormRef" :model="maintenanceForm" label-width="100px">
        <el-form-item label="资产">
          <el-input :value="currentAsset.assetName" disabled />
        </el-form-item>
        <el-form-item label="维护描述">
          <el-input v-model="maintenanceForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="维护费用">
          <el-input-number v-model="maintenanceForm.cost" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="maintenanceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMaintenance">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getAssets, createAsset, updateAsset, deleteAsset, getCategories, createBorrow, createMaintenance, completeMaintenance, getMaintenances } from '@/api/asset'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const categories = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref()

const searchParams = reactive({
  keyword: '',
  categoryId: null,
  status: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  assetCode: '',
  assetName: '',
  categoryId: null,
  specification: '',
  location: '',
  purchasePrice: null,
  purchaseDate: null,
  status: 1
})

const rules = {
  assetCode: [{ required: true, message: '请输入资产编码', trigger: 'blur' }],
  assetName: [{ required: true, message: '请输入资产名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择资产分类', trigger: 'change' }]
}

// 借用
const borrowDialogVisible = ref(false)
const currentAsset = ref({})
const borrowFormRef = ref()
const borrowForm = reactive({
  expectedReturnTime: null,
  remark: ''
})
const borrowRules = {
  expectedReturnTime: [
    { required: true, message: '请选择预计归还时间', trigger: 'change' },
    {
      validator: (rule, value, callback) => {
        if (value && new Date(value).getTime() <= Date.now()) {
          callback(new Error('预计归还时间必须大于当前时间'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

// 禁用今天之前的日期
function disablePastDate(date) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

// 维护
const maintenanceDialogVisible = ref(false)
const maintenanceForm = reactive({
  description: '',
  cost: null
})

function getStatusType(status) {
  const types = { 0: 'danger', 1: 'success', 2: 'primary', 3: 'warning', 4: 'info' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '报废', 1: '闲置', 2: '在用', 3: '借出', 4: '维修中' }
  return texts[status] || '未知'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getAssets({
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

async function loadCategories() {
  const res = await getCategories()
  categories.value = res.data
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

function handleReset() {
  searchParams.keyword = ''
  searchParams.categoryId = null
  searchParams.status = null
  handleSearch()
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    assetCode: '',
    assetName: '',
    categoryId: null,
    specification: '',
    location: '',
    purchasePrice: null,
    purchaseDate: null,
    status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    assetCode: row.assetCode,
    assetName: row.assetName,
    categoryId: row.categoryId,
    specification: row.specification,
    location: row.location,
    purchasePrice: row.purchasePrice,
    purchaseDate: row.purchaseDate,
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateAsset(form.id, form)
    } else {
      await createAsset(form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该资产吗？', '提示', { type: 'warning' })
  await deleteAsset(row.id)
  ElMessage.success('删除成功')
  loadData()
}

function handleBorrow(row) {
  currentAsset.value = row
  borrowForm.expectedReturnTime = null
  borrowForm.remark = ''
  borrowDialogVisible.value = true
}

async function submitBorrow() {
  const valid = await borrowFormRef.value.validate().catch(() => false)
  if (!valid) return

  // 再次验证时间
  if (new Date(borrowForm.expectedReturnTime).getTime() <= Date.now()) {
    ElMessage.error('预计归还时间必须大于当前时间')
    return
  }

  await createBorrow({
    assetId: currentAsset.value.id,
    expectedReturnTime: borrowForm.expectedReturnTime,
    remark: borrowForm.remark
  })
  ElMessage.success('借用成功')
  borrowDialogVisible.value = false
  loadData()
}

function handleMaintenance(row) {
  currentAsset.value = row
  maintenanceForm.description = ''
  maintenanceForm.cost = null
  maintenanceDialogVisible.value = true
}

async function submitMaintenance() {
  await createMaintenance({
    assetId: currentAsset.value.id,
    description: maintenanceForm.description,
    cost: maintenanceForm.cost
  })
  ElMessage.success('维护记录创建成功')
  maintenanceDialogVisible.value = false
  loadData()
}

async function handleCompleteMaintenance(row) {
  // 先获取该资产的维护记录，找到未完成的维护
  const res = await getMaintenances({ assetId: row.id, status: 0, size: 1 })
  if (res.data.records && res.data.records.length > 0) {
    const maintenanceId = res.data.records[0].id
    await ElMessageBox.confirm('确定要完成该资产的维护吗？', '提示', { type: 'warning' })
    await completeMaintenance(maintenanceId)
    ElMessage.success('维护完成，资产已恢复为闲置状态')
    loadData()
  } else {
    ElMessage.error('未找到该资产的维护记录')
  }
}

onMounted(() => {
  loadCategories()
  loadData()
})
</script>


<style lang="scss" scoped>
.asset-list {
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
