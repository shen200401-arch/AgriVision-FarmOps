<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  createFarmBaseApi,
  deleteFarmBaseApi,
  getFarmBaseDetailApi,
  getFarmBasePageApi,
  updateFarmBaseApi,
  updateFarmBaseStatusApi,
} from '@/api/farm'
import type { FarmBaseForm, FarmBaseVO } from '@/types/farm'
import { formatDateTime, formatStatus } from '@/utils/format'

const loading = ref(false)
const tableData = ref<FarmBaseVO[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  province: '',
  city: '',
  status: '' as number | '',
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增农场基地')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)

const defaultForm = (): FarmBaseForm => ({
  farmName: '',
  farmCode: '',
  province: '',
  city: '',
  district: '',
  address: '',
  managerName: '',
  managerPhone: '',
  areaMu: undefined,
  description: '',
  status: 1,
})

const form = reactive<FarmBaseForm>(defaultForm())

const rules: FormRules = {
  farmName: [{ required: true, message: '请输入农场名称', trigger: 'blur' }],
  farmCode: [
    { required: true, message: '请输入农场编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9][A-Z0-9_-]{1,49}$/, message: '编码须为 2-50 位大写字母、数字、下划线或中划线', trigger: 'blur' },
  ],
  areaMu: [{ required: true, message: '请输入面积', trigger: 'blur' }],
}

async function fetchList() {
  loading.value = true
  try {
    const result = await getFarmBasePageApi({ ...query })
    tableData.value = result.data.records || []
    total.value = result.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchList()
}

function handleReset() {
  query.keyword = ''
  query.province = ''
  query.city = ''
  query.status = ''
  query.pageNum = 1
  fetchList()
}

function resetForm() {
  Object.assign(form, defaultForm())
  editingId.value = null
  formRef.value?.clearValidate()
}

function openCreateDialog() {
  resetForm()
  dialogTitle.value = '新增农场基地'
  dialogVisible.value = true
}

async function openEditDialog(row: FarmBaseVO) {
  resetForm()
  dialogTitle.value = '编辑农场基地'
  editingId.value = row.id
  dialogVisible.value = true

  const result = await getFarmBaseDetailApi(row.id)
  const detail = result.data
  form.farmName = detail.farmName
  form.farmCode = detail.farmCode
  form.province = detail.province || ''
  form.city = detail.city || ''
  form.district = detail.district || ''
  form.address = detail.address || ''
  form.managerName = detail.managerName || ''
  form.managerPhone = detail.managerPhone || ''
  form.areaMu = detail.areaMu
  form.description = detail.description || ''
  form.status = detail.status ?? 1
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await updateFarmBaseApi(editingId.value, payload)
      ElMessage.success('农场基地更新成功')
    } else {
      await createFarmBaseApi(payload)
      ElMessage.success('农场基地创建成功')
    }
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: FarmBaseVO) {
  await ElMessageBox.confirm(`确定删除农场「${row.farmName}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })
  await deleteFarmBaseApi(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

async function handleToggleStatus(row: FarmBaseVO) {
  const nextStatus = row.status === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定${actionText}农场「${row.farmName}」吗？`, '状态变更', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  })
  await updateFarmBaseStatusApi(row.id, nextStatus)
  ElMessage.success(`${actionText}成功`)
  fetchList()
}

function handlePageChange(page: number) {
  query.pageNum = page
  fetchList()
}

function handleSizeChange(size: number) {
  query.pageSize = size
  query.pageNum = 1
  fetchList()
}

onMounted(() => {
  fetchList()
})
</script>

<template>
  <div class="farm-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">农场基地管理</h2>
          <p class="page-desc">维护农场基地基础信息、负责人与启用状态。</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">新增农场</el-button>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="农场名称/编码" clearable />
        </el-form-item>
        <el-form-item label="省份">
          <el-input v-model="query.province" placeholder="省份" clearable />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="query.city" placeholder="城市" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="farmName" label="农场名称" min-width="160" />
        <el-table-column prop="farmCode" label="农场编码" min-width="130" />
        <el-table-column label="所在地区" min-width="180">
          <template #default="{ row }">
            {{ [row.province, row.city, row.district].filter(Boolean).join(' / ') || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="address" label="详细地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="managerName" label="负责人" width="100" />
        <el-table-column prop="managerPhone" label="联系电话" min-width="120" />
        <el-table-column prop="areaMu" label="面积(亩)" width="100" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="primary" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </section>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="640px" destroy-on-close @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="农场名称" prop="farmName">
              <el-input v-model="form.farmName" placeholder="请输入农场名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="农场编码" prop="farmCode">
              <el-input v-model="form.farmCode" placeholder="如 FARM-BJ-001" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="省份">
              <el-input v-model="form.province" placeholder="省份" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市">
              <el-input v-model="form.city" placeholder="城市" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区县">
              <el-input v-model="form.district" placeholder="区县" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="详细地址">
              <el-input v-model="form.address" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-input v-model="form.managerName" placeholder="负责人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.managerPhone" placeholder="联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面积(亩)" prop="areaMu">
              <el-input-number v-model="form.areaMu" :min="0.01" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="描述">
              <el-input v-model="form.description" type="textarea" :rows="3" placeholder="农场描述" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.farm-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
