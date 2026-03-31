<template>
  <div class="repair-form">
    <div class="card">
      <h3>提交报修</h3>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 600px">
        <el-form-item label="报修类型" prop="repairTypeId">
          <el-select v-model="form.repairTypeId" placeholder="请选择报修类型" style="width: 100%">
            <el-option v-for="type in repairTypes" :key="type.id" :label="type.typeName" :value="type.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="报修标题" prop="title">
          <el-input v-model="form.title" placeholder="请简要描述问题" />
        </el-form-item>
        <el-form-item label="报修地点" prop="location">
          <el-input v-model="form.location" placeholder="如：1号楼101室" />
        </el-form-item>
        <el-form-item label="问题描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述问题情况" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">提交报修</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createRepairOrder, getRepairTypes } from '@/api/repair'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const repairTypes = ref([])

const form = reactive({
  repairTypeId: null,
  title: '',
  location: '',
  description: ''
})

const rules = {
  repairTypeId: [{ required: true, message: '请选择报修类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入报修标题', trigger: 'blur' }],
  location: [{ required: true, message: '请输入报修地点', trigger: 'blur' }]
}

async function loadRepairTypes() {
  const res = await getRepairTypes()
  repairTypes.value = res.data
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await createRepairOrder(form)
    ElMessage.success('报修提交成功')
    router.push('/repairs')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRepairTypes()
})
</script>

<style lang="scss" scoped>
.repair-form {
  .card {
    background: #fff;
    border-radius: 8px;
    padding: 24px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

    h3 {
      margin: 0 0 24px;
      font-size: 18px;
      color: #2E3634;
    }
  }
}
</style>
