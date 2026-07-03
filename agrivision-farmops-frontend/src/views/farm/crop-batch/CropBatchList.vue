<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  createCropBatchApi,
  deleteCropBatchApi,
  getCropBatchDetailApi,
  getCropBatchPageApi,
  getGreenhouseListByFarmApi,
  getPlotListByGreenhouseApi,
  loadFarmOptions,
  updateCropBatchApi,
  updateCropBatchStatusApi,
} from '@/api/farm'
import type { CropBatchForm, CropBatchVO, FarmBaseVO, GreenhouseVO, PlotVO } from '@/types/farm'
import {
  CROP_BATCH_STATUS_OPTIONS,
  GROWTH_STAGE_OPTIONS,
  isCropBatchDisabled,
  labelOf,
} from '@/types/farm'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const tableData = ref<CropBatchVO[]>([])
const total = ref(0)
const farmOptions = ref<FarmBaseVO[]>([])
const searchGreenhouseOptions = ref<GreenhouseVO[]>([])
const searchPlotOptions = ref<PlotVO[]>([])
const formGreenhouseOptions = ref<GreenhouseVO[]>([])
const formPlotOptions = ref<PlotVO[]>([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  farmId: '' as number | '',
  greenhouseId: '' as number | '',
  plotId: '' as number | '',
  growthStage: '',
  status: '',
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增作物批次')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)

const defaultForm = (): CropBatchForm => ({
  farmId: undefined,
  greenhouseId: undefined,
  plotId: undefined,
  cropName: '',
  variety: '',
  batchCode: '',
  plantingDate: '',
  expectedHarvestDate: '',
  growthStage: 'SEEDLING',
  status: 'PLANNED',
  description: '',
})

const form = reactive<CropBatchForm>(defaultForm())

const rules: FormRules = {
  farmId: [{ required: true, message: '请选择所属农场', trigger: 'change' }],
  greenhouseId: [{ required: true, message: '请选择所属温室', trigger: 'change' }],
  plotId: [{ required: true, message: '请选择所属地块', trigger: 'change' }],
  cropName: [{ required: true, message: '请输入作物名称', trigger: 'blur' }],
  variety: [{ required: true, message: '请输入品种', trigger: 'blur' }],
  batchCode: [
    { required: true, message: '请输入批次编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9][A-Z0-9_-]{1,49}$/, message: '编码须为 2-50 位大写字母、数字、下划线或中划线', trigger: 'blur' },
  ],
  plantingDate: [{ required: true, message: '请选择种植日期', trigger: 'change' }],
  expectedHarvestDate: [{ required: true, message: '请选择预计采收日期', trigger: 'change' }],
  growthStage: [{ required: true, message: '请选择生长阶段', trigger: 'change' }],
  status: [{ required: true, message: '请选择批次状态', trigger: 'change' }],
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

async function loadSearchPlots(greenhouseId?: number | '') {
  if (!greenhouseId) {
    searchPlotOptions.value = []
    return
  }
  const result = await getPlotListByGreenhouseApi(Number(greenhouseId))
  searchPlotOptions.value = result.data || []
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

async function loadFormPlots(greenhouseId?: number, keepPlotId?: number) {
  if (!greenhouseId) {
    formPlotOptions.value = []
    form.plotId = undefined
    return
  }
  const result = await getPlotListByGreenhouseApi(greenhouseId)
  formPlotOptions.value = result.data || []
  if (keepPlotId && formPlotOptions.value.some((item) => item.id === keepPlotId)) {
    form.plotId = keepPlotId
  } else if (!formPlotOptions.value.some((item) => item.id === form.plotId)) {
    form.plotId = undefined
  }
}

watch(
  () => query.farmId,
  async (farmId) => {
    query.greenhouseId = ''
    query.plotId = ''
    searchPlotOptions.value = []
    await loadSearchGreenhouses(farmId)
  },
)

watch(
  () => query.greenhouseId,
  async (greenhouseId) => {
    query.plotId = ''
    await loadSearchPlots(greenhouseId)
  },
)

watch(
  () => form.farmId,
  async (farmId) => {
    await loadFormGreenhouses(farmId, form.greenhouseId)
    if (!farmId) {
      formPlotOptions.value = []
      form.plotId = undefined
    }
  },
)

watch(
  () => form.greenhouseId,
  async (greenhouseId) => {
    await loadFormPlots(greenhouseId, form.plotId)
  },
)

async function fetchList() {
  loading.value = true
  try {
    const result = await getCropBatchPageApi({ ...query })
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
  query.plotId = ''
  query.growthStage = ''
  query.status = ''
  query.pageNum = 1
  searchGreenhouseOptions.value = []
  searchPlotOptions.value = []
  fetchList()
}

function resetForm() {
  Object.assign(form, defaultForm())
  formGreenhouseOptions.value = []
  formPlotOptions.value = []
  editingId.value = null
  formRef.value?.clearValidate()
}

function openCreateDialog() {
  resetForm()
  dialogTitle.value = '新增作物批次'
  dialogVisible.value = true
}

async function openEditDialog(row: CropBatchVO) {
  resetForm()
  dialogTitle.value = '编辑作物批次'
  editingId.value = row.id
  dialogVisible.value = true

  const result = await getCropBatchDetailApi(row.id)
  const detail = result.data
  form.farmId = detail.farmId
  await loadFormGreenhouses(detail.farmId, detail.greenhouseId)
  await loadFormPlots(detail.greenhouseId, detail.plotId)
  form.cropName = detail.cropName
  form.variety = detail.variety
  form.batchCode = detail.batchCode
  form.plantingDate = detail.plantingDate || ''
  form.expectedHarvestDate = detail.expectedHarvestDate || ''
  form.growthStage = detail.growthStage || 'SEEDLING'
  form.status = detail.status || 'PLANNED'
  form.description = detail.description || ''
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await updateCropBatchApi(editingId.value, payload)
      ElMessage.success('作物批次更新成功')
    } else {
      await createCropBatchApi(payload)
      ElMessage.success('作物批次创建成功')
    }
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: CropBatchVO) {
  await ElMessageBox.confirm(`确定删除批次「${row.batchCode}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })
  await deleteCropBatchApi(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

async function handleToggleStatus(row: CropBatchVO) {
  const disabled = isCropBatchDisabled(row.status)
  const nextStatus = disabled ? 'GROWING' : 'TERMINATED'
  const actionText = disabled ? '启用' : '禁用'

  await ElMessageBox.confirm(`确定${actionText}批次「${row.batchCode}」吗？`, '状态变更', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  })

  await updateCropBatchStatusApi(row.id, nextStatus)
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
          <h2 class="page-title">作物批次管理</h2>
          <p class="page-desc">维护作物种植批次，并关联农场、温室与地块。</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">新增批次</el-button>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="作物/品种/批次编码" clearable />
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
        <el-form-item label="所属地块">
          <el-select
            v-model="query.plotId"
            placeholder="全部地块"
            clearable
            style="width: 180px"
            :disabled="!query.greenhouseId"
          >
            <el-option v-for="item in searchPlotOptions" :key="item.id" :label="item.plotName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="生长阶段">
          <el-select v-model="query.growthStage" placeholder="全部阶段" clearable style="width: 140px">
            <el-option v-for="item in GROWTH_STAGE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option v-for="item in CROP_BATCH_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="farmName" label="所属农场" min-width="130" />
        <el-table-column prop="greenhouseName" label="所属温室" min-width="130" />
        <el-table-column prop="plotName" label="所属地块" min-width="130" />
        <el-table-column prop="cropName" label="作物名称" width="100" />
        <el-table-column prop="variety" label="品种" min-width="120" />
        <el-table-column prop="batchCode" label="批次编码" min-width="130" />
        <el-table-column prop="plantingDate" label="种植日期" width="120" />
        <el-table-column prop="expectedHarvestDate" label="预计采收" width="120" />
        <el-table-column label="生长阶段" width="110">
          <template #default="{ row }">{{ labelOf(GROWTH_STAGE_OPTIONS, row.growthStage) }}</template>
        </el-table-column>
        <el-table-column label="批次状态" width="100">
          <template #default="{ row }">
            <el-tag :type="isCropBatchDisabled(row.status) ? 'info' : 'success'">
              {{ labelOf(CROP_BATCH_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="primary" @click="handleToggleStatus(row)">
              {{ isCropBatchDisabled(row.status) ? '启用' : '禁用' }}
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="108px">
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
        <el-form-item label="所属地块" prop="plotId">
          <el-select
            v-model="form.plotId"
            placeholder="请选择所属地块"
            style="width: 100%"
            :disabled="!form.greenhouseId"
          >
            <el-option v-for="item in formPlotOptions" :key="item.id" :label="item.plotName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="作物名称" prop="cropName">
              <el-input v-model="form.cropName" placeholder="如 番茄" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品种" prop="variety">
              <el-input v-model="form.variety" placeholder="如 普罗旺斯" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批次编码" prop="batchCode">
              <el-input v-model="form.batchCode" placeholder="如 TOM-2026-001" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生长阶段" prop="growthStage">
              <el-select v-model="form.growthStage" placeholder="请选择生长阶段" style="width: 100%">
                <el-option v-for="item in GROWTH_STAGE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="种植日期" prop="plantingDate">
              <el-date-picker
                v-model="form.plantingDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择种植日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计采收" prop="expectedHarvestDate">
              <el-date-picker
                v-model="form.expectedHarvestDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择预计采收日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批次状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择批次状态" style="width: 100%">
                <el-option v-for="item in CROP_BATCH_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="批次描述" />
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
