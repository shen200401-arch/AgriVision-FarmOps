<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DocumentAdd, Refresh, Search } from '@element-plus/icons-vue'
import {
  createKnowledgeArticleApi,
  deleteKnowledgeArticleApi,
  getKnowledgeArticleDetailApi,
  getKnowledgeArticleOptionsApi,
  getKnowledgeArticlePageApi,
  updateKnowledgeArticleApi,
  updateKnowledgeArticlePublishStatusApi,
} from '@/api/knowledge'
import { getEnabledDiseaseApi } from '@/api/diagnosis'
import { formatDateTime } from '@/utils/format'
import type { DiseaseCategoryVO } from '@/types/diagnosis'
import type {
  KnowledgeArticleForm,
  KnowledgeArticleOptions,
  KnowledgeArticlePageQuery,
  KnowledgeArticleVO,
} from '@/types/knowledge'
import { labelOf, PUBLISH_STATUS_TAG, SEVERITY_TAG } from '@/types/knowledge'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const records = ref<KnowledgeArticleVO[]>([])
const total = ref(0)
const detail = ref<KnowledgeArticleVO | null>(null)
const diseases = ref<DiseaseCategoryVO[]>([])
const options = ref<KnowledgeArticleOptions>({
  sourceTypes: [],
  publishStatuses: [],
  growthStages: [],
  severityLevels: [],
})

const query = reactive<KnowledgeArticlePageQuery>({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  diseaseId: '',
  applicableStage: '',
  severityLevel: '',
  sourceType: '',
  publishStatus: '',
})

const form = reactive<KnowledgeArticleForm>({
  articleCode: '',
  title: '',
  diseaseId: undefined,
  cropName: '',
  applicableStage: '',
  severityLevel: '',
  sourceType: '',
  publishStatus: '',
  summary: '',
  symptomKeywords: '',
  causeAnalysis: '',
  preventionMeasures: '',
  treatmentPlan: '',
  medicationAdvice: '',
  farmingAdvice: '',
  referenceSource: '',
  sourceUrl: '',
  authorName: '',
  sortOrder: 0,
})

const editingId = ref<number>()

const rules: FormRules = {
  articleCode: [{ required: true, message: '请输入文章编码', trigger: 'blur' }],
  title: [{ required: true, message: '请输入文章标题', trigger: 'blur' }],
  diseaseId: [{ required: true, message: '请选择关联病害', trigger: 'change' }],
  cropName: [{ required: true, message: '请输入作物名称', trigger: 'blur' }],
  applicableStage: [{ required: true, message: '请选择适用生育阶段', trigger: 'change' }],
  severityLevel: [{ required: true, message: '请选择严重程度', trigger: 'change' }],
  sourceType: [{ required: true, message: '请选择资料来源类型', trigger: 'change' }],
  publishStatus: [{ required: true, message: '请选择发布状态', trigger: 'change' }],
  summary: [{ required: true, message: '请输入摘要', trigger: 'blur' }],
  preventionMeasures: [{ required: true, message: '请输入预防措施', trigger: 'blur' }],
  treatmentPlan: [{ required: true, message: '请输入处置方案', trigger: 'blur' }],
}

function optionLabel(list: Array<{ label: string; value: string }>, value?: string) {
  return labelOf(list, value)
}

async function loadOptions() {
  const [optionResult, diseaseResult] = await Promise.all([
    getKnowledgeArticleOptionsApi(),
    getEnabledDiseaseApi(),
  ])
  options.value = optionResult.data
  diseases.value = diseaseResult.data
}

async function loadPage() {
  loading.value = true
  try {
    const result = await getKnowledgeArticlePageApi(query)
    records.value = result.data.records
    total.value = result.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadPage()
}

function handleReset() {
  Object.assign(query, {
    pageNum: 1,
    pageSize: 10,
    keyword: '',
    diseaseId: '',
    applicableStage: '',
    severityLevel: '',
    sourceType: '',
    publishStatus: '',
  })
  loadPage()
}

function resetForm() {
  Object.assign(form, {
    articleCode: '',
    title: '',
    diseaseId: undefined,
    cropName: '',
    applicableStage: options.value.growthStages[0]?.value || '',
    severityLevel: options.value.severityLevels[0]?.value || '',
    sourceType: options.value.sourceTypes[0]?.value || '',
    publishStatus: options.value.publishStatuses[0]?.value || '',
    summary: '',
    symptomKeywords: '',
    causeAnalysis: '',
    preventionMeasures: '',
    treatmentPlan: '',
    medicationAdvice: '',
    farmingAdvice: '',
    referenceSource: '',
    sourceUrl: '',
    authorName: '',
    sortOrder: 0,
  })
  editingId.value = undefined
  formRef.value?.clearValidate()
}

function openCreateDialog() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

function openEditDialog(row: KnowledgeArticleVO) {
  isEdit.value = true
  editingId.value = row.id
  Object.assign(form, {
    articleCode: row.articleCode,
    title: row.title,
    diseaseId: row.diseaseId,
    cropName: row.cropName,
    applicableStage: row.applicableStage,
    severityLevel: row.severityLevel,
    sourceType: row.sourceType,
    publishStatus: row.publishStatus,
    summary: row.summary,
    symptomKeywords: row.symptomKeywords || '',
    causeAnalysis: row.causeAnalysis || '',
    preventionMeasures: row.preventionMeasures,
    treatmentPlan: row.treatmentPlan,
    medicationAdvice: row.medicationAdvice || '',
    farmingAdvice: row.farmingAdvice || '',
    referenceSource: row.referenceSource || '',
    sourceUrl: row.sourceUrl || '',
    authorName: row.authorName || '',
    sortOrder: row.sortOrder || 0,
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value && editingId.value) {
      await updateKnowledgeArticleApi(editingId.value, form)
      ElMessage.success('文章已更新')
    } else {
      await createKnowledgeArticleApi(form)
      ElMessage.success('文章已新增')
    }
    dialogVisible.value = false
    await loadPage()
  } finally {
    submitting.value = false
  }
}

async function openDetail(row: KnowledgeArticleVO) {
  const result = await getKnowledgeArticleDetailApi(row.id)
  detail.value = result.data
  detailVisible.value = true
  row.viewCount = result.data.viewCount
}

async function handlePublishStatus(row: KnowledgeArticleVO, publishStatus: string) {
  if (row.publishStatus === publishStatus) return
  await updateKnowledgeArticlePublishStatusApi(row.id, publishStatus)
  ElMessage.success('发布状态已更新')
  await loadPage()
}

async function handleDelete(row: KnowledgeArticleVO) {
  await ElMessageBox.confirm(`确认删除知识库文章「${row.title}」吗？`, '删除确认', {
    type: 'warning',
  })
  await deleteKnowledgeArticleApi(row.id)
  ElMessage.success('文章已删除')
  await loadPage()
}

onMounted(async () => {
  await loadOptions()
  await loadPage()
})
</script>

<template>
  <div class="knowledge-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">病害知识库</h2>
          <p class="page-desc">沉淀番茄病害识别、防治方案和专家经验，为 AI 诊断结果和农事工单提供依据。</p>
        </div>
        <el-button type="primary" :icon="DocumentAdd" @click="openCreateDialog">新增文章</el-button>
      </div>

      <el-form class="search-form" :model="query" label-width="86px">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="编码/标题/摘要/症状" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="关联病害">
          <el-select v-model="query.diseaseId" placeholder="全部病害" clearable filterable>
            <el-option v-for="item in diseases" :key="item.id" :label="item.diseaseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="生育阶段">
          <el-select v-model="query.applicableStage" placeholder="全部阶段" clearable>
            <el-option v-for="item in options.growthStages" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select v-model="query.severityLevel" placeholder="全部程度" clearable>
            <el-option v-for="item in options.severityLevels" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源类型">
          <el-select v-model="query.sourceType" placeholder="全部来源" clearable>
            <el-option v-for="item in options.sourceTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布状态">
          <el-select v-model="query.publishStatus" placeholder="全部状态" clearable>
            <el-option v-for="item in options.publishStatuses" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item class="search-actions" label-width="0">
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <el-table v-loading="loading" :data="records">
        <el-table-column prop="articleCode" label="文章编码" min-width="150" />
        <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="diseaseName" label="关联病害" min-width="150" />
        <el-table-column label="阶段" width="120">
          <template #default="{ row }">{{ optionLabel(options.growthStages, row.applicableStage) }}</template>
        </el-table-column>
        <el-table-column label="严重程度" width="110">
          <template #default="{ row }">
            <el-tag :type="SEVERITY_TAG[row.severityLevel] || 'info'" effect="plain">
              {{ optionLabel(options.severityLevels, row.severityLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="来源" width="120">
          <template #default="{ row }">{{ optionLabel(options.sourceTypes, row.sourceType) }}</template>
        </el-table-column>
        <el-table-column label="发布状态" width="140">
          <template #default="{ row }">
            <el-select
              :model-value="row.publishStatus"
              size="small"
              @change="(value: string) => handlePublishStatus(row, value)"
            >
              <el-option
                v-for="item in options.publishStatuses"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="90" />
        <el-table-column label="更新时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.updateTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="loadPage"
          @current-change="loadPage"
        />
      </div>
    </section>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑知识库文章' : '新增知识库文章'" width="960px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <div class="form-grid">
          <el-form-item label="文章编码" prop="articleCode">
            <el-input v-model="form.articleCode" placeholder="例如 KB-TOM-EB-002" />
          </el-form-item>
          <el-form-item label="文章标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入文章标题" />
          </el-form-item>
          <el-form-item label="关联病害" prop="diseaseId">
            <el-select v-model="form.diseaseId" placeholder="请选择关联病害" filterable>
              <el-option v-for="item in diseases" :key="item.id" :label="item.diseaseName" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="作物名称" prop="cropName">
            <el-input v-model="form.cropName" placeholder="例如 番茄" />
          </el-form-item>
          <el-form-item label="生育阶段" prop="applicableStage">
            <el-select v-model="form.applicableStage" placeholder="请选择生育阶段">
              <el-option v-for="item in options.growthStages" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="严重程度" prop="severityLevel">
            <el-select v-model="form.severityLevel" placeholder="请选择严重程度">
              <el-option v-for="item in options.severityLevels" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="资料来源" prop="sourceType">
            <el-select v-model="form.sourceType" placeholder="请选择资料来源">
              <el-option v-for="item in options.sourceTypes" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="发布状态" prop="publishStatus">
            <el-select v-model="form.publishStatus" placeholder="请选择发布状态">
              <el-option v-for="item in options.publishStatuses" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="维护人">
            <el-input v-model="form.authorName" placeholder="请输入维护人" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
          </el-form-item>
        </div>

        <el-form-item label="摘要" prop="summary">
          <el-input v-model="form.summary" type="textarea" :rows="2" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="症状关键词">
          <el-input v-model="form.symptomKeywords" placeholder="多个关键词用逗号分隔" />
        </el-form-item>
        <el-form-item label="成因分析">
          <el-input v-model="form.causeAnalysis" type="textarea" :rows="3" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="预防措施" prop="preventionMeasures">
          <el-input v-model="form.preventionMeasures" type="textarea" :rows="3" maxlength="1500" show-word-limit />
        </el-form-item>
        <el-form-item label="处置方案" prop="treatmentPlan">
          <el-input v-model="form.treatmentPlan" type="textarea" :rows="3" maxlength="1500" show-word-limit />
        </el-form-item>
        <el-form-item label="用药建议">
          <el-input v-model="form.medicationAdvice" type="textarea" :rows="2" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="农艺建议">
          <el-input v-model="form.farmingAdvice" type="textarea" :rows="2" maxlength="1000" show-word-limit />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="参考来源">
            <el-input v-model="form.referenceSource" placeholder="例如 extension / expert practice" />
          </el-form-item>
          <el-form-item label="来源链接">
            <el-input v-model="form.sourceUrl" placeholder="https://..." />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="知识库文章详情" size="48%">
      <template v-if="detail">
        <div class="detail-title">
          <h3>{{ detail.title }}</h3>
          <el-tag :type="PUBLISH_STATUS_TAG[detail.publishStatus] || 'info'">
            {{ optionLabel(options.publishStatuses, detail.publishStatus) }}
          </el-tag>
        </div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="文章编码">{{ detail.articleCode }}</el-descriptions-item>
          <el-descriptions-item label="关联病害">{{ detail.diseaseName }}</el-descriptions-item>
          <el-descriptions-item label="作物名称">{{ detail.cropName }}</el-descriptions-item>
          <el-descriptions-item label="生育阶段">{{ optionLabel(options.growthStages, detail.applicableStage) }}</el-descriptions-item>
          <el-descriptions-item label="严重程度">
            {{ optionLabel(options.severityLevels, detail.severityLevel) }}
          </el-descriptions-item>
          <el-descriptions-item label="资料来源">{{ optionLabel(options.sourceTypes, detail.sourceType) }}</el-descriptions-item>
          <el-descriptions-item label="维护人">{{ detail.authorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="浏览次数">{{ detail.viewCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="参考来源" :span="2">{{ detail.referenceSource || '-' }}</el-descriptions-item>
          <el-descriptions-item label="来源链接" :span="2">
            <a v-if="detail.sourceUrl" :href="detail.sourceUrl" target="_blank" rel="noreferrer">
              {{ detail.sourceUrl }}
            </a>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>

        <div class="article-section">
          <h4>摘要</h4>
          <p>{{ detail.summary }}</p>
        </div>
        <div class="article-section">
          <h4>症状关键词</h4>
          <p>{{ detail.symptomKeywords || '-' }}</p>
        </div>
        <div class="article-section">
          <h4>成因分析</h4>
          <p>{{ detail.causeAnalysis || '-' }}</p>
        </div>
        <div class="article-section">
          <h4>预防措施</h4>
          <p>{{ detail.preventionMeasures }}</p>
        </div>
        <div class="article-section">
          <h4>处置方案</h4>
          <p>{{ detail.treatmentPlan }}</p>
        </div>
        <div class="article-section">
          <h4>用药建议</h4>
          <p>{{ detail.medicationAdvice || '-' }}</p>
        </div>
        <div class="article-section">
          <h4>农艺建议</h4>
          <p>{{ detail.farmingAdvice || '-' }}</p>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped lang="scss">
.knowledge-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.search-form {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  column-gap: 18px;

  :deep(.el-form-item) {
    margin-bottom: 16px;
  }

  :deep(.el-select) {
    width: 100%;
  }
}

.search-actions {
  display: flex;
  justify-content: flex-end;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 20px;

  :deep(.el-select) {
    width: 100%;
  }
}

.detail-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;

  h3 {
    margin: 0;
    font-size: 20px;
  }
}

.article-section {
  margin-top: 18px;
  padding: 16px;
  border: 1px solid var(--av-border);
  border-radius: 10px;
  background: #fbfdfc;

  h4 {
    margin: 0 0 8px;
    font-size: 15px;
  }

  p {
    margin: 0;
    color: var(--av-text-secondary);
    line-height: 1.75;
    white-space: pre-wrap;
  }
}

@media (max-width: 1200px) {
  .search-form,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .page-header {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
