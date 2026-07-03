<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import { getOperationLogPageApi } from '@/api/system'
import type { OperationLogVO } from '@/types/system'
import { formatDateTime, formatSuccessStatus } from '@/utils/format'

const loading = ref(false)
const tableData = ref<OperationLogVO[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  operatorName: '',
  module: '',
  status: '' as number | '',
})

async function fetchList() {
  loading.value = true
  try {
    const result = await getOperationLogPageApi({ ...query })
    tableData.value = result.data.records || []
    total.value = result.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchList()
}

function handleReset() {
  query.operatorName = ''
  query.module = ''
  query.status = ''
  query.pageNum = 1
  fetchList()
}

function handlePageChange(page: number) {
  query.pageNum = page
  fetchList()
}

function handleSizeChange(size: number) {
  query.pageSize = size
  query.pageNum = 1
  fetchList()
}

onMounted(() => {
  fetchList()
})
</script>

<template>
  <div class="system-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">操作日志</h2>
          <p class="page-desc">查看后台操作行为、请求路径与执行结果。</p>
        </div>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="操作人">
          <el-input v-model="query.operatorName" placeholder="请输入操作人" clearable />
        </el-form-item>
        <el-form-item label="模块">
          <el-input v-model="query.module" placeholder="请输入模块名称" clearable />
        </el-form-item>
        <el-form-item label="操作状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="operatorName" label="操作人" min-width="120" />
        <el-table-column prop="module" label="模块" min-width="120" />
        <el-table-column prop="operation" label="操作名称" min-width="120" />
        <el-table-column prop="requestUri" label="请求路径" min-width="220" show-overflow-tooltip />
        <el-table-column prop="requestMethod" label="请求方法" width="100" />
        <el-table-column label="操作状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ formatSuccessStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.operationTime) }}</template>
        </el-table-column>
        <el-table-column prop="operationIp" label="操作 IP" min-width="140" />
        <el-table-column prop="costMs" label="耗时(ms)" width="100">
          <template #default="{ row }">{{ row.costMs ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="errorMessage" label="错误信息" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.errorMessage || '-' }}</template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.system-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
