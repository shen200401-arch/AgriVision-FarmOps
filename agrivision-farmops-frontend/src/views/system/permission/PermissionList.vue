<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import {
  createPermissionApi,
  deletePermissionApi,
  getPermissionDetailApi,
  getPermissionTreeApi,
  updatePermissionApi,
} from '@/api/system'
import type { PermissionForm, PermissionTree } from '@/types/system'
import { formatStatus, PERMISSION_TYPE_MAP } from '@/utils/format'

const loading = ref(false)
const treeData = ref<PermissionTree[]>([])

const dialogVisible = ref(false)
const dialogTitle = ref('新增权限')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)

const defaultForm = (): PermissionForm => ({
  parentId: 0,
  permissionName: '',
  permissionCode: '',
  permissionType: 'MENU',
  path: '',
  httpMethod: '',
  icon: '',
  sort: 1,
  status: 1,
})

const form = reactive<PermissionForm>(defaultForm())

const permissionTypeOptions = [
  { label: '目录', value: 'DIRECTORY' },
  { label: '菜单', value: 'MENU' },
  { label: '按钮', value: 'BUTTON' },
  { label: '接口', value: 'API' },
]

const httpMethodOptions = ['GET', 'POST', 'PUT', 'PATCH', 'DELETE', 'OPTIONS', '']

const parentOptions = computed(() => {
  const options: Array<{ id: number; label: string }> = [{ id: 0, label: '顶级权限' }]

  const walk = (nodes: PermissionTree[], prefix = '') => {
    nodes.forEach((node) => {
      options.push({
        id: node.id,
        label: `${prefix}${node.permissionName} (${node.permissionCode})`,
      })
      if (node.children?.length) {
        walk(node.children, `${prefix}└ `)
      }
    })
  }

  walk(treeData.value)
  return options
})

const rules: FormRules = {
  permissionName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  permissionCode: [{ required: true, message: '请输入权限标识', trigger: 'blur' }],
  permissionType: [{ required: true, message: '请选择权限类型', trigger: 'change' }],
}

function permissionTypeLabel(type?: string) {
  if (!type) return '-'
  return PERMISSION_TYPE_MAP[type] || type
}

async function fetchTree() {
  loading.value = true
  try {
    const result = await getPermissionTreeApi()
    treeData.value = result.data || []
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, defaultForm())
  editingId.value = null
  formRef.value?.clearValidate()
}

function openCreateDialog(row?: PermissionTree) {
  resetForm()
  dialogTitle.value = '新增权限'
  if (row) {
    form.parentId = row.id
  }
  dialogVisible.value = true
}

async function openEditDialog(row: PermissionTree) {
  resetForm()
  dialogTitle.value = '编辑权限'
  editingId.value = row.id
  dialogVisible.value = true

  const result = await getPermissionDetailApi(row.id)
  const detail = result.data
  form.parentId = detail.parentId ?? 0
  form.permissionName = detail.permissionName
  form.permissionCode = detail.permissionCode
  form.permissionType = detail.permissionType
  form.path = detail.path || ''
  form.httpMethod = detail.httpMethod || ''
  form.icon = detail.icon || ''
  form.sort = detail.sort ?? 1
  form.status = detail.status ?? 1
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = {
      ...form,
      path: form.path || undefined,
      httpMethod: form.httpMethod || undefined,
      icon: form.icon || undefined,
    }

    if (editingId.value) {
      await updatePermissionApi(editingId.value, payload)
      ElMessage.success('权限更新成功')
    } else {
      await createPermissionApi(payload)
      ElMessage.success('权限创建成功')
    }

    dialogVisible.value = false
    fetchTree()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: PermissionTree) {
  await ElMessageBox.confirm(`确定删除权限「${row.permissionName}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })

  await deletePermissionApi(row.id)
  ElMessage.success('删除成功')
  fetchTree()
}

onMounted(() => {
  fetchTree()
})
</script>

<template>
  <div class="system-page">
    <section class="page-card">
      <div class="page-header">
        <div>
          <h2 class="page-title">权限管理</h2>
          <p class="page-desc">以树形结构维护目录、菜单、按钮与接口权限。</p>
        </div>
        <div class="header-actions">
          <el-button :icon="Refresh" @click="fetchTree">刷新</el-button>
          <el-button type="primary" :icon="Plus" @click="openCreateDialog()">新增权限</el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="treeData"
        row-key="id"
        border
        stripe
        default-expand-all
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="permissionName" label="权限名称" min-width="180" />
        <el-table-column prop="permissionCode" label="权限标识" min-width="180" />
        <el-table-column label="权限类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ permissionTypeLabel(row.permissionType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由/路径" min-width="180" show-overflow-tooltip />
        <el-table-column prop="httpMethod" label="请求方法" width="100">
          <template #default="{ row }">{{ row.httpMethod || '-' }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openCreateDialog(row)">新增</el-button>
            <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-form-item label="上级权限">
          <el-select v-model="form.parentId" placeholder="请选择上级权限" style="width: 100%">
            <el-option
              v-for="item in parentOptions"
              :key="item.id"
              :label="item.label"
              :value="item.id"
              :disabled="editingId === item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="form.permissionName" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item label="权限标识" prop="permissionCode">
          <el-input v-model="form.permissionCode" placeholder="如 system:user:list" />
        </el-form-item>
        <el-form-item label="权限类型" prop="permissionType">
          <el-select v-model="form.permissionType" placeholder="请选择权限类型" style="width: 100%">
            <el-option v-for="item in permissionTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="路由/路径">
          <el-input v-model="form.path" placeholder="菜单路由或 API 路径" />
        </el-form-item>
        <el-form-item label="请求方法">
          <el-select v-model="form.httpMethod" placeholder="接口权限可选" clearable style="width: 100%">
            <el-option v-for="item in httpMethodOptions" :key="item || 'empty'" :label="item || '无'" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="菜单图标，可选" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.system-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}
</style>
