<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import * as echarts from 'echarts/core'
import type { EChartsOption } from 'echarts'
import type { EChartsType } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import {
  CircleCheckFilled,
  Connection,
  DataAnalysis,
  Finished,
  Refresh,
  TrendCharts,
  UserFilled,
  WarningFilled,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getHealthApi } from '@/api/auth'
import { getDashboardOverviewApi } from '@/api/dashboard'
import { useAuthStore } from '@/stores/auth'
import { formatDateTime } from '@/utils/format'
import type { HealthInfo } from '@/types/api'
import type { DashboardChartItem, DashboardOverview } from '@/types/dashboard'
import {
  WORK_ORDER_PRIORITY_OPTIONS,
  WORK_ORDER_PRIORITY_TAG,
  WORK_ORDER_STATUS_OPTIONS,
  WORK_ORDER_STATUS_TAG,
  WORK_ORDER_TYPE_OPTIONS,
  labelOf as workOrderLabelOf,
} from '@/types/workorder'
import { SEVERITY_OPTIONS, labelOf as diagnosisLabelOf } from '@/types/diagnosis'

echarts.use([LineChart, BarChart, PieChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])

const authStore = useAuthStore()

const overviewLoading = ref(false)
const healthLoading = ref(false)
const overview = ref<DashboardOverview | null>(null)
const healthInfo = ref<HealthInfo | null>(null)
const healthError = ref('')

const trendChartRef = ref<HTMLDivElement>()
const diseaseChartRef = ref<HTMLDivElement>()
const severityChartRef = ref<HTMLDivElement>()
const workOrderStatusChartRef = ref<HTMLDivElement>()
const priorityChartRef = ref<HTMLDivElement>()

let trendChart: EChartsType | null = null
let diseaseChart: EChartsType | null = null
let severityChart: EChartsType | null = null
let workOrderStatusChart: EChartsType | null = null
let priorityChart: EChartsType | null = null

const displayName = computed(() => authStore.userInfo?.nickname || authStore.userInfo?.username || '-')
const username = computed(() => authStore.userInfo?.username || '-')
const roles = computed(() => authStore.userInfo?.roles?.join('、') || '-')
const permissionCount = computed(() => authStore.userInfo?.permissions?.length || 0)
const resources = computed(() => overview.value?.resources)
const diagnosis = computed(() => overview.value?.diagnosis)
const workOrders = computed(() => overview.value?.workOrders)
const todoWorkOrders = computed(() => overview.value?.todoWorkOrders || [])
const activeWorkOrderCount = computed(
  () => (workOrders.value?.pendingCount || 0) + (workOrders.value?.processingCount || 0),
)

const backendStatus = computed(() => {
  if (healthLoading.value) return 'checking'
  if (healthInfo.value?.status === 'UP') return 'up'
  return 'down'
})

async function loadOverview() {
  overviewLoading.value = true
  try {
    const result = await getDashboardOverviewApi()
    overview.value = result.data
    await nextTick()
    renderCharts()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '驾驶舱数据加载失败')
  } finally {
    overviewLoading.value = false
  }
}

async function checkHealth() {
  healthLoading.value = true
  healthError.value = ''
  try {
    const result = await getHealthApi()
    healthInfo.value = result.data as unknown as HealthInfo
  } catch (error) {
    healthInfo.value = null
    healthError.value = error instanceof Error ? error.message : '连接失败'
  } finally {
    healthLoading.value = false
  }
}

async function refreshDashboard() {
  await Promise.all([loadOverview(), checkHealth()])
}

function numberText(value?: number) {
  return Number(value || 0).toLocaleString('zh-CN')
}

function areaText(value?: number) {
  return Number(value || 0).toFixed(2)
}

function shortDate(value?: string) {
  return value && value.length >= 10 ? value.slice(5) : value || '-'
}

function workOrderStatusLabel(value?: string) {
  return workOrderLabelOf(WORK_ORDER_STATUS_OPTIONS, value)
}

function workOrderPriorityLabel(value?: string) {
  return workOrderLabelOf(WORK_ORDER_PRIORITY_OPTIONS, value)
}

function workOrderTypeLabel(value?: string) {
  return workOrderLabelOf(WORK_ORDER_TYPE_OPTIONS, value)
}

function severityLabel(value?: string) {
  return diagnosisLabelOf(SEVERITY_OPTIONS, value)
}

function buildTrendOption(): EChartsOption {
  const diagnosisTrend = overview.value?.diagnosisTrend || []
  const workOrderTrend = overview.value?.workOrderTrend || []
  const xAxis = diagnosisTrend.length ? diagnosisTrend.map((item) => shortDate(item.label)) : workOrderTrend.map((item) => shortDate(item.label))

  return {
    color: ['#2f9e44', '#409eff'],
    tooltip: { trigger: 'axis' },
    legend: { top: 0, data: ['诊断记录', '农事工单'] },
    grid: { left: 36, right: 24, top: 48, bottom: 32 },
    xAxis: { type: 'category', boundaryGap: false, data: xAxis },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '诊断记录',
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.12 },
        data: diagnosisTrend.map((item) => item.value),
      },
      {
        name: '农事工单',
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.08 },
        data: workOrderTrend.map((item) => item.value),
      },
    ],
  }
}

function buildBarOption(items: DashboardChartItem[], color = '#2f9e44'): EChartsOption {
  return {
    color: [color],
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 28, right: 16, top: 24, bottom: 56 },
    xAxis: {
      type: 'category',
      data: items.map((item) => item.label),
      axisLabel: { interval: 0, rotate: 24 },
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'bar', barMaxWidth: 28, data: items.map((item) => item.value) }],
  }
}

function buildPieOption(items: DashboardChartItem[], color: string[]): EChartsOption {
  return {
    color,
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [
      {
        type: 'pie',
        radius: ['44%', '68%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: true,
        data: items.map((item) => ({ name: item.label, value: item.value })),
      },
    ],
  }
}

function translatedSeverityItems() {
  return (overview.value?.severityDistribution || []).map((item) => ({
    ...item,
    label: severityLabel(item.label),
  }))
}

function translatedStatusItems() {
  return (overview.value?.workOrderStatusDistribution || []).map((item) => ({
    ...item,
    label: workOrderStatusLabel(item.label),
  }))
}

function translatedPriorityItems() {
  return (overview.value?.priorityDistribution || []).map((item) => ({
    ...item,
    label: workOrderPriorityLabel(item.label),
  }))
}

function renderCharts() {
  if (!trendChartRef.value || !diseaseChartRef.value || !severityChartRef.value || !workOrderStatusChartRef.value || !priorityChartRef.value) {
    return
  }

  trendChart = trendChart || echarts.init(trendChartRef.value)
  diseaseChart = diseaseChart || echarts.init(diseaseChartRef.value)
  severityChart = severityChart || echarts.init(severityChartRef.value)
  workOrderStatusChart = workOrderStatusChart || echarts.init(workOrderStatusChartRef.value)
  priorityChart = priorityChart || echarts.init(priorityChartRef.value)

  trendChart.setOption(buildTrendOption(), true)
  diseaseChart.setOption(buildBarOption(overview.value?.diseaseDistribution || [], '#2f9e44'), true)
  severityChart.setOption(buildPieOption(translatedSeverityItems(), ['#91cc75', '#409eff', '#e6a23c', '#f56c6c', '#909399']), true)
  workOrderStatusChart.setOption(buildPieOption(translatedStatusItems(), ['#e6a23c', '#409eff', '#67c23a', '#909399']), true)
  priorityChart.setOption(buildBarOption(translatedPriorityItems(), '#e6a23c'), true)
}

function resizeCharts() {
  trendChart?.resize()
  diseaseChart?.resize()
  severityChart?.resize()
  workOrderStatusChart?.resize()
  priorityChart?.resize()
}

function disposeCharts() {
  trendChart?.dispose()
  diseaseChart?.dispose()
  severityChart?.dispose()
  workOrderStatusChart?.dispose()
  priorityChart?.dispose()
}

onMounted(() => {
  loadOverview()
  checkHealth()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  disposeCharts()
})
</script>

<template>
  <div class="dashboard" v-loading="overviewLoading && !overview">
    <section class="page-card hero-card">
      <div>
        <h2 class="page-title">生产运营驾驶舱</h2>
        <p class="page-desc">
          汇总农场资源、病害诊断和农事工单，帮助管理员快速判断今日生产风险与待办任务。
        </p>
      </div>
      <div class="hero-actions">
        <el-tag type="success" effect="plain">智慧农业后台</el-tag>
        <el-button :icon="Refresh" :loading="overviewLoading || healthLoading" @click="refreshDashboard">
          刷新数据
        </el-button>
      </div>
    </section>

    <div class="stat-grid">
      <div class="page-card stat-card">
        <div class="stat-icon area">
          <el-icon><DataAnalysis /></el-icon>
        </div>
        <div>
          <p>农场总面积</p>
          <h3>{{ areaText(resources?.totalAreaMu) }} 亩</h3>
          <span>{{ numberText(resources?.activeFarmCount) }} 个启用农场</span>
        </div>
      </div>

      <div class="page-card stat-card">
        <div class="stat-icon crop">
          <el-icon><Finished /></el-icon>
        </div>
        <div>
          <p>生产资源</p>
          <h3>{{ numberText(resources?.greenhouseCount) }} 温室 / {{ numberText(resources?.plotCount) }} 地块</h3>
          <span>{{ numberText(resources?.activeCropBatchCount) }} 个进行中批次</span>
        </div>
      </div>

      <div class="page-card stat-card">
        <div class="stat-icon diagnosis">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div>
          <p>病害诊断</p>
          <h3>{{ numberText(diagnosis?.totalCount) }} 条</h3>
          <span>今日新增 {{ numberText(diagnosis?.todayCount) }} 条</span>
        </div>
      </div>

      <div class="page-card stat-card">
        <div class="stat-icon warning">
          <el-icon><WarningFilled /></el-icon>
        </div>
        <div>
          <p>待专家审核</p>
          <h3>{{ numberText(diagnosis?.pendingReviewCount) }} 条</h3>
          <span>高风险诊断 {{ numberText(diagnosis?.highRiskCount) }} 条</span>
        </div>
      </div>

      <div class="page-card stat-card">
        <div class="stat-icon workorder">
          <el-icon><Connection /></el-icon>
        </div>
        <div>
          <p>进行中工单</p>
          <h3>{{ numberText(activeWorkOrderCount) }} 个</h3>
          <span>累计工单 {{ numberText(workOrders?.totalCount) }} 个</span>
        </div>
      </div>

      <div class="page-card stat-card">
        <div class="stat-icon overdue">
          <el-icon><WarningFilled /></el-icon>
        </div>
        <div>
          <p>逾期工单</p>
          <h3>{{ numberText(workOrders?.overdueCount) }} 个</h3>
          <span>今日创建 {{ numberText(workOrders?.todayCreatedCount) }} 个</span>
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <section class="page-card chart-card chart-wide">
        <div class="card-header">
          <div>
            <h3>近 7 天业务趋势</h3>
            <p>诊断记录与农事工单创建量对比</p>
          </div>
        </div>
        <div ref="trendChartRef" class="chart"></div>
      </section>

      <section class="page-card chart-card">
        <div class="card-header">
          <div>
            <h3>严重程度分布</h3>
            <p>按最终/AI 严重程度统计</p>
          </div>
        </div>
        <div ref="severityChartRef" class="chart"></div>
      </section>

      <section class="page-card chart-card">
        <div class="card-header">
          <div>
            <h3>病害类别 TOP</h3>
            <p>按最终/AI 病害名称聚合</p>
          </div>
        </div>
        <div ref="diseaseChartRef" class="chart"></div>
      </section>

      <section class="page-card chart-card">
        <div class="card-header">
          <div>
            <h3>工单状态</h3>
            <p>待处理、处理中、已完成等状态占比</p>
          </div>
        </div>
        <div ref="workOrderStatusChartRef" class="chart"></div>
      </section>

      <section class="page-card chart-card">
        <div class="card-header">
          <div>
            <h3>优先级分布</h3>
            <p>辅助识别近期农事任务压力</p>
          </div>
        </div>
        <div ref="priorityChartRef" class="chart"></div>
      </section>
    </div>

    <div class="bottom-grid">
      <section class="page-card todo-card">
        <div class="card-header">
          <div>
            <h3>待办农事工单</h3>
            <p>按优先级和计划完成时间排序，最多展示 6 条</p>
          </div>
        </div>

        <el-table :data="todoWorkOrders" empty-text="暂无待办工单">
          <el-table-column prop="orderNo" label="工单编号" min-width="140" />
          <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
          <el-table-column label="区域" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.farmName || '-' }} / {{ row.greenhouseName || '-' }} / {{ row.plotName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="类型" width="110">
            <template #default="{ row }">{{ workOrderTypeLabel(row.workType) }}</template>
          </el-table-column>
          <el-table-column label="优先级" width="100">
            <template #default="{ row }">
              <el-tag :type="WORK_ORDER_PRIORITY_TAG[row.priority] || 'info'" effect="plain">
                {{ workOrderPriorityLabel(row.priority) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="WORK_ORDER_STATUS_TAG[row.status] || 'info'">
                {{ workOrderStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="负责人" width="120">
            <template #default="{ row }">{{ row.assigneeName || '未分派' }}</template>
          </el-table-column>
          <el-table-column label="计划完成" width="170">
            <template #default="{ row }">{{ formatDateTime(row.dueTime) }}</template>
          </el-table-column>
        </el-table>
      </section>

      <section class="page-card side-card">
        <div class="card-header">
          <div>
            <h3>系统状态</h3>
            <p>当前账号、权限与服务连通性</p>
          </div>
          <el-button size="small" :loading="healthLoading" @click="checkHealth">检测</el-button>
        </div>

        <div class="profile-box">
          <div class="avatar">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div>
            <h4>{{ displayName }}</h4>
            <p>@{{ username }} · {{ roles }}</p>
          </div>
        </div>

        <div class="health-box" :class="backendStatus">
          <el-icon>
            <CircleCheckFilled v-if="backendStatus === 'up'" />
            <Connection v-else />
          </el-icon>
          <div>
            <strong v-if="healthLoading">检测中...</strong>
            <strong v-else-if="backendStatus === 'up'">后端服务正常</strong>
            <strong v-else>后端连接异常</strong>
            <span v-if="healthInfo">{{ healthInfo.application }} · Java {{ healthInfo.javaVersion }}</span>
            <span v-else>{{ healthError || '请确认后端已启动在 http://localhost:8080' }}</span>
          </div>
        </div>

        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="权限点">{{ permissionCount }} 个</el-descriptions-item>
          <el-descriptions-item label="诊断审核">
            通过 {{ numberText(diagnosis?.passedCount) }} / 驳回 {{ numberText(diagnosis?.rejectedCount) }}
          </el-descriptions-item>
          <el-descriptions-item label="工单闭环">
            完成 {{ numberText(workOrders?.completedCount) }} / 取消 {{ numberText(workOrders?.cancelledCount) }}
          </el-descriptions-item>
          <el-descriptions-item label="健康检查">
            <span v-if="healthInfo">{{ healthInfo.status }} · {{ healthInfo.serverTime }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </section>
    </div>
  </div>
</template>

<style scoped lang="scss">
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.hero-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background:
    radial-gradient(circle at 88% 10%, rgba(81, 207, 102, 0.16), transparent 26%),
    linear-gradient(135deg, #ffffff 0%, #f4fbf6 100%);
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;

  p {
    margin: 0 0 6px;
    color: var(--av-text-secondary);
    font-size: 13px;
  }

  h3 {
    margin: 0 0 4px;
    font-size: 20px;
  }

  span {
    color: var(--av-text-secondary);
    font-size: 12px;
  }
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  font-size: 22px;

  &.area,
  &.crop {
    background: rgba(47, 158, 68, 0.12);
    color: var(--av-primary);
  }

  &.diagnosis,
  &.workorder {
    background: rgba(64, 158, 255, 0.12);
    color: #409eff;
  }

  &.warning {
    background: rgba(230, 162, 60, 0.12);
    color: #e6a23c;
  }

  &.overdue {
    background: rgba(245, 108, 108, 0.12);
    color: #f56c6c;
  }
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
}

.chart-wide {
  grid-column: span 2;
}

.chart-card {
  min-width: 0;
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;

  h3 {
    margin: 0 0 6px;
    font-size: 16px;
  }

  p {
    margin: 0;
    color: var(--av-text-secondary);
    font-size: 13px;
  }
}

.chart {
  width: 100%;
  height: 300px;
}

.bottom-grid {
  display: grid;
  grid-template-columns: minmax(0, 2fr) minmax(320px, 0.85fr);
  gap: 20px;
  align-items: start;
}

.todo-card {
  min-width: 0;
}

.side-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.profile-box,
.health-box {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border-radius: 12px;
  background: #f8faf9;
  border: 1px solid var(--av-border);
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: rgba(47, 158, 68, 0.12);
  color: var(--av-primary);
  font-size: 20px;
  flex-shrink: 0;
}

.profile-box {
  h4 {
    margin: 0 0 4px;
    font-size: 16px;
  }

  p {
    margin: 0;
    color: var(--av-text-secondary);
    font-size: 13px;
  }
}

.health-box {
  align-items: flex-start;

  .el-icon {
    margin-top: 2px;
    font-size: 22px;
    color: #f56c6c;
  }

  strong,
  span {
    display: block;
  }

  strong {
    margin-bottom: 4px;
    font-size: 14px;
  }

  span {
    color: var(--av-text-secondary);
    font-size: 12px;
    line-height: 1.5;
  }

  &.up .el-icon {
    color: var(--av-primary);
  }

  &.checking .el-icon {
    color: #e6a23c;
  }
}

@media (max-width: 1500px) {
  .stat-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .chart-grid,
  .bottom-grid {
    grid-template-columns: 1fr;
  }

  .chart-wide {
    grid-column: span 1;
  }
}

@media (max-width: 900px) {
  .hero-card,
  .hero-actions {
    align-items: flex-start;
    flex-direction: column;
  }

  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
