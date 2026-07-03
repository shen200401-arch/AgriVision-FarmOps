export interface DashboardChartItem {
  label: string
  value: number
}

export interface DashboardResourceSummary {
  farmCount: number
  activeFarmCount: number
  greenhouseCount: number
  plotCount: number
  cropBatchCount: number
  activeCropBatchCount: number
  totalAreaMu: number
}

export interface DashboardDiagnosisSummary {
  totalCount: number
  todayCount: number
  pendingReviewCount: number
  highRiskCount: number
  passedCount: number
  rejectedCount: number
}

export interface DashboardWorkOrderSummary {
  totalCount: number
  todayCreatedCount: number
  pendingCount: number
  processingCount: number
  completedCount: number
  cancelledCount: number
  overdueCount: number
}

export interface DashboardTodoWorkOrder {
  id: number
  orderNo: string
  title: string
  priority: string
  status: string
  workType: string
  farmName?: string
  greenhouseName?: string
  plotName?: string
  assigneeName?: string
  dueTime?: string
  createTime?: string
}

export interface DashboardOverview {
  resources: DashboardResourceSummary
  diagnosis: DashboardDiagnosisSummary
  workOrders: DashboardWorkOrderSummary
  diagnosisTrend: DashboardChartItem[]
  workOrderTrend: DashboardChartItem[]
  diseaseDistribution: DashboardChartItem[]
  severityDistribution: DashboardChartItem[]
  workOrderStatusDistribution: DashboardChartItem[]
  priorityDistribution: DashboardChartItem[]
  todoWorkOrders: DashboardTodoWorkOrder[]
}
