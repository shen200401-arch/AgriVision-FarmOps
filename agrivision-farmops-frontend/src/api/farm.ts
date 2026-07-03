import { request } from '@/api/request'
import type {
  CropBatchForm,
  CropBatchPageQuery,
  CropBatchVO,
  FarmBaseForm,
  FarmBasePageQuery,
  FarmBaseVO,
  GreenhouseForm,
  GreenhousePageQuery,
  GreenhouseVO,
  PageResult,
  PlotForm,
  PlotPageQuery,
  PlotVO,
} from '@/types/farm'

function buildParams(params: Record<string, unknown>) {
  const query: Record<string, unknown> = {}
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      query[key] = value
    }
  })
  return query
}

// ---------- 农场基地 ----------
export function getFarmBasePageApi(params: FarmBasePageQuery) {
  return request<PageResult<FarmBaseVO>>({
    url: '/api/farm/bases/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getFarmBaseDetailApi(id: number) {
  return request<FarmBaseVO>({
    url: `/api/farm/bases/${id}`,
    method: 'get',
  })
}

export function createFarmBaseApi(data: FarmBaseForm) {
  return request<number>({
    url: '/api/farm/bases',
    method: 'post',
    data,
  })
}

export function updateFarmBaseApi(id: number, data: FarmBaseForm) {
  return request<void>({
    url: `/api/farm/bases/${id}`,
    method: 'put',
    data,
  })
}

export function deleteFarmBaseApi(id: number) {
  return request<void>({
    url: `/api/farm/bases/${id}`,
    method: 'delete',
  })
}

export function updateFarmBaseStatusApi(id: number, status: number) {
  return request<void>({
    url: `/api/farm/bases/${id}/status`,
    method: 'put',
    data: { status },
  })
}

// ---------- 温室 ----------
export function getGreenhousePageApi(params: GreenhousePageQuery) {
  return request<PageResult<GreenhouseVO>>({
    url: '/api/farm/greenhouses/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getGreenhouseDetailApi(id: number) {
  return request<GreenhouseVO>({
    url: `/api/farm/greenhouses/${id}`,
    method: 'get',
  })
}

export function getGreenhouseListByFarmApi(farmId: number) {
  return request<GreenhouseVO[]>({
    url: `/api/farm/greenhouses/list-by-farm/${farmId}`,
    method: 'get',
  })
}

export function createGreenhouseApi(data: GreenhouseForm) {
  return request<number>({
    url: '/api/farm/greenhouses',
    method: 'post',
    data,
  })
}

export function updateGreenhouseApi(id: number, data: GreenhouseForm) {
  return request<void>({
    url: `/api/farm/greenhouses/${id}`,
    method: 'put',
    data,
  })
}

export function deleteGreenhouseApi(id: number) {
  return request<void>({
    url: `/api/farm/greenhouses/${id}`,
    method: 'delete',
  })
}

export function updateGreenhouseStatusApi(id: number, status: number) {
  return request<void>({
    url: `/api/farm/greenhouses/${id}/status`,
    method: 'put',
    data: { status },
  })
}

// ---------- 地块 ----------
export function getPlotPageApi(params: PlotPageQuery) {
  return request<PageResult<PlotVO>>({
    url: '/api/farm/plots/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getPlotDetailApi(id: number) {
  return request<PlotVO>({
    url: `/api/farm/plots/${id}`,
    method: 'get',
  })
}

export function getPlotListByGreenhouseApi(greenhouseId: number) {
  return request<PlotVO[]>({
    url: `/api/farm/plots/list-by-greenhouse/${greenhouseId}`,
    method: 'get',
  })
}

export function createPlotApi(data: PlotForm) {
  return request<number>({
    url: '/api/farm/plots',
    method: 'post',
    data,
  })
}

export function updatePlotApi(id: number, data: PlotForm) {
  return request<void>({
    url: `/api/farm/plots/${id}`,
    method: 'put',
    data,
  })
}

export function deletePlotApi(id: number) {
  return request<void>({
    url: `/api/farm/plots/${id}`,
    method: 'delete',
  })
}

export function updatePlotStatusApi(id: number, status: number) {
  return request<void>({
    url: `/api/farm/plots/${id}/status`,
    method: 'put',
    data: { status },
  })
}

// ---------- 作物批次 ----------
export function getCropBatchPageApi(params: CropBatchPageQuery) {
  return request<PageResult<CropBatchVO>>({
    url: '/api/farm/crop-batches/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getCropBatchDetailApi(id: number) {
  return request<CropBatchVO>({
    url: `/api/farm/crop-batches/${id}`,
    method: 'get',
  })
}

export function getCropBatchListByPlotApi(plotId: number) {
  return request<CropBatchVO[]>({
    url: `/api/farm/crop-batches/list-by-plot/${plotId}`,
    method: 'get',
  })
}

export function createCropBatchApi(data: CropBatchForm) {
  return request<number>({
    url: '/api/farm/crop-batches',
    method: 'post',
    data,
  })
}

export function updateCropBatchApi(id: number, data: CropBatchForm) {
  return request<void>({
    url: `/api/farm/crop-batches/${id}`,
    method: 'put',
    data,
  })
}

export function deleteCropBatchApi(id: number) {
  return request<void>({
    url: `/api/farm/crop-batches/${id}`,
    method: 'delete',
  })
}

export function updateCropBatchStatusApi(id: number, status: string) {
  return request<void>({
    url: `/api/farm/crop-batches/${id}/status`,
    method: 'put',
    data: { status },
  })
}

/** 加载启用状态的农场下拉选项 */
export async function loadFarmOptions() {
  const result = await getFarmBasePageApi({ pageNum: 1, pageSize: 100, status: 1 })
  return result.data.records || []
}
