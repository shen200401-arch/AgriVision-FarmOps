<script setup lang="ts">
import { ref, watch } from 'vue'
import { getRecordDetailApi } from '@/api/diagnosis'
import type { DiagnosisDetailVO } from '@/types/diagnosis'
import {
  REVIEW_RESULT_OPTIONS,
  REVIEW_RESULT_TAG,
  labelOf,
  toConfidencePercent,
} from '@/types/diagnosis'
import { formatDateTime } from '@/utils/format'
import DiagnosisStatusTag from './DiagnosisStatusTag.vue'
import SeverityTag from './SeverityTag.vue'

const props = defineProps<{ modelValue: boolean; recordId: number | null }>()
const emit = defineEmits<{ 'update:modelValue': [boolean] }>()

const loading = ref(false)
const detail = ref<DiagnosisDetailVO | null>(null)

function close() {
  emit('update:modelValue', false)
}

async function loadDetail(id: number) {
  loading.value = true
  try {
    const result = await getRecordDetailApi(id)
    detail.value = result.data
  } finally {
    loading.value = false
  }
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible && props.recordId) {
      detail.value = null
      loadDetail(props.recordId)
    }
  },
)

function imageUrls(): string[] {
  return (detail.value?.images || []).map((img) => img.fileUrl)
}
</script>

<template>
  <el-dialog
    :model-value="modelValue"
    title="诊断详情"
    width="820px"
    top="6vh"
    destroy-on-close
    @update:model-value="close"
  >
    <div v-loading="loading" class="detail-body">
      <template v-if="detail">
        <!-- 图片列表 -->
        <section class="detail-section">
          <h4 class="section-title">病害图片</h4>
          <div v-if="detail.images && detail.images.length" class="image-list">
            <el-image
              v-for="img in detail.images"
              :key="img.id"
              :src="img.fileUrl"
              :preview-src-list="imageUrls()"
              :initial-index="detail.images.indexOf(img)"
              fit="cover"
              class="detail-image"
              preview-teleported
            />
          </div>
          <el-empty v-else description="暂无图片" :image-size="60" />
        </section>

        <!-- 基本信息 -->
        <section class="detail-section">
          <h4 class="section-title">基本信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="记录编号">{{ detail.recordNo }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <DiagnosisStatusTag :status="detail.status" />
            </el-descriptions-item>
            <el-descriptions-item label="所属农场">{{ detail.farmName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="所属温室">{{ detail.greenhouseName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="所属地块">{{ detail.plotName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="作物批次">{{ detail.batchCode || '-' }}</el-descriptions-item>
            <el-descriptions-item label="上传人">{{ detail.uploaderName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDateTime(detail.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
          </el-descriptions>
        </section>

        <!-- AI 诊断结果 -->
        <section class="detail-section">
          <h4 class="section-title">AI 诊断结果</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="AI 病害">{{ detail.aiDiseaseName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="AI 置信度">
              {{ detail.aiConfidence != null ? `${toConfidencePercent(detail.aiConfidence)}%` : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="AI 严重程度">
              <SeverityTag :severity="detail.aiSeverity" />
            </el-descriptions-item>
            <el-descriptions-item label="AI 建议" :span="1">{{ detail.aiSuggestion || '-' }}</el-descriptions-item>
          </el-descriptions>
        </section>

        <!-- 最终诊断结果 -->
        <section class="detail-section">
          <h4 class="section-title">最终诊断结果</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="最终病害">{{ detail.finalDiseaseName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="最终严重程度">
              <SeverityTag :severity="detail.finalSeverity" />
            </el-descriptions-item>
            <el-descriptions-item label="处理建议" :span="2">{{ detail.finalSuggestion || '-' }}</el-descriptions-item>
          </el-descriptions>
        </section>

        <!-- 审核记录 -->
        <section class="detail-section">
          <h4 class="section-title">审核记录</h4>
          <el-timeline v-if="detail.reviews && detail.reviews.length">
            <el-timeline-item
              v-for="review in detail.reviews"
              :key="review.id"
              :timestamp="formatDateTime(review.reviewTime)"
              placement="top"
            >
              <div class="review-item">
                <el-tag :type="REVIEW_RESULT_TAG[review.reviewResult] || 'info'" size="small">
                  {{ labelOf(REVIEW_RESULT_OPTIONS, review.reviewResult) }}
                </el-tag>
                <span class="reviewer">{{ review.reviewerName || '-' }}</span>
              </div>
              <div v-if="review.correctedDiseaseName" class="review-line">
                修正病害：{{ review.correctedDiseaseName }}
                <SeverityTag v-if="review.correctedSeverity" :severity="review.correctedSeverity" />
              </div>
              <div v-if="review.correctedSuggestion" class="review-line">
                修正建议：{{ review.correctedSuggestion }}
              </div>
              <div v-if="review.reviewComment" class="review-line">审核意见：{{ review.reviewComment }}</div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无审核记录" :image-size="60" />
        </section>
      </template>
    </div>
    <template #footer>
      <el-button @click="close">关闭</el-button>
    </template>
  </el-dialog>
</template>

<style scoped lang="scss">
.detail-body {
  min-height: 120px;
}

.detail-section {
  margin-bottom: 20px;

  &:last-child {
    margin-bottom: 0;
  }
}

.section-title {
  margin: 0 0 10px;
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  padding-left: 8px;
  border-left: 3px solid var(--el-color-primary);
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.detail-image {
  width: 110px;
  height: 110px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
}

.review-item {
  display: flex;
  align-items: center;
  gap: 8px;

  .reviewer {
    font-size: 13px;
    color: var(--el-text-color-secondary);
  }
}

.review-line {
  margin-top: 4px;
  font-size: 13px;
  color: var(--el-text-color-regular);
}
</style>
