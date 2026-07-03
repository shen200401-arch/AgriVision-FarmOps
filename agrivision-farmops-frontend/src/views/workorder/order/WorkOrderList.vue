<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  assignWorkOrderApi,
  cancelWorkOrderApi,
  completeWorkOrderApi,
  createWorkOrderApi,
  deleteWorkOrderApi,
  getMyWorkOrderPageApi,
  getWorkOrderDetailApi,
  getWorkOrderOptionsApi,
  getWorkOrderPageApi,
  startWorkOrderApi,
  updateWorkOrderApi,
} from '@/api/workorder'
import {
  getCropBatchListByPlotApi,
  getGreenhouseListByFarmApi,
  getPlotListByGreenhouseApi,
  loadFarmOptions,
} from '@/api/farm'
import { getRecordPageApi } from '@/api/diagnosis'
import { getUserPageApi } from '@/api/system'
import type { CropBatchVO, FarmBaseVO, GreenhouseVO, PlotVO } from '@/types/farm'
import type { DiagnosisRecordVO } from '@/types/diagnosis'
import type { UserVO } from '@/types/system'
import type {
  WorkOrderAssignForm,
  WorkOrderCancelForm,
  WorkOrderCompleteForm,
  WorkOrderDetailVO,
  WorkOrderForm,
  WorkOrderOptions,
  WorkOrderStartForm,
  WorkOrderVO,
} from '@/types/workorder'
import {
  isWorkOrderFinished,
  labelOf,
  WORK_ORDER_ACTION_OPTIONS,
  WORK_ORDER_PRIORITY_OPTIONS,
  WORK_ORDER_PRIORITY_TAG,
  WORK_ORDER_SOURCE_OPTIONS,
  WORK_ORDER_STATUS_OPTIONS,
  WORK_ORDER_STATUS_TAG,
  WORK_ORDER_TYPE_OPTIONS,
} from '@/types/workorder'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const tableData = ref<WorkOrderVO[]>([])
const total = ref(0)
const onlyMine = ref(false)

const farmOptions = ref<FarmBaseVO[]>([])
const searchGreenhouseOptions = ref<GreenhouseVO[]>([])
const searchPlotOptions = ref<PlotVO[]>([])
const searchBatchOptions = ref<CropBatchVO[]>([])
const formGreenhouseOptions = ref<GreenhouseVO[]>([])
const formPlotOptions = ref<PlotVO[]>([])
const formBatchOptions = ref<CropBatchVO[]>([])
const userOptions = ref<UserVO[]>([])
const diagnosisOptions = ref<DiagnosisRecordVO[]>([])
const workOrderOptions = ref<WorkOrderOptions>({
  sourceTypes: WORK_ORDER_SOURCE_OPTIONS,
  workTypes: WORK_ORDER_TYPE_OPTIONS,
  priorities: WORK_ORDER_PRIORITY_OPTIONS,
  statuses: WORK_ORDER_STATUS_OPTIONS,
  processActions: WORK_ORDER_ACTION_OPTIONS,
})
const timeRange = ref<[string, string] | null>(null)

const sourceTypeOptions = computed(() => workOrderOptions.value.sourceTypes?.length ? workOrderOptions.value.sourceTypes : WORK_ORDER_SOURCE_OPTIONS)
const workTypeOptions = computed(() => workOrderOptions.value.workTypes?.length ? workOrderOptions.value.workTypes : WORK_ORDER_TYPE_OPTIONS)
const priorityOptions = computed(() => workOrderOptions.value.priorities?.length ? workOrderOptions.value.priorities : WORK_ORDER_PRIORITY_OPTIONS)
const statusOptions = computed(() => workOrderOptions.value.statuses?.length ? workOrderOptions.value.statuses : WORK_ORDER_STATUS_OPTIONS)
const actionOptions = computed(() => workOrderOptions.value.processActions?.length ? workOrderOptions.value.processActions : WORK_ORDER_ACTION_OPTIONS)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  farmId: '' as number | '',
  greenhouseId: '' as number | '',
  plotId: '' as number | '',
  cropBatchId: '' as number | '',
  diagnosisRecordId: '' as number | '',
  assigneeId: '' as number | '',
  sourceType: '',
  workType: '',
  priority: '',
  status: '',
  startTime: '',
  endTime: '',
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增农事工单')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)

const defaultForm = (): WorkOrderForm => ({
  title: '',
  sourceType: 'MANUAL',
  diagnosisRecordId: undefined,
  farmId: undefined,
  greenhouseId: undefined,
  plotId: undefined,
  cropBatchId: undefined,
  assigneeId: undefined,
  workType: 'DISEASE_CONTROL',
  priority: 'HIGH',
  dueTime: '',
  description: '',
})

const form = reactive<WorkOrderForm>(defaultForm())

const rules: FormRules = {
  title: [
    { required: true, message: '请输入工单标题', trigger: 'blur' },
    { min: 2, max: 120, message: '工单标题长度为 2-120 个字符', trigger: 'blur' },
  ],
  sourceType: [{ required: true, message: '请选择工单来源', trigger: 'change' }],
  workType: [{ required: true, message: '请选择工单类型', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  description: [
    { required: true, message: '请输入任务说明', trigger: 'blur' },
    { min: 2, max: 1000, message: '任务说明长度为 2-1000 个字符', trigger: 'blur' },
  ],
}

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref<WorkOrderDetailVO | null>(null)

type ActionMode = 'assign' | 'start' | 'complete' | 'cancel'
const actionVisible = ref(false)
const actionMode = ref<ActionMode>('assign')
const actionSubmitting = ref(false)
const actionFormRef = ref<FormInstance>()
const currentRow = ref<WorkOrderVO | null>(null)

const defaultActionForm = (): WorkOrderAssignForm & WorkOrderStartForm & WorkOrderCompleteForm & WorkOrderCancelForm => ({
  assigneeId: undefined,
  comment: '',
  result: '',
  reason: '',
})
const actionForm = reactive(defaultActionForm())

const actionRules: FormRules = {
  assigneeId: [{ required: true, message: '请选择负责人', trigger: 'change' }],
  result: [{ required: true, message: '请填写处理结果', trigger: 'blur' }],
  reason: [{ required: true, message: '请填写取消原因', trigger: 'blur' }],
}

watch(
  () => query.farmId,
  async (farmId) => {
    query.greenhouseId = ''
    query.plotId = ''
    query.cropBatchId = ''
    searchPlotOptions.value = []
    searchBatchOptions.value = []
    await loadSearchGreenhouses(farmId)
  },
)

watch(
  () => query.greenhouseId,
  async (greenhouseId) => {
    query.plotId = ''
    query.cropBatchId = ''
    searchBatchOptions.value = []
    await loadSearchPlots(greenhouseId)
  },
)

watch(
  () => query.plotId,
  async (plotId) => {
    query.cropBatchId = ''
    await loadSearchBatches(plotId)
  },
)

watch(timeRange, (range) => {
  query.startTime = range?.[0] || ''
  query.endTime = range?.[1] || ''
})

watch(
  () => form.sourceType,
  async (sourceType) => {
    if (sourceType === 'DIAGNOSIS') {
      form.farmId = undefined
      form.greenhouseId = undefined
      form.plotId = undefined
      form.cropBatchId = undefined
      formGreenhouseOptions.value = []
      formPlotOptions.value = []
      formBatchOptions.value = []
    } else {
      form.diagnosisRecordId = undefined
    }
  },
)

watch(
  () => form.farmId,
  async (farmId) => {
    if (form.sourceType !== 'MANUAL') return
    await loadFormGreenhouses(farmId, form.greenhouseId)
    if (!farmId) {
      formPlotOptions.value = []
      formBatchOptions.value = []
      form.greenhouseId = undefined
      form.plotId = undefined
      form.cropBatchId = undefined
    }
  },
)

watch(
  () => form.greenhouseId,
  async (greenhouseId) => {
    if (form.sourceType !== 'MANUAL') return
    await loadFormPlots(greenhouseId, form.plotId)
    if (!greenhouseId) {
      formBatchOptions.value = []
      form.plotId = undefined
      form.cropBatchId = undefined
    }
  },
)

watch(
  () => form.plotId,
  async (plotId) => {
    if (form.sourceType !== 'MANUAL') return
    await loadFormBatches(plotId, form.cropBatchId)
  },
)

async function loadOptions() {
  farmOptions.value = await loadFarmOptions()
  const [users, diagnoses, orderOptions] = await Promise.all([
    getUserPageApi({ pageNum: 1, pageSize: 100, status: 1 }),
    getRecordPageApi({ pageNum: 1, pageSize: 100 }),
    getWorkOrderOptionsApi(),
  ])
  userOptions.value = users.data.records || []
  diagnosisOptions.value = diagnoses.data.records || []
  workOrderOptions.value = orderOptions.data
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

async function loadSearchBatches(plotId?: number | '') {
  if (!plotId) {
    searchBatchOptions.value = []
    return
  }
  const result = await getCropBatchListByPlotApi(Number(plotId))
  searchBatchOptions.value = result.data || []
}

async function loadFormGreenhouses(farmId?: number, keepGreenhouseId?: number) {
  if (!farmId) {
    formGreenhouseOptions.value = []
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

async function loadFormBatches(plotId?: number, keepBatchId?: number) {
  if (!plotId) {
    formBatchOptions.value = []
    form.cropBatchId = undefined
    return
  }
  const result = await getCropBatchListByPlotApi(plotId)
  formBatchOptions.value = result.data || []
  if (keepBatchId && formBatchOptions.value.some((item) => item.id === keepBatchId)) {
    form.cropBatchId = keepBatchId
  } else if (!formBatchOptions.value.some((item) => item.id === form.cropBatchId)) {
    form.cropBatchId = undefined
  }
}

async function fetchList() {
  loading.value = true
  try {
    const api = onlyMine.value ? getMyWorkOrderPageApi : getWorkOrderPageApi
    const result = await api({ ...query })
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
  query.cropBatchId = ''
  query.diagnosisRecordId = ''
  query.assigneeId = ''
  query.sourceType = ''
  query.workType = ''
  query.priority = ''
  query.status = ''
  query.startTime = ''
  query.endTime = ''
  timeRange.value = null
  searchGreenhouseOptions.value = []
  searchPlotOptions.value = []
  searchBatchOptions.value = []
  query.pageNum = 1
  fetchList()
}

function resetForm() {
  Object.assign(form, defaultForm())
  formGreenhouseOptions.value = []
  formPlotOptions.value = []
  formBatchOptions.value = []
  editingId.value = null
  formRef.value?.clearValidate()
}

function openCreateDialog() {
  resetForm()
  dialogTitle.value = '新增农事工单'
  dialogVisible.value = true
}

async function openEditDialog(row: WorkOrderVO) {
  resetForm()
  dialogTitle.value = '编辑农事工单'
  editingId.value = row.id
  dialogVisible.value = true

  const result = await getWorkOrderDetailApi(row.id)
  const data = result.data
  form.title = data.title
  form.sourceType = data.sourceType
  form.diagnosisRecordId = data.diagnosisRecordId
  form.farmId = data.farmId
  form.greenhouseId = data.greenhouseId
  form.plotId = data.plotId
  form.cropBatchId = data.cropBatchId
  form.assigneeId = data.assigneeId
  form.workType = data.workType
  form.priority = data.priority
  form.dueTime = data.dueTime || ''
  form.description = data.description || ''

  if (data.sourceType === 'MANUAL') {
    await loadFormGreenhouses(data.farmId, data.greenhouseId)
    await loadFormPlots(data.greenhouseId, data.plotId)
    await loadFormBatches(data.plotId, data.cropBatchId)
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (form.sourceType === 'MANUAL' && (!form.farmId || !form.greenhouseId || !form.plotId)) {
    ElMessage.warning('手工工单必须选择农场、温室和地块')
    return
  }
  if (form.sourceType === 'DIAGNOSIS' && !form.diagnosisRecordId) {
    ElMessage.warning('诊断来源工单必须选择诊断记录')
    return
  }

  submitLoading.value = true
  try {
    const payload: WorkOrderForm = { ...form }
    if (form.sourceType === 'DIAGNOSIS') {
      payload.farmId = undefined
      payload.greenhouseId = undefined
      payload.plotId = undefined
      payload.cropBatchId = undefined
    }
    if (editingId.value) {
      await updateWorkOrderApi(editingId.value, payload)
      ElMessage.success('工单更新成功')
    } else {
      await createWorkOrderApi(payload)
      ElMessage.success('工单创建成功')
    }
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

async function openDetail(row: WorkOrderVO) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    const result = await getWorkOrderDetailApi(row.id)
    detail.value = result.data
  } finally {
    detailLoading.value = false
  }
}

async function handleDelete(row: WorkOrderVO) {
  await ElMessageBox.confirm(`确定删除工单「${row.orderNo}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })
  await deleteWorkOrderApi(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

function openAction(row: WorkOrderVO, mode: ActionMode) {
  currentRow.value = row
  actionMode.value = mode
  Object.assign(actionForm, defaultActionForm())
  actionForm.assigneeId = row.assigneeId
  actionFormRef.value?.clearValidate()
  actionVisible.value = true
}

async function submitAction() {
  if (!currentRow.value) return
  if (actionMode.value === 'assign' || actionMode.value === 'complete' || actionMode.value === 'cancel') {
    const valid = await actionFormRef.value?.validate().catch(() => false)
    if (!valid) return
  }

  actionSubmitting.value = true
  try {
    const id = currentRow.value.id
    if (actionMode.value === 'assign') {
      await assignWorkOrderApi(id, {
        assigneeId: actionForm.assigneeId,
        comment: actionForm.comment,
      })
      ElMessage.success('工单分派成功')
    } else if (actionMode.value === 'start') {
      await startWorkOrderApi(id, { comment: actionForm.comment })
      ElMessage.success('已开始处理')
    } else if (actionMode.value === 'complete') {
      await completeWorkOrderApi(id, {
        result: actionForm.result,
        comment: actionForm.comment,
      })
      ElMessage.success('工单已完成')
    } else {
      await cancelWorkOrderApi(id, { reason: actionForm.reason })
      ElMessage.success('工单已取消')
    }
    actionVisible.value = false
    fetchList()
  } finally {
    actionSubmitting.value = false
  }
}

function actionTitle() {
  const map: Record<ActionMode, string> = {
    assign: '分派工单',
    start: '开始处理',
    complete: '完成工单',
    cancel: '取消工单',
  }
  return map[actionMode.value]
}

function actionButtonType() {
  if (actionMode.value === 'complete') return 'success'
  if (actionMode.value === 'cancel') return 'danger'
  if (actionMode.value === 'start') return 'primary'
  return 'warning'
}

function actionButtonText() {
  const map: Record<ActionMode, string> = {
    assign: '确定分派',
    start: '开始处理',
    complete: '确认完成',
    cancel: '确认取消',
  }
  return map[actionMode.value]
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

function diagnosisLabel(record: DiagnosisRecordVO) {
  const disease = record.finalDiseaseName || record.aiDiseaseName || '未识别'
  return `${record.recordNo}｜${disease}`
}

function canEdit(row: WorkOrderVO) {
  return !isWorkOrderFinished(row.status)
}

function canStart(row: WorkOrderVO) {
  return row.status === 'PENDING'
}

function canComplete(row: WorkOrderVO) {
  return row.status === 'PROCESSING'
}

function canCancel(row: WorkOrderVO) {
  return row.status !== 'COMPLETED' && row.status !== 'CANCELLED'
}

onMounted(async () => {
  await loadOptions()
  await fetchList()
})
</script>

<template>
  <div class="workorder-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">农事工单管理</h2>
          <p class="page-desc">将诊断结果或人工巡检转化为可跟踪、可分派、可闭环的农事任务。</p>
        </div>
        <div class="header-actions">
          <el-switch
            v-model="onlyMine"
            active-text="我的工单"
            inactive-text="全部工单"
            @change="handleSearch"
          />
          <el-button type="primary" :icon="Plus" @click="openCreateDialog">新增工单</el-button>
        </div>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="编号/标题/说明" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="所属农场">
          <el-select v-model="query.farmId" placeholder="全部农场" clearable filterable style="width: 160px">
            <el-option v-for="farm in farmOptions" :key="farm.id" :label="farm.farmName" :value="farm.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属温室">
          <el-select v-model="query.greenhouseId" placeholder="全部温室" clearable style="width: 160px" :disabled="!query.farmId">
            <el-option v-for="item in searchGreenhouseOptions" :key="item.id" :label="item.greenhouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属地块">
          <el-select v-model="query.plotId" placeholder="全部地块" clearable style="width: 160px" :disabled="!query.greenhouseId">
            <el-option v-for="item in searchPlotOptions" :key="item.id" :label="item.plotName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="作物批次">
          <el-select v-model="query.cropBatchId" placeholder="全部批次" clearable style="width: 160px" :disabled="!query.plotId">
            <el-option v-for="item in searchBatchOptions" :key="item.id" :label="item.batchCode" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="query.assigneeId" placeholder="全部人员" clearable filterable style="width: 140px">
            <el-option v-for="user in userOptions" :key="user.id" :label="user.nickname || user.username" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源">
          <el-select v-model="query.sourceType" placeholder="全部来源" clearable style="width: 130px">
            <el-option v-for="item in sourceTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.workType" placeholder="全部类型" clearable style="width: 140px">
            <el-option v-for="item in workTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="query.priority" placeholder="全部优先级" clearable style="width: 130px">
            <el-option v-for="item in priorityOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="timeRange"
            type="datetimerange"
            value-format="YYYY-MM-DD HH:mm:ss"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 360px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="orderNo" label="工单编号" min-width="170" fixed />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column label="区域信息" min-width="210">
          <template #default="{ row }">
            <div class="area-cell">
              <span>{{ row.farmName || '-' }}</span>
              <span class="area-sub">{{ row.greenhouseName || '-' }} / {{ row.plotName || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="来源" width="100" align="center">
          <template #default="{ row }">{{ labelOf(sourceTypeOptions, row.sourceType) }}</template>
        </el-table-column>
        <el-table-column label="类型" width="110" align="center">
          <template #default="{ row }">{{ labelOf(workTypeOptions, row.workType) }}</template>
        </el-table-column>
        <el-table-column label="优先级" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="WORK_ORDER_PRIORITY_TAG[row.priority] || 'info'">
              {{ labelOf(priorityOptions, row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="WORK_ORDER_STATUS_TAG[row.status] || 'info'">
              {{ labelOf(statusOptions, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assigneeName" label="负责人" width="110">
          <template #default="{ row }">{{ row.assigneeName || '-' }}</template>
        </el-table-column>
        <el-table-column label="计划完成" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.dueTime) }}</template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link type="primary" :disabled="!canEdit(row)" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="warning" :disabled="!canEdit(row)" @click="openAction(row, 'assign')">分派</el-button>
            <el-button link type="primary" :disabled="!canStart(row)" @click="openAction(row, 'start')">开始</el-button>
            <el-button link type="success" :disabled="!canComplete(row)" @click="openAction(row, 'complete')">完成</el-button>
            <el-button link type="danger" :disabled="!canCancel(row)" @click="openAction(row, 'cancel')">取消</el-button>
            <el-button link type="danger" :disabled="row.status === 'PROCESSING'" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="720px" destroy-on-close @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="工单标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入工单标题" maxlength="120" show-word-limit />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="工单来源" prop="sourceType">
              <el-select v-model="form.sourceType" style="width: 100%">
                <el-option v-for="item in sourceTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-select v-model="form.assigneeId" placeholder="可后续分派" clearable filterable style="width: 100%">
                <el-option v-for="user in userOptions" :key="user.id" :label="user.nickname || user.username" :value="user.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item v-if="form.sourceType === 'DIAGNOSIS'" label="诊断记录">
          <el-select v-model="form.diagnosisRecordId" placeholder="请选择诊断记录" clearable filterable style="width: 100%">
            <el-option v-for="item in diagnosisOptions" :key="item.id" :label="diagnosisLabel(item)" :value="item.id" />
          </el-select>
        </el-form-item>

        <template v-else>
          <el-form-item label="所属农场">
            <el-select v-model="form.farmId" placeholder="请选择所属农场" filterable style="width: 100%">
              <el-option v-for="farm in farmOptions" :key="farm.id" :label="farm.farmName" :value="farm.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属温室">
            <el-select v-model="form.greenhouseId" placeholder="请选择所属温室" style="width: 100%" :disabled="!form.farmId">
              <el-option v-for="item in formGreenhouseOptions" :key="item.id" :label="item.greenhouseName" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属地块">
            <el-select v-model="form.plotId" placeholder="请选择所属地块" style="width: 100%" :disabled="!form.greenhouseId">
              <el-option v-for="item in formPlotOptions" :key="item.id" :label="item.plotName" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="作物批次">
            <el-select v-model="form.cropBatchId" placeholder="可选作物批次" clearable style="width: 100%" :disabled="!form.plotId">
              <el-option v-for="item in formBatchOptions" :key="item.id" :label="item.batchCode" :value="item.id" />
            </el-select>
          </el-form-item>
        </template>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="工单类型" prop="workType">
              <el-select v-model="form.workType" style="width: 100%">
                <el-option v-for="item in workTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="form.priority" style="width: 100%">
                <el-option v-for="item in priorityOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计划完成">
              <el-date-picker
                v-model="form.dueTime"
                type="datetime"
                value-format="YYYY-MM-DDTHH:mm:ss"
                placeholder="请选择计划完成时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="任务说明" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="1000" show-word-limit placeholder="请输入任务说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="actionVisible" :title="actionTitle()" width="520px" destroy-on-close>
      <el-form ref="actionFormRef" :model="actionForm" :rules="actionRules" label-width="96px">
        <el-alert
          v-if="currentRow"
          :title="`${currentRow.orderNo}｜${currentRow.title}`"
          type="info"
          :closable="false"
          style="margin-bottom: 16px"
        />
        <el-form-item v-if="actionMode === 'assign'" label="负责人" prop="assigneeId">
          <el-select v-model="actionForm.assigneeId" placeholder="请选择负责人" filterable style="width: 100%">
            <el-option v-for="user in userOptions" :key="user.id" :label="user.nickname || user.username" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="actionMode === 'complete'" label="处理结果" prop="result">
          <el-input v-model="actionForm.result" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="请填写处理结果" />
        </el-form-item>
        <el-form-item v-if="actionMode === 'cancel'" label="取消原因" prop="reason">
          <el-input v-model="actionForm.reason" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="请填写取消原因" />
        </el-form-item>
        <el-form-item v-if="actionMode !== 'cancel'" label="处理说明">
          <el-input v-model="actionForm.comment" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="可填写补充说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="actionVisible = false">取消</el-button>
        <el-button :type="actionButtonType()" :loading="actionSubmitting" @click="submitAction">
          {{ actionButtonText() }}
        </el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="工单详情" size="640px">
      <el-skeleton v-if="detailLoading" :rows="8" animated />
      <template v-else-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="工单编号" :span="2">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="标题" :span="2">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="来源">{{ labelOf(sourceTypeOptions, detail.sourceType) }}</el-descriptions-item>
          <el-descriptions-item label="诊断记录">{{ detail.diagnosisRecordNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="工单类型">{{ labelOf(workTypeOptions, detail.workType) }}</el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="WORK_ORDER_PRIORITY_TAG[detail.priority] || 'info'">
              {{ labelOf(priorityOptions, detail.priority) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="WORK_ORDER_STATUS_TAG[detail.status] || 'info'">
              {{ labelOf(statusOptions, detail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="负责人">{{ detail.assigneeName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="农场">{{ detail.farmName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="温室/地块">{{ detail.greenhouseName || '-' }} / {{ detail.plotName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="作物批次">{{ detail.batchCode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建人">{{ detail.creatorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="计划完成">{{ formatDateTime(detail.dueTime) }}</el-descriptions-item>
          <el-descriptions-item label="实际完成">{{ formatDateTime(detail.completedTime) }}</el-descriptions-item>
          <el-descriptions-item label="任务说明" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理结果" :span="2">{{ detail.result || '-' }}</el-descriptions-item>
          <el-descriptions-item label="取消原因" :span="2">{{ detail.cancelReason || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">处理轨迹</el-divider>
        <el-timeline>
          <el-timeline-item
            v-for="item in detail.processes || []"
            :key="item.id"
            :timestamp="formatDateTime(item.createTime)"
            placement="top"
          >
            <div class="timeline-title">
              {{ labelOf(actionOptions, item.actionType) }}
              <span v-if="item.fromStatus || item.toStatus" class="timeline-status">
                {{ labelOf(statusOptions, item.fromStatus) }} → {{ labelOf(statusOptions, item.toStatus) }}
              </span>
            </div>
            <div class="timeline-content">{{ item.processContent || '-' }}</div>
            <div class="timeline-user">操作人：{{ item.operatorName || '-' }}</div>
          </el-timeline-item>
        </el-timeline>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped lang="scss">
.workorder-page {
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

.header-actions {
  display: flex;
  align-items: center;
  gap: 14px;
}

.search-form {
  margin-bottom: 16px;
}

.area-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.4;

  .area-sub {
    font-size: 12px;
    color: var(--av-text-secondary);
  }
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.timeline-title {
  font-weight: 600;
  color: var(--av-text);
}

.timeline-status,
.timeline-user {
  margin-left: 8px;
  color: var(--av-text-secondary);
  font-size: 12px;
}

.timeline-content {
  margin-top: 6px;
}
</style>
