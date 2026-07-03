<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  createDiseaseApi,
  deleteDiseaseApi,
  getDiseaseDetailApi,
  getDiseasePageApi,
  updateDiseaseApi,
  updateDiseaseStatusApi,
} from '@/api/diagnosis'
import type { DiseaseCategoryForm, DiseaseCategoryVO } from '@/types/diagnosis'
import {
  DISEASE_TYPE_OPTIONS,
  DISEASE_TYPE_TAG,
  SEVERITY_OPTIONS,
  labelOf,
} from '@/types/diagnosis'
import { formatDateTime } from '@/utils/format'
import SeverityTag from '../components/SeverityTag.vue'

const loading = ref(false)
const tableData = ref<DiseaseCategoryVO[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  diseaseType: '',
  severityLevel: '',
  status: '' as number | '',
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增病害类别')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)

const defaultForm = (): DiseaseCategoryForm => ({
  diseaseName: '',
  diseaseCode: '',
  diseaseType: 'FUNGAL',
  symptomDescription: '',
  preventionAdvice: '',
  severityLevel: 'MEDIUM',
  status: 1,
  sortOrder: 0,
})

const form = reactive<DiseaseCategoryForm>(defaultForm())

const rules: FormRules = {
  diseaseName: [
    { required: true, message: '请输入病害名称', trigger: 'blur' },
    { max: 100, message: '名称长度不能超过 100', trigger: 'blur' },
  ],
  diseaseCode: [
    { required: true, message: '请输入病害编码', trigger: 'blur' },
    {
      pattern: /^[A-Z][A-Z0-9_]{1,49}$/,
      message: '编码须为 2-50 位大写字母、数字或下划线，且以字母开头',
      trigger: 'blur',
    },
  ],
  diseaseType: [{ required: true, message: '请选择病害类型', trigger: 'change' }],
  severityLevel: [{ required: true, message: '请选择默认严重程度', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

async function fetchList() {
  loading.value = true
  try {
    const result = await getDiseasePageApi({ ...query })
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
  query.diseaseType = ''
  query.severityLevel = ''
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
  dialogTitle.value = '新增病害类别'
  dialogVisible.value = true
}

async function openEditDialog(row: DiseaseCategoryVO) {
  resetForm()
  dialogTitle.value = '编辑病害类别'
  editingId.value = row.id
  dialogVisible.value = true

  const result = await getDiseaseDetailApi(row.id)
  const detail = result.data
  form.diseaseName = detail.diseaseName
  form.diseaseCode = detail.diseaseCode
  form.diseaseType = detail.diseaseType
  form.symptomDescription = detail.symptomDescription || ''
  form.preventionAdvice = detail.preventionAdvice || ''
  form.severityLevel = detail.severityLevel
  form.status = detail.status
  form.sortOrder = detail.sortOrder ?? 0
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await updateDiseaseApi(editingId.value, payload)
      ElMessage.success('病害类别更新成功')
    } else {
      await createDiseaseApi(payload)
      ElMessage.success('病害类别创建成功')
    }
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: DiseaseCategoryVO) {
  await ElMessageBox.confirm(`确定删除病害类别「${row.diseaseName}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })
  await deleteDiseaseApi(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

async function handleToggleStatus(row: DiseaseCategoryVO) {
  const nextStatus = row.status === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '禁用'

  await ElMessageBox.confirm(`确定${actionText}病害类别「${row.diseaseName}」吗？`, '状态变更', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  })

  await updateDiseaseStatusApi(row.id, nextStatus)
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

onMounted(fetchList)
</script>

<template>
  <div class="diagnosis-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">病害类别管理</h2>
          <p class="page-desc">维护番茄病害类别库，供 AI 诊断与专家审核引用。</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">新增病害类别</el-button>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="名称/编码" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="病害类型">
          <el-select v-model="query.diseaseType" placeholder="全部类型" clearable style="width: 140px">
            <el-option v-for="item in DISEASE_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select v-model="query.severityLevel" placeholder="全部程度" clearable style="width: 140px">
            <el-option v-for="item in SEVERITY_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px">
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
        <el-table-column prop="diseaseName" label="病害名称" min-width="130" />
        <el-table-column prop="diseaseCode" label="病害编码" min-width="130" />
        <el-table-column label="病害类型" width="110">
          <template #default="{ row }">
            <el-tag :type="DISEASE_TYPE_TAG[row.diseaseType] || 'info'">
              {{ labelOf(DISEASE_TYPE_OPTIONS, row.diseaseType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="symptomDescription" label="症状描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="preventionAdvice" label="防治建议" min-width="180" show-overflow-tooltip />
        <el-table-column label="严重程度" width="100" align="center">
          <template #default="{ row }"><SeverityTag :severity="row.severityLevel" /></template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="108px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="病害名称" prop="diseaseName">
              <el-input v-model="form.diseaseName" placeholder="如 早疫病" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="病害编码" prop="diseaseCode">
              <el-input v-model="form.diseaseCode" placeholder="如 EARLY_BLIGHT" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="病害类型" prop="diseaseType">
              <el-select v-model="form.diseaseType" placeholder="请选择病害类型" style="width: 100%">
                <el-option v-for="item in DISEASE_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="严重程度" prop="severityLevel">
              <el-select v-model="form.severityLevel" placeholder="请选择严重程度" style="width: 100%">
                <el-option v-for="item in SEVERITY_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number v-model="form.sortOrder" :min="0" :max="9999" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="症状描述">
          <el-input v-model="form.symptomDescription" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="描述该病害的典型症状" />
        </el-form-item>
        <el-form-item label="防治建议">
          <el-input v-model="form.preventionAdvice" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="给出防治与处理建议" />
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

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
