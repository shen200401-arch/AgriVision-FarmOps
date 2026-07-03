import type { PageResult } from '@/types/system'

export type { PageResult }

export interface FarmBaseVO {
  id: number
  farmName: string
  farmCode: string
  province?: string
  city?: string
  district?: string
  address?: string
  managerName?: string
  managerPhone?: string
  areaMu?: number
  description?: string
  status: number
  createTime?: string
  updateTime?: string
}

export interface FarmBasePageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  province?: string
  city?: string
  status?: number | ''
}

export interface FarmBaseForm {
  farmName: string
  farmCode: string
  province?: string
  city?: string
  district?: string
  address?: string
  managerName?: string
  managerPhone?: string
  areaMu: number | undefined
  description?: string
  status: number
}

export interface GreenhouseVO {
  id: number
  farmId: number
  farmName?: string
  greenhouseName: string
  greenhouseCode: string
  greenhouseType?: string
  areaMu?: number
  managerName?: string
  status: number
  description?: string
  createTime?: string
  updateTime?: string
}

export interface GreenhousePageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  farmId?: number | ''
  greenhouseType?: string
  status?: number | ''
}

export interface GreenhouseForm {
  farmId: number | undefined
  greenhouseName: string
  greenhouseCode: string
  greenhouseType?: string
  areaMu: number | undefined
  managerName?: string
  status: number
  description?: string
}

export interface PlotVO {
  id: number
  farmId: number
  farmName?: string
  greenhouseId: number
  greenhouseName?: string
  plotName: string
  plotCode: string
  areaMu?: number
  soilType?: string
  irrigationType?: string
  status: number
  description?: string
  createTime?: string
  updateTime?: string
}

export interface PlotPageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  farmId?: number | ''
  greenhouseId?: number | ''
  soilType?: string
  irrigationType?: string
  status?: number | ''
}

export interface PlotForm {
  farmId: number | undefined
  greenhouseId: number | undefined
  plotName: string
  plotCode: string
  areaMu: number | undefined
  soilType?: string
  irrigationType?: string
  status: number
  description?: string
}

export interface CropBatchVO {
  id: number
  farmId: number
  farmName?: string
  greenhouseId: number
  greenhouseName?: string
  plotId: number
  plotName?: string
  cropName: string
  variety: string
  batchCode: string
  plantingDate?: string
  expectedHarvestDate?: string
  growthStage?: string
  status: string
  description?: string
  createTime?: string
  updateTime?: string
}

export interface CropBatchPageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  farmId?: number | ''
  greenhouseId?: number | ''
  plotId?: number | ''
  growthStage?: string
  status?: string
}

export interface CropBatchForm {
  farmId: number | undefined
  greenhouseId: number | undefined
  plotId: number | undefined
  cropName: string
  variety: string
  batchCode: string
  plantingDate: string
  expectedHarvestDate: string
  growthStage: string
  status: string
  description?: string
}

export const GREENHOUSE_TYPE_OPTIONS = [
  { label: '玻璃温室', value: 'GLASS' },
  { label: '薄膜温室', value: 'FILM' },
  { label: '连栋温室', value: 'MULTI_SPAN' },
  { label: '日光温室', value: 'SOLAR' },
]

export const IRRIGATION_TYPE_OPTIONS = [
  { label: '滴灌', value: 'DRIP' },
  { label: '喷灌', value: 'SPRINKLER' },
  { label: '沟灌', value: 'FURROW' },
  { label: '微喷', value: 'MICRO_SPRAY' },
]

export const GROWTH_STAGE_OPTIONS = [
  { label: '幼苗期', value: 'SEEDLING' },
  { label: '营养生长期', value: 'VEGETATIVE' },
  { label: '开花期', value: 'FLOWERING' },
  { label: '结果期', value: 'FRUITING' },
  { label: '成熟期', value: 'RIPENING' },
  { label: '采收期', value: 'HARVESTED' },
]

export const CROP_BATCH_STATUS_OPTIONS = [
  { label: '计划中', value: 'PLANNED' },
  { label: '种植中', value: 'GROWING' },
  { label: '已采收', value: 'HARVESTED' },
  { label: '已终止', value: 'TERMINATED' },
]

export function labelOf(options: Array<{ label: string; value: string }>, value?: string) {
  if (!value) return '-'
  return options.find((item) => item.value === value)?.label || value
}

export function isCropBatchDisabled(status?: string) {
  return status === 'TERMINATED'
}
