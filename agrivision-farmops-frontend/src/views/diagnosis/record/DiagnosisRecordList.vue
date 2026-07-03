<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import {
  deleteRecordApi,
  getEnabledDiseaseApi,
  getRecordPageApi,
} from '@/api/diagnosis'
import {
  createWorkOrderFromDiagnosisApi,
  getDiagnosisWorkOrderSuggestionApi,
  getWorkOrderOptionsApi,
} from '@/api/workorder'
import {
  getGreenhouseListByFarmApi,
  getPlotListByGreenhouseApi,
  loadFarmOptions,
} from '@/api/farm'
import { getUserPageApi } from '@/api/system'
import type { FarmBaseVO, GreenhouseVO, PlotVO } from '@/types/farm'
import type { DiagnosisRecordVO, DiseaseCategoryVO } from '@/types/diagnosis'
import { SEVERITY_OPTIONS, DIAGNOSIS_STATUS_OPTIONS, toConfidencePercent } from '@/types/diagnosis'
import type { UserVO } from '@/types/system'
import type { WorkOrderFromDiagnosisForm, WorkOrderOptions, WorkOrderSuggestion } from '@/types/workorder'
import { formatDateTime } from '@/utils/format'
import DiagnosisStatusTag from '../components/DiagnosisStatusTag.vue'
import SeverityTag from '../components/SeverityTag.vue'
import DiagnosisDetailDialog from '../components/DiagnosisDetailDialog.vue'

const loading = ref(false)
const tableData = ref<DiagnosisRecordVO[]>([])
const total = ref(0)

const farmOptions = ref<FarmBaseVO[]>([])
const greenhouseOptions = ref<GreenhouseVO[]>([])
const plotOptions = ref<PlotVO[]>([])
const diseaseOptions = ref<DiseaseCategoryVO[]>([])
const userOptions = ref<UserVO[]>([])
const workOrderOptions = ref<WorkOrderOptions>({
  sourceTypes: [],
  workTypes: [],
  priorities: [],
  statuses: [],
  processActions: [],
})

const timeRange = ref<[string, string] | null>(null)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  farmId: '' as number | '',
  greenhouseId: '' as number | '',
  plotId: '' as number | '',
  diseaseId: '' as number | '',
  severity: '',
  status: '',
  startTime: '',
  endTime: '',
})

const detailVisible = ref(false)
const detailRecordId = ref<number | null>(null)

const dispatchVisible = ref(false)
const dispatchLoading = ref(false)
const dispatchSubmitting = ref(false)
const dispatchRecord = ref<DiagnosisRecordVO | null>(null)
const dispatchSuggestion = ref<WorkOrderSuggestion | null>(null)
const dispatchForm = reactive<WorkOrderFromDiagnosisForm>({
  title: '',
  assigneeId: undefined,
  workType: '',
  priority: '',
  dueTime: '',
  description: '',
})

watch(
  () => query.farmId,
  async (farmId) => {
    query.greenhouseId = ''
    query.plotId = ''
    greenhouseOptions.value = []
    plotOptions.value = []
    if (farmId) {
      const res = await getGreenhouseListByFarmApi(Number(farmId))
      greenhouseOptions.value = res.data || []
    }
  },
)

watch(
  () => query.greenhouseId,
  async (greenhouseId) => {
    query.plotId = ''
    plotOptions.value = []
    if (greenhouseId) {
      const res = await getPlotListByGreenhouseApi(Number(greenhouseId))
      plotOptions.value = res.data || []
    }
  },
)

watch(timeRange, (range) => {
  query.startTime = range?.[0] || ''
  query.endTime = range?.[1] || ''
})

async function loadOptions() {
  farmOptions.value = await loadFarmOptions()
  const [diseaseRes, workOrderOptionRes, userRes] = await Promise.all([
    getEnabledDiseaseApi(),
    getWorkOrderOptionsApi(),
    getUserPageApi({ pageNum: 1, pageSize: 100, status: 1 }),
  ])
  diseaseOptions.value = diseaseRes.data || []
  workOrderOptions.value = workOrderOptionRes.data
  userOptions.value = userRes.data.records || []
}

async function fetchList() {
  loading.value = true
  try {
    const result = await getRecordPageApi({ ...query })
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
  query.diseaseId = ''
  query.severity = ''
  query.status = ''
  query.startTime = ''
  query.endTime = ''
  timeRange.value = null
  query.pageNum = 1
  greenhouseOptions.value = []
  plotOptions.value = []
  fetchList()
}

function openDetail(row: DiagnosisRecordVO) {
  detailRecordId.value = row.id
  detailVisible.value = true
}

function resetDispatchForm() {
  dispatchSuggestion.value = null
  Object.assign(dispatchForm, {
    title: '',
    assigneeId: undefined,
    workType: '',
    priority: '',
    dueTime: '',
    description: '',
  })
}

async function openDispatch(row: DiagnosisRecordVO) {
  dispatchRecord.value = row
  resetDispatchForm()
  dispatchVisible.value = true
  dispatchLoading.value = true
  try {
    const result = await getDiagnosisWorkOrderSuggestionApi(row.id)
    dispatchSuggestion.value = result.data
    Object.assign(dispatchForm, {
      title: result.data.title,
      assigneeId: undefined,
      workType: result.data.workType,
      priority: result.data.priority,
      dueTime: toDateTimeValue(result.data.dueTime),
      description: result.data.description,
    })
  } finally {
    dispatchLoading.value = false
  }
}

async function submitDispatch() {
  if (!dispatchRecord.value) return
  if (!dispatchForm.title?.trim() || !dispatchForm.description?.trim()) {
    ElMessage.warning('请填写工单标题和任务说明')
    return
  }
  dispatchSubmitting.value = true
  try {
    await createWorkOrderFromDiagnosisApi(dispatchRecord.value.id, cleanDispatchPayload())
    ElMessage.success('诊断处置工单已生成')
    dispatchVisible.value = false
    fetchList()
  } finally {
    dispatchSubmitting.value = false
  }
}

function cleanDispatchPayload(): WorkOrderFromDiagnosisForm {
  const payload: WorkOrderFromDiagnosisForm = {}
  if (dispatchForm.title?.trim()) payload.title = dispatchForm.title.trim()
  if (dispatchForm.assigneeId) payload.assigneeId = dispatchForm.assigneeId
  if (dispatchForm.workType) payload.workType = dispatchForm.workType
  if (dispatchForm.priority) payload.priority = dispatchForm.priority
  if (dispatchForm.dueTime) payload.dueTime = dispatchForm.dueTime
  if (dispatchForm.description?.trim()) payload.description = dispatchForm.description.trim()
  return payload
}

function optionLabel(options: Array<{ label: string; value: string }>, value?: string) {
  return options.find((item) => item.value === value)?.label || value || '-'
}

function toDateTimeValue(value?: string) {
  if (!value) return ''
  return value.replace(' ', 'T').slice(0, 19)
}

function canDispatch(row: DiagnosisRecordVO) {
  return row.status !== 'REVIEW_REJECTED'
}

async function handleDelete(row: DiagnosisRecordVO) {
  await ElMessageBox.confirm(`确定删除诊断记录「${row.recordNo}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })
  await deleteRecordApi(row.id)
  ElMessage.success('删除成功')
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
  await loadOptions()
  await fetchList()
})
</script>

<template>
  <div class="diagnosis-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">诊断记录管理</h2>
          <p class="page-desc">查询全部 AI 诊断记录，查看图片、诊断结果与审核流程。</p>
        </div>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="记录编号/备注" clearable style="width: 170px" />
        </el-form-item>
        <el-form-item label="所属农场">
          <el-select v-model="query.farmId" placeholder="全部农场" clearable style="width: 160px">
            <el-option v-for="farm in farmOptions" :key="farm.id" :label="farm.farmName" :value="farm.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属温室">
          <el-select v-model="query.greenhouseId" placeholder="全部温室" clearable style="width: 160px" :disabled="!query.farmId">
            <el-option v-for="item in greenhouseOptions" :key="item.id" :label="item.greenhouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属地块">
          <el-select v-model="query.plotId" placeholder="全部地块" clearable style="width: 160px" :disabled="!query.greenhouseId">
            <el-option v-for="item in plotOptions" :key="item.id" :label="item.plotName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="病害类别">
          <el-select v-model="query.diseaseId" placeholder="全部病害" clearable filterable style="width: 160px">
            <el-option v-for="item in diseaseOptions" :key="item.id" :label="item.diseaseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select v-model="query.severity" placeholder="全部程度" clearable style="width: 130px">
            <el-option v-for="item in SEVERITY_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option v-for="item in DIAGNOSIS_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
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
        <el-table-column prop="recordNo" label="记录编号" min-width="160" fixed />
        <el-table-column label="区域信息" min-width="200">
          <template #default="{ row }">
            <div class="area-cell">
              <span>{{ row.farmName || '-' }}</span>
              <span class="area-sub">{{ row.greenhouseName || '-' }} / {{ row.plotName || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="aiDiseaseName" label="AI 病害" min-width="120">
          <template #default="{ row }">{{ row.aiDiseaseName || '-' }}</template>
        </el-table-column>
        <el-table-column label="AI 置信度" width="110" align="center">
          <template #default="{ row }">
            <span v-if="row.aiConfidence != null">{{ toConfidencePercent(row.aiConfidence) }}%</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="finalDiseaseName" label="最终病害" min-width="120">
          <template #default="{ row }">{{ row.finalDiseaseName || '-' }}</template>
        </el-table-column>
        <el-table-column label="严重程度" width="100" align="center">
          <template #default="{ row }"><SeverityTag :severity="row.finalSeverity || row.aiSeverity" /></template>
        </el-table-column>
        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }"><DiagnosisStatusTag :status="row.status" /></template>
        </el-table-column>
        <el-table-column prop="uploaderName" label="上传人" width="110">
          <template #default="{ row }">{{ row.uploaderName || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link type="success" :disabled="!canDispatch(row)" @click="openDispatch(row)">生成工单</el-button>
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

    <el-dialog v-model="dispatchVisible" title="生成处置工单" width="720px" destroy-on-close>
      <el-skeleton v-if="dispatchLoading" :rows="7" animated />
      <template v-else>
        <el-alert
          v-if="dispatchSuggestion"
          :title="`${dispatchSuggestion.diagnosisRecordNo || '-'}：${dispatchSuggestion.diseaseName || '-'}`"
          type="info"
          :closable="false"
          style="margin-bottom: 16px"
        />
        <el-descriptions v-if="dispatchSuggestion" :column="2" border style="margin-bottom: 16px">
          <el-descriptions-item label="生产区域" :span="2">
            {{ dispatchSuggestion.farmName || '-' }} / {{ dispatchSuggestion.greenhouseName || '-' }} /
            {{ dispatchSuggestion.plotName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="作物批次">{{ dispatchSuggestion.batchCode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="严重程度">{{ dispatchSuggestion.severity || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-form label-width="100px">
          <el-form-item label="工单标题" required>
            <el-input v-model="dispatchForm.title" maxlength="120" show-word-limit />
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="任务类型">
                <el-select v-model="dispatchForm.workType" style="width: 100%">
                  <el-option
                    v-for="item in workOrderOptions.workTypes"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="优先级">
                <el-select v-model="dispatchForm.priority" style="width: 100%">
                  <el-option
                    v-for="item in workOrderOptions.priorities"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="负责人">
                <el-select v-model="dispatchForm.assigneeId" placeholder="可后续分派" clearable filterable style="width: 100%">
                  <el-option v-for="user in userOptions" :key="user.id" :label="user.nickname || user.username" :value="user.id" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="计划完成">
                <el-date-picker
                  v-model="dispatchForm.dueTime"
                  type="datetime"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  placeholder="请选择计划完成时间"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="任务说明" required>
            <el-input v-model="dispatchForm.description" type="textarea" :rows="7" maxlength="1000" show-word-limit />
          </el-form-item>
          <el-alert
            :title="`默认类型：${optionLabel(workOrderOptions.workTypes, dispatchSuggestion?.workType)}；默认优先级：${optionLabel(workOrderOptions.priorities, dispatchSuggestion?.priority)}`"
            type="success"
            :closable="false"
          />
        </el-form>
      </template>
      <template #footer>
        <el-button @click="dispatchVisible = false">取消</el-button>
        <el-button type="primary" :loading="dispatchSubmitting" :disabled="dispatchLoading" @click="submitDispatch">
          确认生成工单
        </el-button>
      </template>
    </el-dialog>

    <DiagnosisDetailDialog v-model="detailVisible" :record-id="detailRecordId" />
  </div>
</template>

<style scoped lang="scss">
.diagnosis-page {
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
</style>
