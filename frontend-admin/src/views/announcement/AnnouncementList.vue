<template>
  <div class="announcement-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="searchParams.keyword" placeholder="搜索标题" clearable style="width: 200px" 
                @keyup.enter="handleSearch" />
      <el-select v-model="searchParams.type" placeholder="类型" clearable style="width: 120px">
        <el-option label="通知" :value="1" />
        <el-option label="公告" :value="2" />
        <el-option label="新闻" :value="3" />
      </el-select>
      <el-select v-model="searchParams.status" placeholder="状态" clearable style="width: 120px" 
                 v-if="userStore.isAdmin">
        <el-option label="草稿" :value="0" />
        <el-option label="已发布" :value="1" />
        <el-option label="已下架" :value="2" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handleAdd" v-if="userStore.isAdmin">发布公告</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="250">
          <template #default="{ row }">
            <span class="title-cell">
              <el-tag v-if="row.isTop" type="danger" size="small">置顶</el-tag>
              <span class="title-text">{{ row.title }}</span>
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布人" min-width="100" />
        <el-table-column prop="status" label="状态" min-width="100" v-if="userStore.isAdmin">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="380" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" @click="handleView(row)">查看</el-button>
              <template v-if="userStore.isAdmin">
                <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
                <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="handlePublish(row)">
                  {{ row.status === 1 ? '下架' : '发布' }}
                </el-button>
                <el-button link type="primary" @click="handleTop(row)">
                  {{ row.isTop ? '取消置顶' : '置顶' }}
                </el-button>
                <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
              </template>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size"
                       :total="pagination.total" :page-sizes="[10, 20, 50]"
                       layout="total, sizes, prev, pager, next" @change="loadData" />
      </div>
    </div>

    <!-- 查看对话框 -->
    <el-dialog v-model="viewDialogVisible" :title="currentAnnouncement.title" width="600px" 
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="通知" :value="1" />
            <el-option label="公告" :value="2" />
            <el-option label="新闻" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="立即发布" v-if="!isEdit">
          <el-switch v-model="form.publishNow" />
          <span style="margin-left: 8px; color: #757E7B; font-size: 12px;">
            {{ form.publishNow ? '保存后立即发布' : '保存为草稿' }}
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Clock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getAnnouncements, createAnnouncement, updateAnnouncement, deleteAnnouncement, publishAnnouncement, toggleTop } from '@/api/announcement'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref()
const currentAnnouncement = ref({})

const searchParams = reactive({
  keyword: '',
  type: null,
  status: userStore.isAdmin ? null : 1
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  title: '',
  content: '',
  type: 1,
  isTop: 0,
  publishNow: true
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

function formatDate(date) {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

function getTypeTag(type) {
  const types = { 1: 'primary', 2: 'success', 3: 'info' }
  return types[type] || 'info'
}

function getTypeText(type) {
  const texts = { 1: '通知', 2: '公告', 3: '新闻' }
  return texts[type] || '未知'
}

function getStatusType(status) {
  const types = { 0: 'info', 1: 'success', 2: 'warning' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '草稿', 1: '已发布', 2: '已下架' }
  return texts[status] || '未知'
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchParams
    }
    if (!userStore.isAdmin) {
      params.status = 1
    }
    const res = await getAnnouncements(params)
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
  searchParams.type = null
  searchParams.status = userStore.isAdmin ? null : 1
  handleSearch()
}

function handleView(row) {
  currentAnnouncement.value = row
  viewDialogVisible.value = true
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    title: '',
    content: '',
    type: 1,
    isTop: 0,
    publishNow: true
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    content: row.content,
    type: row.type,
    isTop: row.isTop,
    publishNow: false
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateAnnouncement(form.id, form)
    } else {
      await createAnnouncement(form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该公告吗？', '提示', { type: 'warning' })
  await deleteAnnouncement(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handlePublish(row) {
  const publish = row.status !== 1
  await publishAnnouncement(row.id, publish)
  ElMessage.success(publish ? '发布成功' : '下架成功')
  loadData()
}

async function handleTop(row) {
  await toggleTop(row.id)
  ElMessage.success(row.isTop ? '取消置顶成功' : '置顶成功')
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.announcement-list {
  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
    align-items: center;
    background: #fff;
    padding: 16px;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    flex-wrap: nowrap;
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

  .title-cell {
    display: inline-flex;
    align-items: center;
    gap: 6px;

    .title-text {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .action-buttons {
    display: flex;
    align-items: center;
    flex-wrap: nowrap;
    gap: 4px;
  }

  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 16px;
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
