import type { PageResult } from '@/types/system'
import { labelOf } from '@/types/farm'

export type { PageResult }
export { labelOf }

export interface WorkOrderProcessVO {
  id: number
  workOrderId: number
  operatorId?: number
  operatorName?: string
  actionType: string
  fromStatus?: string
  toStatus?: string
  processContent?: string
  createTime?: string
}

export interface WorkOrderVO {
  id: number
  orderNo: string
  title: string
  sourceType: string
  diagnosisRecordId?: number
  diagnosisRecordNo?: string
  farmId: number
  farmName?: string
  greenhouseId: number
  greenhouseName?: string
  plotId: number
  plotName?: string
  cropBatchId?: number
  batchCode?: string
  creatorId?: number
  creatorName?: string
  assigneeId?: number
  assigneeName?: string
  workType: string
  priority: string
  status: string
  dueTime?: string
  completedTime?: string
  description?: string
  result?: string
  cancelReason?: string
  createTime?: string
  updateTime?: string
}

export interface WorkOrderDetailVO extends WorkOrderVO {
  processes?: WorkOrderProcessVO[]
}

export interface WorkOrderPageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  farmId?: number | ''
  greenhouseId?: number | ''
  plotId?: number | ''
  cropBatchId?: number | ''
  diagnosisRecordId?: number | ''
  creatorId?: number | ''
  assigneeId?: number | ''
  sourceType?: string
  workType?: string
  priority?: string
  status?: string
  startTime?: string
  endTime?: string
}

export interface WorkOrderForm {
  title: string
  sourceType: string
  diagnosisRecordId?: number
  farmId?: number
  greenhouseId?: number
  plotId?: number
  cropBatchId?: number
  assigneeId?: number
  workType: string
  priority: string
  dueTime?: string
  description: string
}

export interface WorkOrderAssignForm {
  assigneeId?: number
  comment?: string
}

export interface WorkOrderStartForm {
  comment?: string
}

export interface WorkOrderCompleteForm {
  result: string
  comment?: string
}

export interface WorkOrderCancelForm {
  reason: string
}

export interface WorkOrderOption {
  label: string
  value: string
}

export interface WorkOrderOptions {
  sourceTypes: WorkOrderOption[]
  workTypes: WorkOrderOption[]
  priorities: WorkOrderOption[]
  statuses: WorkOrderOption[]
  processActions: WorkOrderOption[]
}

export interface WorkOrderSuggestion {
  diagnosisRecordId: number
  diagnosisRecordNo?: string
  farmId?: number
  farmName?: string
  greenhouseId?: number
  greenhouseName?: string
  plotId?: number
  plotName?: string
  cropBatchId?: number
  batchCode?: string
  diseaseName?: string
  severity?: string
  sourceType: string
  workType: string
  priority: string
  dueTime?: string
  title: string
  description: string
}

export interface WorkOrderFromDiagnosisForm {
  title?: string
  assigneeId?: number
  workType?: string
  priority?: string
  dueTime?: string
  description?: string
}

export const WORK_ORDER_SOURCE_OPTIONS = [
  { label: '手工创建', value: 'MANUAL' },
  { label: '诊断派生', value: 'DIAGNOSIS' },
]

export const WORK_ORDER_TYPE_OPTIONS = [
  { label: '病害防治', value: 'DISEASE_CONTROL' },
  { label: '灌溉', value: 'IRRIGATION' },
  { label: '施肥', value: 'FERTILIZATION' },
  { label: '整枝修剪', value: 'PRUNING' },
  { label: '采收', value: 'HARVEST' },
  { label: '巡检', value: 'INSPECTION' },
  { label: '其他', value: 'OTHER' },
]

export const WORK_ORDER_PRIORITY_OPTIONS = [
  { label: '低', value: 'LOW' },
  { label: '中', value: 'MEDIUM' },
  { label: '高', value: 'HIGH' },
  { label: '紧急', value: 'URGENT' },
]

export const WORK_ORDER_STATUS_OPTIONS = [
  { label: '待处理', value: 'PENDING' },
  { label: '处理中', value: 'PROCESSING' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' },
]

export const WORK_ORDER_ACTION_OPTIONS = [
  { label: '创建', value: 'CREATED' },
  { label: '修改', value: 'UPDATED' },
  { label: '分派', value: 'ASSIGNED' },
  { label: '开始处理', value: 'STARTED' },
  { label: '完成', value: 'COMPLETED' },
  { label: '取消', value: 'CANCELLED' },
]

type TagType = 'primary' | 'success' | 'warning' | 'info' | 'danger'

export const WORK_ORDER_STATUS_TAG: Record<string, TagType> = {
  PENDING: 'warning',
  PROCESSING: 'primary',
  COMPLETED: 'success',
  CANCELLED: 'info',
}

export const WORK_ORDER_PRIORITY_TAG: Record<string, TagType> = {
  LOW: 'info',
  MEDIUM: 'primary',
  HIGH: 'warning',
  URGENT: 'danger',
}

export function isWorkOrderFinished(status?: string) {
  return status === 'COMPLETED' || status === 'CANCELLED'
}
