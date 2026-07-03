import { request } from '@/api/request'
import type {
  DiagnosisCorrectionForm,
  DiagnosisDetailVO,
  DiagnosisRecordPageQuery,
  DiagnosisRecordVO,
  DiagnosisReviewForm,
  DiagnosisUploadRequest,
  DiseaseCategoryForm,
  DiseaseCategoryPageQuery,
  DiseaseCategoryVO,
  PageResult,
} from '@/types/diagnosis'

function buildParams(params: Record<string, unknown>) {
  const query: Record<string, unknown> = {}
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      query[key] = value
    }
  })
  return query
}

// ==================== 病害类别 ====================

export function getDiseasePageApi(params: DiseaseCategoryPageQuery) {
  return request<PageResult<DiseaseCategoryVO>>({
    url: '/api/diagnosis/diseases/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getDiseaseDetailApi(id: number) {
  return request<DiseaseCategoryVO>({
    url: `/api/diagnosis/diseases/${id}`,
    method: 'get',
  })
}

export function createDiseaseApi(data: DiseaseCategoryForm) {
  return request<number>({
    url: '/api/diagnosis/diseases',
    method: 'post',
    data,
  })
}

export function updateDiseaseApi(id: number, data: DiseaseCategoryForm) {
  return request<void>({
    url: `/api/diagnosis/diseases/${id}`,
    method: 'put',
    data,
  })
}

export function deleteDiseaseApi(id: number) {
  return request<void>({
    url: `/api/diagnosis/diseases/${id}`,
    method: 'delete',
  })
}

export function updateDiseaseStatusApi(id: number, status: number) {
  return request<void>({
    url: `/api/diagnosis/diseases/${id}/status`,
    method: 'put',
    data: { status },
  })
}

/** 启用状态的病害类别下拉数据 */
export function getEnabledDiseaseApi() {
  return request<DiseaseCategoryVO[]>({
    url: '/api/diagnosis/diseases/enabled',
    method: 'get',
  })
}

// ==================== 诊断记录 ====================

/**
 * 上传病害图片并执行 AI 诊断。
 * 后端 multipart：request 为 application/json 部分，files 为 1~5 张图片。
 * 不手动固定 Content-Type，交由浏览器自动设置 multipart boundary。
 */
export function uploadDiagnosisApi(payload: DiagnosisUploadRequest, files: File[]) {
  const fd = new FormData()
  fd.append('request', new Blob([JSON.stringify(payload)], { type: 'application/json' }))
  files.forEach((file) => fd.append('files', file))
  return request<number>({
    url: '/api/diagnosis/records/upload',
    method: 'post',
    data: fd,
    headers: { 'Content-Type': undefined },
  })
}

export function getRecordPageApi(params: DiagnosisRecordPageQuery) {
  return request<PageResult<DiagnosisRecordVO>>({
    url: '/api/diagnosis/records/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getRecordDetailApi(id: number) {
  return request<DiagnosisDetailVO>({
    url: `/api/diagnosis/records/${id}`,
    method: 'get',
  })
}

export function deleteRecordApi(id: number) {
  return request<void>({
    url: `/api/diagnosis/records/${id}`,
    method: 'delete',
  })
}

/** 专家审核（reviewResult 仅 PASSED / REJECTED） */
export function reviewRecordApi(id: number, data: DiagnosisReviewForm) {
  return request<void>({
    url: `/api/diagnosis/records/${id}/review`,
    method: 'put',
    data,
  })
}

/** 人工修正诊断结果 */
export function correctRecordApi(id: number, data: DiagnosisCorrectionForm) {
  return request<void>({
    url: `/api/diagnosis/records/${id}/correct`,
    method: 'put',
    data,
  })
}
