<template>
  <div class="borrow-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="searchParams.keyword" placeholder="搜索借用编号/资产名称" clearable style="width: 200px" 
                @keyup.enter="handleSearch" />
      <el-select v-model="searchParams.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="借用中" :value="0" />
        <el-option label="已归还" :value="1" />
        <el-option label="逾期" :value="2" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button @click="$router.push('/assets')">返回</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="borrowNo" label="借用编号" min-width="180" />
        <el-table-column prop="assetCode" label="资产编码" min-width="120" />
        <el-table-column prop="assetName" label="资产名称" min-width="150" />
        <el-table-column prop="userName" label="借用人" min-width="100" v-if="userStore.hasRole('ADMIN', 'ASSET_ADMIN')" />
        <el-table-column prop="borrowTime" label="借用时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.borrowTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expectedReturnTime" label="预计归还" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.expectedReturnTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="actualReturnTime" label="实际归还" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.actualReturnTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleReturn(row)" v-if="row.status === 0">归还</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size"
                       :total="pagination.total" :page-sizes="[10, 20, 50]"
                       layout="total, sizes, prev, pager, next" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getBorrows, returnAsset } from '@/api/asset'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])

const searchParams = reactive({
  keyword: '',
  status: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

function formatDate(date) {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

function getStatusType(status) {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '借用中', 1: '已归还', 2: '逾期' }
  return texts[status] || '未知'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getBorrows({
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
  searchParams.keyword = ''
  searchParams.status = null
  handleSearch()
}

async function handleReturn(row) {
  await ElMessageBox.confirm('确定要归还该资产吗？', '提示', { type: 'warning' })
  await returnAsset(row.id)
  ElMessage.success('归还成功')
  loadData()
}

onMounted(() => {
  loadData()
})
</script>
