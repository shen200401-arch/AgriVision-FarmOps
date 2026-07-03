<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import {
  correctRecordApi,
  getEnabledDiseaseApi,
  getRecordPageApi,
  reviewRecordApi,
} from '@/api/diagnosis'
import type {
  DiagnosisCorrectionForm,
  DiagnosisRecordVO,
  DiagnosisReviewForm,
  DiseaseCategoryVO,
} from '@/types/diagnosis'
import { SEVERITY_OPTIONS, toConfidencePercent } from '@/types/diagnosis'
import { formatDateTime } from '@/utils/format'
import SeverityTag from '../components/SeverityTag.vue'
import DiagnosisDetailDialog from '../components/DiagnosisDetailDialog.vue'

const loading = ref(false)
const tableData = ref<DiagnosisRecordVO[]>([])
const total = ref(0)
const diseaseOptions = ref<DiseaseCategoryVO[]>([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: 'REVIEW_PENDING',
})

const detailVisible = ref(false)
const detailRecordId = ref<number | null>(null)

// ---------- 审核（通过/驳回）----------
const reviewVisible = ref(false)
const reviewMode = ref<'PASSED' | 'REJECTED'>('PASSED')
const reviewSubmitting = ref(false)
const reviewFormRef = ref<FormInstance>()
const currentRecord = ref<DiagnosisRecordVO | null>(null)

const defaultReviewForm = (): DiagnosisReviewForm => ({
  reviewResult: 'PASSED',
  correctedDiseaseId: undefined,
  correctedSeverity: '',
  correctedSuggestion: '',
  reviewComment: '',
})
const reviewForm = reactive<DiagnosisReviewForm>(defaultReviewForm())

const reviewRules: FormRules = {
  reviewComment: [{ required: true, message: '请填写驳回原因', trigger: 'blur' }],
}

// ---------- 人工修正 ----------
const correctVisible = ref(false)
const correctSubmitting = ref(false)
const correctFormRef = ref<FormInstance>()

const defaultCorrectForm = (): DiagnosisCorrectionForm => ({
  diseaseId: undefined,
  severity: '',
  suggestion: '',
  comment: '',
})
const correctForm = reactive<DiagnosisCorrectionForm>(defaultCorrectForm())

const correctRules: FormRules = {
  diseaseId: [{ required: true, message: '请选择病害类别', trigger: 'change' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }],
  suggestion: [{ required: true, message: '请填写处理建议', trigger: 'blur' }],
}

async function loadDiseases() {
  const res = await getEnabledDiseaseApi()
  diseaseOptions.value = res.data || []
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
  query.status = 'REVIEW_PENDING'
  query.pageNum = 1
  fetchList()
}

function openDetail(row: DiagnosisRecordVO) {
  detailRecordId.value = row.id
  detailVisible.value = true
}

function openReview(row: DiagnosisRecordVO, mode: 'PASSED' | 'REJECTED') {
  currentRecord.value = row
  reviewMode.value = mode
  Object.assign(reviewForm, defaultReviewForm())
  reviewForm.reviewResult = mode
  reviewFormRef.value?.clearValidate()
  reviewVisible.value = true
}

async function submitReview() {
  if (reviewMode.value === 'REJECTED') {
    const valid = await reviewFormRef.value?.validate().catch(() => false)
    if (!valid) return
  }
  if (!currentRecord.value) return

  reviewSubmitting.value = true
  try {
    const payload: DiagnosisReviewForm = { reviewResult: reviewMode.value }
    if (reviewMode.value === 'PASSED') {
      // 可选附带修正
      if (reviewForm.correctedDiseaseId) payload.correctedDiseaseId = reviewForm.correctedDiseaseId
      if (reviewForm.correctedSeverity) payload.correctedSeverity = reviewForm.correctedSeverity
      if (reviewForm.correctedSuggestion) payload.correctedSuggestion = reviewForm.correctedSuggestion
      if (reviewForm.reviewComment) payload.reviewComment = reviewForm.reviewComment
    } else {
      payload.reviewComment = reviewForm.reviewComment
    }
    await reviewRecordApi(currentRecord.value.id, payload)
    ElMessage.success(reviewMode.value === 'PASSED' ? '审核通过' : '已驳回')
    reviewVisible.value = false
    fetchList()
  } finally {
    reviewSubmitting.value = false
  }
}

function openCorrect(row: DiagnosisRecordVO) {
  currentRecord.value = row
  Object.assign(correctForm, defaultCorrectForm())
  // 预填 AI 结果，便于专家在此基础上修正
  correctForm.severity = row.aiSeverity || ''
  correctForm.suggestion = row.aiSuggestion || ''
  correctFormRef.value?.clearValidate()
  correctVisible.value = true
}

async function submitCorrect() {
  const valid = await correctFormRef.value?.validate().catch(() => false)
  if (!valid || !currentRecord.value) return

  correctSubmitting.value = true
  try {
    await correctRecordApi(currentRecord.value.id, { ...correctForm })
    ElMessage.success('人工修正成功')
    correctVisible.value = false
    fetchList()
  } finally {
    correctSubmitting.value = false
  }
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
  await loadDiseases()
  await fetchList()
})
</script>

<template>
  <div class="diagnosis-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">专家审核管理</h2>
          <p class="page-desc">审核 AI 诊断结果，支持通过、驳回与人工修正。</p>
        </div>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="记录编号/备注" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="状态" style="width: 150px">
            <el-option label="待专家审核" value="REVIEW_PENDING" />
            <el-option label="审核驳回" value="REVIEW_REJECTED" />
            <el-option label="审核通过" value="REVIEW_PASSED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="recordNo" label="记录编号" min-width="160" fixed />
        <el-table-column label="图片" width="80" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">查看</el-button>
          </template>
        </el-table-column>
        <el-table-column label="区域信息" min-width="180">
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
        <el-table-column label="严重程度" width="100" align="center">
          <template #default="{ row }"><SeverityTag :severity="row.aiSeverity" /></template>
        </el-table-column>
        <el-table-column label="上传时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link type="success" @click="openReview(row, 'PASSED')">通过</el-button>
            <el-button link type="danger" @click="openReview(row, 'REJECTED')">驳回</el-button>
            <el-button link type="warning" @click="openCorrect(row)">修正</el-button>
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

    <!-- 审核弹窗 -->
    <el-dialog
      v-model="reviewVisible"
      :title="reviewMode === 'PASSED' ? '审核通过' : '审核驳回'"
      width="560px"
      destroy-on-close
    >
      <el-form ref="reviewFormRef" :model="reviewForm" :rules="reviewRules" label-width="100px">
        <el-alert
          v-if="currentRecord"
          :title="`记录 ${currentRecord.recordNo}｜AI 病害：${currentRecord.aiDiseaseName || '-'}`"
          type="info"
          :closable="false"
          style="margin-bottom: 16px"
        />

        <template v-if="reviewMode === 'PASSED'">
          <el-divider content-position="left">可选：附带修正</el-divider>
          <el-form-item label="修正病害">
            <el-select v-model="reviewForm.correctedDiseaseId" placeholder="不修正可留空" clearable filterable style="width: 100%">
              <el-option v-for="item in diseaseOptions" :key="item.id" :label="item.diseaseName" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="修正严重程度">
            <el-select v-model="reviewForm.correctedSeverity" placeholder="不修正可留空" clearable style="width: 100%">
              <el-option v-for="item in SEVERITY_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="修正建议">
            <el-input v-model="reviewForm.correctedSuggestion" type="textarea" :rows="2" maxlength="1000" placeholder="不修正可留空" />
          </el-form-item>
          <el-form-item label="审核意见">
            <el-input v-model="reviewForm.reviewComment" type="textarea" :rows="2" maxlength="1000" placeholder="选填" />
          </el-form-item>
        </template>

        <template v-else>
          <el-form-item label="驳回原因" prop="reviewComment">
            <el-input v-model="reviewForm.reviewComment" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="请填写驳回原因" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button
          :type="reviewMode === 'PASSED' ? 'success' : 'danger'"
          :loading="reviewSubmitting"
          @click="submitReview"
        >
          确定{{ reviewMode === 'PASSED' ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 人工修正弹窗 -->
    <el-dialog v-model="correctVisible" title="人工修正诊断" width="560px" destroy-on-close>
      <el-form ref="correctFormRef" :model="correctForm" :rules="correctRules" label-width="100px">
        <el-alert
          v-if="currentRecord"
          :title="`记录 ${currentRecord.recordNo}｜AI 病害：${currentRecord.aiDiseaseName || '-'}`"
          type="info"
          :closable="false"
          style="margin-bottom: 16px"
        />
        <el-form-item label="病害类别" prop="diseaseId">
          <el-select v-model="correctForm.diseaseId" placeholder="请选择病害类别" filterable style="width: 100%">
            <el-option v-for="item in diseaseOptions" :key="item.id" :label="item.diseaseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度" prop="severity">
          <el-select v-model="correctForm.severity" placeholder="请选择严重程度" style="width: 100%">
            <el-option v-for="item in SEVERITY_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理建议" prop="suggestion">
          <el-input v-model="correctForm.suggestion" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="请填写处理建议" />
        </el-form-item>
        <el-form-item label="修正说明">
          <el-input v-model="correctForm.comment" type="textarea" :rows="2" maxlength="1000" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="correctVisible = false">取消</el-button>
        <el-button type="warning" :loading="correctSubmitting" @click="submitCorrect">确定修正</el-button>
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
