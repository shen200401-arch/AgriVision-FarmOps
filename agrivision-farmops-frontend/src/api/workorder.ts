import { request } from '@/api/request'
import type {
  PageResult,
  WorkOrderAssignForm,
  WorkOrderCancelForm,
  WorkOrderCompleteForm,
  WorkOrderDetailVO,
  WorkOrderFromDiagnosisForm,
  WorkOrderForm,
  WorkOrderOptions,
  WorkOrderPageQuery,
  WorkOrderStartForm,
  WorkOrderSuggestion,
  WorkOrderVO,
} from '@/types/workorder'

function buildParams(params: Record<string, unknown>) {
  const query: Record<string, unknown> = {}
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      query[key] = value
    }
  })
  return query
}

export function getWorkOrderPageApi(params: WorkOrderPageQuery) {
  return request<PageResult<WorkOrderVO>>({
    url: '/api/workorders/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getMyWorkOrderPageApi(params: WorkOrderPageQuery) {
  return request<PageResult<WorkOrderVO>>({
    url: '/api/workorders/my/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getWorkOrderDetailApi(id: number) {
  return request<WorkOrderDetailVO>({
    url: `/api/workorders/${id}`,
    method: 'get',
  })
}

export function getWorkOrderOptionsApi() {
  return request<WorkOrderOptions>({
    url: '/api/workorders/options',
    method: 'get',
  })
}

export function getDiagnosisWorkOrderSuggestionApi(diagnosisRecordId: number) {
  return request<WorkOrderSuggestion>({
    url: `/api/workorders/diagnosis/${diagnosisRecordId}/suggestion`,
    method: 'get',
  })
}

export function createWorkOrderApi(data: WorkOrderForm) {
  return request<number>({
    url: '/api/workorders',
    method: 'post',
    data,
  })
}

export function createWorkOrderFromDiagnosisApi(diagnosisRecordId: number, data: WorkOrderFromDiagnosisForm) {
  return request<number>({
    url: `/api/workorders/diagnosis/${diagnosisRecordId}`,
    method: 'post',
    data,
  })
}

export function updateWorkOrderApi(id: number, data: WorkOrderForm) {
  return request<void>({
    url: `/api/workorders/${id}`,
    method: 'put',
    data,
  })
}

export function deleteWorkOrderApi(id: number) {
  return request<void>({
    url: `/api/workorders/${id}`,
    method: 'delete',
  })
}

export function assignWorkOrderApi(id: number, data: WorkOrderAssignForm) {
  return request<void>({
    url: `/api/workorders/${id}/assign`,
    method: 'put',
    data,
  })
}

export function startWorkOrderApi(id: number, data: WorkOrderStartForm) {
  return request<void>({
    url: `/api/workorders/${id}/start`,
    method: 'put',
    data,
  })
}

export function completeWorkOrderApi(id: number, data: WorkOrderCompleteForm) {
  return request<void>({
    url: `/api/workorders/${id}/complete`,
    method: 'put',
    data,
  })
}

export function cancelWorkOrderApi(id: number, data: WorkOrderCancelForm) {
  return request<void>({
    url: `/api/workorders/${id}/cancel`,
    method: 'put',
    data,
  })
}
