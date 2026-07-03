import { request } from '@/api/request'
import type { DashboardOverview } from '@/types/dashboard'

export function getDashboardOverviewApi() {
  return request<DashboardOverview>({
    url: '/api/dashboard/overview',
    method: 'get',
  })
}
