<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  ElMessage,
  type FormInstance,
  type FormRules,
  type UploadFile,
  type UploadProps,
  type UploadRawFile,
  type UploadUserFile,
} from 'element-plus'
import { MagicStick, Plus, Refresh } from '@element-plus/icons-vue'
import {
  getCropBatchListByPlotApi,
  getGreenhouseListByFarmApi,
  getPlotListByGreenhouseApi,
  loadFarmOptions,
} from '@/api/farm'
import type { CropBatchVO, FarmBaseVO, GreenhouseVO, PlotVO } from '@/types/farm'
import { getRecordDetailApi, uploadDiagnosisApi } from '@/api/diagnosis'
import type { DiagnosisDetailVO } from '@/types/diagnosis'
import { toConfidencePercent } from '@/types/diagnosis'
import SeverityTag from '../components/SeverityTag.vue'

const router = useRouter()

const ACCEPTED_TYPES = ['image/jpeg', 'image/png', 'image/webp']
const MAX_SIZE = 10 * 1024 * 1024 // 10MB
const MAX_COUNT = 5

const farmOptions = ref<FarmBaseVO[]>([])
const greenhouseOptions = ref<GreenhouseVO[]>([])
const plotOptions = ref<PlotVO[]>([])
const cropBatchOptions = ref<CropBatchVO[]>([])

const formRef = ref<FormInstance>()
const form = reactive({
  farmId: undefined as number | undefined,
  greenhouseId: undefined as number | undefined,
  plotId: undefined as number | undefined,
  cropBatchId: undefined as number | undefined,
  remark: '',
})

const rules: FormRules = {
  farmId: [{ required: true, message: '请选择所属农场', trigger: 'change' }],
  greenhouseId: [{ required: true, message: '请选择所属温室', trigger: 'change' }],
  plotId: [{ required: true, message: '请选择所属地块', trigger: 'change' }],
}

const fileList = ref<UploadUserFile[]>([])
const diagnosing = ref(false)

// 结果区
const result = ref<DiagnosisDetailVO | null>(null)
const resultRecordId = ref<number | null>(null)

// 图片预览
const previewVisible = ref(false)
const previewUrl = ref('')

async function loadFarms() {
  farmOptions.value = await loadFarmOptions()
}

watch(
  () => form.farmId,
  async (farmId) => {
    form.greenhouseId = undefined
    form.plotId = undefined
    form.cropBatchId = undefined
    greenhouseOptions.value = []
    plotOptions.value = []
    cropBatchOptions.value = []
    if (farmId) {
      const res = await getGreenhouseListByFarmApi(farmId)
      greenhouseOptions.value = res.data || []
    }
  },
)

watch(
  () => form.greenhouseId,
  async (greenhouseId) => {
    form.plotId = undefined
    form.cropBatchId = undefined
    plotOptions.value = []
    cropBatchOptions.value = []
    if (greenhouseId) {
      const res = await getPlotListByGreenhouseApi(greenhouseId)
      plotOptions.value = res.data || []
    }
  },
)

watch(
  () => form.plotId,
  async (plotId) => {
    form.cropBatchId = undefined
    cropBatchOptions.value = []
    if (plotId) {
      const res = await getCropBatchListByPlotApi(plotId)
      cropBatchOptions.value = res.data || []
    }
  },
)

function validateRawFile(file: UploadRawFile): boolean {
  if (!ACCEPTED_TYPES.includes(file.type)) {
    ElMessage.error('仅支持 jpg、jpeg、png、webp 格式的图片')
    return false
  }
  if (file.size > MAX_SIZE) {
    ElMessage.error('单张图片大小不能超过 10MB')
    return false
  }
  return true
}

// 校验失败则将文件从列表中剔除
const handleChange: UploadProps['onChange'] = (uploadFile, uploadFiles) => {
  if (uploadFile.raw && !validateRawFile(uploadFile.raw)) {
    const idx = uploadFiles.indexOf(uploadFile)
    if (idx > -1) uploadFiles.splice(idx, 1)
  }
  fileList.value = uploadFiles
}

const handleExceed: UploadProps['onExceed'] = () => {
  ElMessage.warning(`最多只能上传 ${MAX_COUNT} 张图片`)
}

const handlePreview: UploadProps['onPreview'] = (uploadFile: UploadFile) => {
  previewUrl.value = uploadFile.url || ''
  previewVisible.value = true
}

async function handleDiagnose() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  const files = fileList.value.map((f) => f.raw).filter((f): f is UploadRawFile => Boolean(f))
  if (!files.length) {
    ElMessage.warning('请至少上传一张病害图片')
    return
  }

  diagnosing.value = true
  result.value = null
  try {
    const uploadRes = await uploadDiagnosisApi(
      {
        farmId: form.farmId as number,
        greenhouseId: form.greenhouseId as number,
        plotId: form.plotId as number,
        cropBatchId: form.cropBatchId,
        remark: form.remark || undefined,
      },
      files,
    )
    resultRecordId.value = uploadRes.data
    const detailRes = await getRecordDetailApi(uploadRes.data)
    result.value = detailRes.data
    ElMessage.success('AI 诊断完成')
  } finally {
    diagnosing.value = false
  }
}

function handleResetAll() {
  formRef.value?.resetFields()
  form.farmId = undefined
  form.greenhouseId = undefined
  form.plotId = undefined
  form.cropBatchId = undefined
  form.remark = ''
  fileList.value = []
  result.value = null
  resultRecordId.value = null
}

function goRecords() {
  router.push('/diagnosis/records')
}

onMounted(loadFarms)
</script>

<template>
  <div class="diagnosis-page">
    <!-- AI 特色标题 -->
    <section class="ai-hero">
      <div class="ai-hero-icon">
        <el-icon :size="30"><MagicStick /></el-icon>
      </div>
      <div class="ai-hero-text">
        <h2>AI 智能病害诊断</h2>
        <p>上传番茄叶片或果实图片，AI 自动识别病害类型、严重程度并给出处理建议。</p>
      </div>
    </section>

    <div class="upload-layout">
      <!-- 左：上传表单 -->
      <section class="page-card upload-panel">
        <h3 class="panel-title">诊断信息</h3>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
          <el-form-item label="所属农场" prop="farmId">
            <el-select v-model="form.farmId" placeholder="请选择所属农场" style="width: 100%">
              <el-option v-for="farm in farmOptions" :key="farm.id" :label="farm.farmName" :value="farm.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属温室" prop="greenhouseId">
            <el-select v-model="form.greenhouseId" placeholder="请选择所属温室" style="width: 100%" :disabled="!form.farmId">
              <el-option v-for="item in greenhouseOptions" :key="item.id" :label="item.greenhouseName" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属地块" prop="plotId">
            <el-select v-model="form.plotId" placeholder="请选择所属地块" style="width: 100%" :disabled="!form.greenhouseId">
              <el-option v-for="item in plotOptions" :key="item.id" :label="item.plotName" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="作物批次">
            <el-select v-model="form.cropBatchId" placeholder="可选，选择作物批次" clearable style="width: 100%" :disabled="!form.plotId">
              <el-option v-for="item in cropBatchOptions" :key="item.id" :label="item.batchCode" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="500" show-word-limit placeholder="可填写采集位置、症状观察等" />
          </el-form-item>

          <el-form-item label="病害图片">
            <el-upload
              v-model:file-list="fileList"
              list-type="picture-card"
              :auto-upload="false"
              :limit="MAX_COUNT"
              accept=".jpg,.jpeg,.png,.webp"
              :on-change="handleChange"
              :on-exceed="handleExceed"
              :on-preview="handlePreview"
            >
              <el-icon><Plus /></el-icon>
              <template #tip>
                <div class="upload-tip">支持 jpg / jpeg / png / webp，单张 ≤ 10MB，最多 5 张</div>
              </template>
            </el-upload>
          </el-form-item>
        </el-form>

        <div class="upload-actions">
          <el-button :icon="Refresh" @click="handleResetAll">重置</el-button>
          <el-button type="primary" :icon="MagicStick" :loading="diagnosing" @click="handleDiagnose">
            {{ diagnosing ? 'AI 识别中…' : '开始诊断' }}
          </el-button>
        </div>
      </section>

      <!-- 右：诊断结果 -->
      <section class="page-card result-panel">
        <h3 class="panel-title">AI 诊断结果</h3>

        <div v-if="diagnosing" class="result-placeholder">
          <el-icon class="is-loading" :size="40"><MagicStick /></el-icon>
          <p>AI 正在分析图片，请稍候…</p>
        </div>

        <el-empty v-else-if="!result" description="提交图片后，这里将展示 AI 诊断结果" :image-size="90" />

        <div v-else class="result-content">
          <div class="confidence-block">
            <el-progress
              type="dashboard"
              :percentage="toConfidencePercent(result.aiConfidence)"
              :width="130"
              :color="[
                { color: '#f56c6c', percentage: 50 },
                { color: '#e6a23c', percentage: 75 },
                { color: '#67c23a', percentage: 100 },
              ]"
            >
              <template #default="{ percentage }">
                <span class="confidence-value">{{ percentage }}%</span>
                <span class="confidence-label">置信度</span>
              </template>
            </el-progress>
          </div>

          <el-descriptions :column="1" border>
            <el-descriptions-item label="AI 病害">
              <span class="disease-name">{{ result.aiDiseaseName || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="严重程度">
              <SeverityTag :severity="result.aiSeverity" />
            </el-descriptions-item>
            <el-descriptions-item label="处理建议">{{ result.aiSuggestion || '-' }}</el-descriptions-item>
          </el-descriptions>

          <div v-if="result.images && result.images.length" class="result-images">
            <el-image
              v-for="img in result.images"
              :key="img.id"
              :src="img.fileUrl"
              :preview-src-list="result.images.map((i) => i.fileUrl)"
              :initial-index="result.images.indexOf(img)"
              fit="cover"
              class="result-thumb"
              preview-teleported
            />
          </div>

          <div class="result-actions">
            <el-button type="primary" plain @click="goRecords">查看诊断记录</el-button>
            <el-button @click="handleResetAll">再传一张</el-button>
          </div>
        </div>
      </section>
    </div>

    <el-dialog v-model="previewVisible" title="图片预览" width="520px">
      <img v-if="previewUrl" :src="previewUrl" alt="预览" style="width: 100%" />
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.diagnosis-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.ai-hero {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 22px 26px;
  border-radius: 12px;
  color: #fff;
  background: linear-gradient(120deg, var(--av-primary) 0%, var(--av-primary-light) 100%);
  box-shadow: 0 8px 24px rgba(47, 158, 68, 0.25);

  .ai-hero-icon {
    width: 60px;
    height: 60px;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.2);
  }

  h2 {
    margin: 0 0 6px;
    font-size: 20px;
  }

  p {
    margin: 0;
    font-size: 13px;
    opacity: 0.9;
  }
}

.upload-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 1fr);
  gap: 20px;

  @media (max-width: 1100px) {
    grid-template-columns: 1fr;
  }
}

.panel-title {
  margin: 0 0 18px;
  font-size: 16px;
  font-weight: 600;
  color: var(--av-text);
  padding-left: 10px;
  border-left: 4px solid var(--av-primary);
}

.upload-tip {
  font-size: 12px;
  color: var(--av-text-secondary);
  line-height: 1.6;
}

.upload-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 8px;
}

.result-panel {
  display: flex;
  flex-direction: column;
}

.result-placeholder {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  color: var(--av-primary);
  min-height: 280px;

  p {
    color: var(--av-text-secondary);
  }
}

.result-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.confidence-block {
  display: flex;
  justify-content: center;
}

.confidence-value {
  display: block;
  font-size: 22px;
  font-weight: 700;
  color: var(--av-text);
}

.confidence-label {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: var(--av-text-secondary);
}

.disease-name {
  font-weight: 600;
  color: var(--av-primary-dark);
}

.result-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.result-thumb {
  width: 86px;
  height: 86px;
  border-radius: 8px;
  border: 1px solid var(--av-border);
}

.result-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
