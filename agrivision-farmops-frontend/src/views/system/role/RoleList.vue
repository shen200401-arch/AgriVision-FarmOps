<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type TreeInstance } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  assignRolePermissionsApi,
  createRoleApi,
  deleteRoleApi,
  getPermissionTreeApi,
  getRoleDetailApi,
  getRolePageApi,
  updateRoleApi,
} from '@/api/system'
import type { PermissionTree, RoleForm, RoleVO } from '@/types/system'
import { formatDateTime, formatStatus } from '@/utils/format'

const loading = ref(false)
const tableData = ref<RoleVO[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: '',
  roleCode: '',
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)

const permissionDialogVisible = ref(false)
const permissionLoading = ref(false)
const permissionSubmitLoading = ref(false)
const permissionTree = ref<PermissionTree[]>([])
const permissionTreeRef = ref<TreeInstance>()
const currentRoleId = ref<number | null>(null)
const currentRoleName = ref('')

const defaultForm = (): RoleForm => ({
  roleName: '',
  roleCode: '',
  description: '',
  status: 1,
  sort: 1,
})

const form = reactive<RoleForm>(defaultForm())

const rules: FormRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [
    { required: true, message: '请输入角色标识', trigger: 'blur' },
    { pattern: /^[A-Z][A-Z0-9_]{1,49}$/, message: '角色标识格式不正确', trigger: 'blur' },
  ],
}

async function fetchList() {
  loading.value = true
  try {
    const result = await getRolePageApi({ ...query })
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
  query.roleName = ''
  query.roleCode = ''
  query.pageNum = 1
  fetchList()
}

function resetForm() {
  Object.assign(form, defaultForm())
  editingId.value = null
  formRef.value?.clearValidate()
}

function openCreateDialog() {
  resetForm()
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

async function openEditDialog(row: RoleVO) {
  resetForm()
  dialogTitle.value = '编辑角色'
  editingId.value = row.id
  dialogVisible.value = true

  const result = await getRoleDetailApi(row.id)
  const detail = result.data
  form.roleName = detail.roleName
  form.roleCode = detail.roleCode
  form.description = detail.description || ''
  form.status = detail.status ?? 1
  form.sort = detail.sort ?? 1
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (editingId.value) {
      await updateRoleApi(editingId.value, { ...form })
      ElMessage.success('角色更新成功')
    } else {
      await createRoleApi({ ...form })
      ElMessage.success('角色创建成功')
    }
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: RoleVO) {
  await ElMessageBox.confirm(`确定删除角色「${row.roleName}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })

  await deleteRoleApi(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

async function openPermissionDialog(row: RoleVO) {
  currentRoleId.value = row.id
  currentRoleName.value = row.roleName
  permissionDialogVisible.value = true
  permissionLoading.value = true

  try {
    const [treeResult, roleResult] = await Promise.all([
      getPermissionTreeApi(),
      getRoleDetailApi(row.id),
    ])
    permissionTree.value = treeResult.data || []
    const checkedIds = roleResult.data.permissionIds || []

    await nextTick()
    permissionTreeRef.value?.setCheckedKeys(checkedIds, false)
  } finally {
    permissionLoading.value = false
  }
}

async function handleAssignPermissions() {
  if (!currentRoleId.value || !permissionTreeRef.value) return

  permissionSubmitLoading.value = true
  try {
    const checked = permissionTreeRef.value.getCheckedKeys(false) as number[]
    const halfChecked = permissionTreeRef.value.getHalfCheckedKeys() as number[]
    const permissionIds = [...new Set([...halfChecked, ...checked])]

    await assignRolePermissionsApi(currentRoleId.value, permissionIds)
    ElMessage.success('权限分配成功')
    permissionDialogVisible.value = false
    fetchList()
  } finally {
    permissionSubmitLoading.value = false
  }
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
          <h2 class="page-title">角色管理</h2>
          <p class="page-desc">维护系统角色信息，并为角色分配菜单与按钮权限。</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">新增角色</el-button>
      </div>

      <el-form :inline="true" class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="角色名称">
          <el-input v-model="query.roleName" placeholder="请输入角色名称" clearable />
        </el-form-item>
        <el-form-item label="角色标识">
          <el-input v-model="query.roleCode" placeholder="请输入角色标识" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="roleName" label="角色名称" min-width="140" />
        <el-table-column prop="roleCode" label="角色标识" min-width="140" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="权限数量" width="100">
          <template #default="{ row }">{{ row.permissionIds?.length || 0 }}</template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="primary" @click="openPermissionDialog(row)">分配权限</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="如 ADMIN、FARM_MANAGER" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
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

    <el-dialog
      v-model="permissionDialogVisible"
      :title="`分配权限 - ${currentRoleName}`"
      width="560px"
      destroy-on-close
    >
      <div v-loading="permissionLoading" class="permission-tree-wrap">
        <el-tree
          ref="permissionTreeRef"
          :data="permissionTree"
          node-key="id"
          show-checkbox
          default-expand-all
          :props="{ label: 'permissionName', children: 'children' }"
        >
          <template #default="{ data }">
            <span>{{ data.permissionName }}</span>
            <span class="tree-code">{{ data.permissionCode }}</span>
          </template>
        </el-tree>
      </div>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="permissionSubmitLoading" @click="handleAssignPermissions">
          保存
        </el-button>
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

.search-form {
  margin-bottom: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.permission-tree-wrap {
  min-height: 360px;
  max-height: 480px;
  overflow: auto;
  padding: 8px 0;
}

.tree-code {
  margin-left: 8px;
  font-size: 12px;
  color: var(--av-text-secondary);
}
</style>
