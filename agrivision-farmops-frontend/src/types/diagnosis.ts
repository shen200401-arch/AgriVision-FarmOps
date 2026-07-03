import type { PageResult } from '@/types/system'
import { labelOf } from '@/types/farm'

export type { PageResult }
export { labelOf }

// ==================== 病害类别 ====================

export interface DiseaseCategoryVO {
  id: number
  diseaseName: string
  diseaseCode: string
  diseaseType: string
  symptomDescription?: string
  preventionAdvice?: string
  severityLevel: string
  status: number
  sortOrder?: number
  createTime?: string
  updateTime?: string
}

export interface DiseaseCategoryPageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  diseaseType?: string
  severityLevel?: string
  status?: number | ''
}

export interface DiseaseCategoryForm {
  diseaseName: string
  diseaseCode: string
  diseaseType: string
  symptomDescription?: string
  preventionAdvice?: string
  severityLevel: string
  status: number
  sortOrder: number
}

// ==================== 诊断记录 ====================

export interface DiagnosisImageVO {
  id: number
  originalName?: string
  fileName?: string
  fileUrl: string
  fileSize?: number
  contentType?: string
  createTime?: string
}

export interface DiagnosisReviewVO {
  id: number
  reviewerId?: number
  reviewerName?: string
  reviewResult: string
  correctedDiseaseId?: number
  correctedDiseaseName?: string
  correctedSeverity?: string
  correctedSuggestion?: string
  reviewComment?: string
  reviewTime?: string
}

export interface DiagnosisRecordVO {
  id: number
  recordNo: string
  farmId?: number
  farmName?: string
  greenhouseId?: number
  greenhouseName?: string
  plotId?: number
  plotName?: string
  cropBatchId?: number
  batchCode?: string
  uploaderId?: number
  uploaderName?: string
  aiDiseaseId?: number
  aiDiseaseName?: string
  aiConfidence?: number
  aiSeverity?: string
  aiSuggestion?: string
  finalDiseaseId?: number
  finalDiseaseName?: string
  finalSeverity?: string
  finalSuggestion?: string
  status: string
  remark?: string
  createTime?: string
  updateTime?: string
}

export interface DiagnosisDetailVO extends DiagnosisRecordVO {
  images?: DiagnosisImageVO[]
  reviews?: DiagnosisReviewVO[]
}

export interface DiagnosisRecordPageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  farmId?: number | ''
  greenhouseId?: number | ''
  plotId?: number | ''
  diseaseId?: number | ''
  severity?: string
  status?: string
  startTime?: string
  endTime?: string
}

/** 上传诊断时的 JSON 区域信息（multipart 的 request 部分） */
export interface DiagnosisUploadRequest {
  farmId: number
  greenhouseId: number
  plotId: number
  cropBatchId?: number
  remark?: string
}

/** 专家审核表单（reviewResult 仅 PASSED / REJECTED） */
export interface DiagnosisReviewForm {
  reviewResult: string
  correctedDiseaseId?: number
  correctedSeverity?: string
  correctedSuggestion?: string
  reviewComment?: string
}

/** 人工修正表单 */
export interface DiagnosisCorrectionForm {
  diseaseId: number | undefined
  severity: string
  suggestion: string
  comment?: string
}

// ==================== 枚举选项 ====================

export const DISEASE_TYPE_OPTIONS = [
  { label: '真菌性', value: 'FUNGAL' },
  { label: '细菌性', value: 'BACTERIAL' },
  { label: '病毒性', value: 'VIRAL' },
  { label: '健康', value: 'HEALTHY' },
  { label: '其他', value: 'OTHER' },
]

export const SEVERITY_OPTIONS = [
  { label: '轻度', value: 'LOW' },
  { label: '中度', value: 'MEDIUM' },
  { label: '重度', value: 'HIGH' },
  { label: '严重', value: 'CRITICAL' },
]

export const DIAGNOSIS_STATUS_OPTIONS = [
  { label: '已上传', value: 'UPLOADED' },
  { label: 'AI识别完成', value: 'AI_FINISHED' },
  { label: '待专家审核', value: 'REVIEW_PENDING' },
  { label: '审核通过', value: 'REVIEW_PASSED' },
  { label: '审核驳回', value: 'REVIEW_REJECTED' },
]

export const REVIEW_RESULT_OPTIONS = [
  { label: '审核通过', value: 'PASSED' },
  { label: '审核驳回', value: 'REJECTED' },
  { label: '人工修正', value: 'CORRECTED' },
]

/** Element Plus tag 类型 */
type TagType = 'primary' | 'success' | 'warning' | 'info' | 'danger'

/** 诊断状态 → tag 颜色 */
export const DIAGNOSIS_STATUS_TAG: Record<string, TagType> = {
  UPLOADED: 'info',
  AI_FINISHED: 'primary',
  REVIEW_PENDING: 'warning',
  REVIEW_PASSED: 'success',
  REVIEW_REJECTED: 'danger',
}

/** 严重程度 → tag 颜色 */
export const SEVERITY_TAG: Record<string, TagType> = {
  LOW: 'info',
  MEDIUM: 'primary',
  HIGH: 'warning',
  CRITICAL: 'danger',
}

/** 审核结果 → tag 颜色 */
export const REVIEW_RESULT_TAG: Record<string, TagType> = {
  PASSED: 'success',
  REJECTED: 'danger',
  CORRECTED: 'warning',
}

/** 病害类型 → tag 颜色 */
export const DISEASE_TYPE_TAG: Record<string, TagType> = {
  FUNGAL: 'warning',
  BACTERIAL: 'danger',
  VIRAL: 'primary',
  HEALTHY: 'success',
  OTHER: 'info',
}

/** 将 0~1 或 0~100 的置信度统一换算为百分比整数 */
export function toConfidencePercent(value?: number): number {
  if (value === undefined || value === null) return 0
  const num = Number(value)
  if (Number.isNaN(num)) return 0
  const percent = num <= 1 ? num * 100 : num
  return Math.round(percent)
}
