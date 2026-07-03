import type { PageResult } from '@/types/system'

export type { PageResult }

export interface KnowledgeOption {
  label: string
  value: string
}

export interface KnowledgeArticleOptions {
  sourceTypes: KnowledgeOption[]
  publishStatuses: KnowledgeOption[]
  growthStages: KnowledgeOption[]
  severityLevels: KnowledgeOption[]
}

export interface KnowledgeArticleVO {
  id: number
  articleCode: string
  title: string
  diseaseId: number
  diseaseName?: string
  diseaseCode?: string
  diseaseType?: string
  cropName: string
  applicableStage: string
  severityLevel: string
  sourceType: string
  publishStatus: string
  summary: string
  symptomKeywords?: string
  causeAnalysis?: string
  preventionMeasures: string
  treatmentPlan: string
  medicationAdvice?: string
  farmingAdvice?: string
  referenceSource?: string
  sourceUrl?: string
  authorName?: string
  sortOrder?: number
  viewCount?: number
  createTime?: string
  updateTime?: string
}

export interface KnowledgeArticlePageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  diseaseId?: number | ''
  cropName?: string
  applicableStage?: string
  severityLevel?: string
  sourceType?: string
  publishStatus?: string
}

export interface KnowledgeArticleForm {
  articleCode: string
  title: string
  diseaseId?: number
  cropName: string
  applicableStage: string
  severityLevel: string
  sourceType: string
  publishStatus: string
  summary: string
  symptomKeywords?: string
  causeAnalysis?: string
  preventionMeasures: string
  treatmentPlan: string
  medicationAdvice?: string
  farmingAdvice?: string
  referenceSource?: string
  sourceUrl?: string
  authorName?: string
  sortOrder?: number
}

type TagType = 'primary' | 'success' | 'warning' | 'info' | 'danger'

export const PUBLISH_STATUS_TAG: Record<string, TagType> = {
  DRAFT: 'info',
  PUBLISHED: 'success',
  ARCHIVED: 'warning',
}

export const SEVERITY_TAG: Record<string, TagType> = {
  LOW: 'info',
  MEDIUM: 'primary',
  HIGH: 'warning',
  CRITICAL: 'danger',
}

export function labelOf(options: KnowledgeOption[], value?: string) {
  if (!value) return '-'
  return options.find((item) => item.value === value)?.label || value
}
