<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  createPlotApi,
  deletePlotApi,
  getGreenhouseListByFarmApi,
  getPlotDetailApi,
  getPlotPageApi,
  loadFarmOptions,
  updatePlotApi,
  updatePlotStatusApi,
} from '@/api/farm'
import type { FarmBaseVO, GreenhouseVO, PlotForm, PlotVO } from '@/types/farm'
import { IRRIGATION_TYPE_OPTIONS, labelOf } from '@/types/farm'
import { formatDateTime, formatStatus } from '@/utils/format'

const loading = ref(false)
const tableData = ref<PlotVO[]>([])
const total = ref(0)
const farmOptions = ref<FarmBaseVO[]>([])
const searchGreenhouseOptions = ref<GreenhouseVO[]>([])
const formGreenhouseOptions = ref<GreenhouseVO[]>([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  farmId: '' as number | '',
  greenhouseId: '' as number | '',
  soilType: '',
  irrigationType: '',
  status: '' as number | '',
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增地块')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)

const defaultForm = (): PlotForm => ({
  farmId: undefined,
  greenhouseId: undefined,
  plotName: '',
  plotCode: '',
  areaMu: undefined,
  soilType: '',
  irrigationType: '',
  status: 1,
  description: '',
})

const form = reactive<PlotForm>(defaultForm())

const rules: FormRules = {
  farmId: [{ required: true, message: '请选择所属农场', trigger: 'change' }],
  greenhouseId: [{ required: true, message: '请选择所属温室', trigger: 'change' }],
  plotName: [{ required: true, message: '请输入地块名称', trigger: 'blur' }],
  plotCode: [
    { required: true, message: '请输入地块编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9][A-Z0-9_-]{1,49}$/, message: '编码须为 2-50 位大写字母、数字、下划线或中划线', trigger: 'blur' },
  ],
  areaMu: [{ required: true, message: '请输入面积', trigger: 'blur' }],
}

async function loadFarmList() {
  farmOptions.value = await loadFarmOptions()
}

async function loadSearchGreenhouses(farmId?: number | '') {
  if (!farmId) {
    searchGreenhouseOptions.value = []
    return
  }
  const result = await getGreenhouseListByFarmApi(Number(farmId))
  searchGreenhouseOptions.value = result.data || []
}

async function loadFormGreenhouses(farmId?: number, keepGreenhouseId?: number) {
  if (!farmId) {
    formGreenhouseOptions.value = []
    form.greenhouseId = undefined
    return
  }
  const result = await getGreenhouseListByFarmApi(farmId)
  formGreenhouseOptions.value = result.data || []
  if (keepGreenhouseId && formGreenhouseOptions.value.some((item) => item.id === keepGreenhouseId)) {
    form.greenhouseId = keepGreenhouseId
  } else if (!formGreenhouseOptions.value.some((item) => item.id === form.greenhouseId)) {
    form.greenhouseId = undefined
  }
}

watch(
  () => query.farmId,
  async (farmId) => {
    query.greenhouseId = ''
    await loadSearchGreenhouses(farmId)
  },
)

watch(
  () => form.farmId,
  async (farmId) => {
    await loadFormGreenhouses(farmId, form.greenhouseId)
  },
)

async function fetchList() {
  loading.value = true
  try {
    const result = await getPlotPageApi({ ...query })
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
  query.farmId = ''
  query.greenhouseId = ''
  query.soilType = ''
  query.irrigationType = ''
  query.status = ''
  query.pageNum = 1
  searchGreenhouseOptions.value = []
  fetchList()
}

function resetForm() {
  Object.assign(form, defaultForm())
  formGreenhouseOptions.value = []
  editingId.value = null
  formRef.value?.clearValidate()
}

function openCreateDialog() {
  resetForm()
  dialogTitle.value = '新增地块'
  dialogVisible.value = true
}

async function openEditDialog(row: PlotVO) {
  resetForm()
  dialogTitle.value = '编辑地块'
  editingId.value = row.id
  dialogVisible.value = true

  const result = await getPlotDetailApi(row.id)
  const detail = result.data
  form.farmId = detail.farmId
  await loadFormGreenhouses(detail.farmId, detail.greenhouseId)
  form.plotName = detail.plotName
  form.plotCode = detail.plotCode
  form.areaMu = detail.areaMu
  form.soilType = detail.soilType || ''
  form.irrigationType = detail.irrigationType || ''
  form.status = detail.status ?? 1
  form.description = detail.description || ''
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await updatePlotApi(editingId.value, payload)
      ElMessage.success('地块更新成功')
    } else {
      await createPlotApi(payload)
      ElMessage.success('地块创建成功')
    }
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: PlotVO) {
  await ElMessageBox.confirm(`确定删除地块「${row.plotName}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })
  await deletePlotApi(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

async function handleToggleStatus(row: PlotVO) {
  const nextStatus = row.status === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定${actionText}地块「${row.plotName}」吗？`, '状态变更', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  })
  await updatePlotStatusApi(row.id, nextStatus)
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

onMounted(async () => {
  await loadFarmList()
  await fetchList()
})
</script>

<template>
  <div class="farm-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">地块管理</h2>
          <p class="page-desc">维护种植地块信息，并关联所属农场与温室。</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">新增地块</el-button>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="地块名称/编码" clearable />
        </el-form-item>
        <el-form-item label="所属农场">
          <el-select v-model="query.farmId" placeholder="全部农场" clearable style="width: 180px">
            <el-option v-for="farm in farmOptions" :key="farm.id" :label="farm.farmName" :value="farm.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属温室">
          <el-select
            v-model="query.greenhouseId"
            placeholder="全部温室"
            clearable
            style="width: 180px"
            :disabled="!query.farmId"
          >
            <el-option
              v-for="item in searchGreenhouseOptions"
              :key="item.id"
              :label="item.greenhouseName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="土壤类型">
          <el-input v-model="query.soilType" placeholder="土壤类型" clearable />
        </el-form-item>
        <el-form-item label="灌溉方式">
          <el-select v-model="query.irrigationType" placeholder="全部方式" clearable style="width: 140px">
            <el-option v-for="item in IRRIGATION_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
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
        <el-table-column prop="farmName" label="所属农场" min-width="140" />
        <el-table-column prop="greenhouseName" label="所属温室" min-width="140" />
        <el-table-column prop="plotName" label="地块名称" min-width="150" />
        <el-table-column prop="plotCode" label="地块编码" min-width="130" />
        <el-table-column prop="areaMu" label="面积(亩)" width="100" />
        <el-table-column prop="soilType" label="土壤类型" width="100" />
        <el-table-column label="灌溉方式" width="100">
          <template #default="{ row }">{{ labelOf(IRRIGATION_TYPE_OPTIONS, row.irrigationType) }}</template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-form-item label="所属农场" prop="farmId">
          <el-select v-model="form.farmId" placeholder="请选择所属农场" style="width: 100%">
            <el-option v-for="farm in farmOptions" :key="farm.id" :label="farm.farmName" :value="farm.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属温室" prop="greenhouseId">
          <el-select
            v-model="form.greenhouseId"
            placeholder="请选择所属温室"
            style="width: 100%"
            :disabled="!form.farmId"
          >
            <el-option
              v-for="item in formGreenhouseOptions"
              :key="item.id"
              :label="item.greenhouseName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="地块名称" prop="plotName">
          <el-input v-model="form.plotName" placeholder="请输入地块名称" />
        </el-form-item>
        <el-form-item label="地块编码" prop="plotCode">
          <el-input v-model="form.plotCode" placeholder="如 PLOT-BJ-001" />
        </el-form-item>
        <el-form-item label="面积(亩)" prop="areaMu">
          <el-input-number v-model="form.areaMu" :min="0.01" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="土壤类型">
          <el-input v-model="form.soilType" placeholder="如 沙壤土" />
        </el-form-item>
        <el-form-item label="灌溉方式">
          <el-select v-model="form.irrigationType" placeholder="请选择灌溉方式" clearable style="width: 100%">
            <el-option v-for="item in IRRIGATION_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="地块描述" />
        </el-form-item>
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
