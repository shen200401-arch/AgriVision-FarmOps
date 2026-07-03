import { request } from '@/api/request'
import type {
  LoginLogPageQuery,
  LoginLogVO,
  OperationLogPageQuery,
  OperationLogVO,
  PageResult,
  PermissionForm,
  PermissionTree,
  RoleForm,
  RolePageQuery,
  RoleVO,
  UserForm,
  UserPageQuery,
  UserVO,
} from '@/types/system'

function buildParams(params: Record<string, unknown>) {
  const query: Record<string, unknown> = {}
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      query[key] = value
    }
  })
  return query
}

// ---------- 用户管理 ----------
export function getUserPageApi(params: UserPageQuery) {
  return request<PageResult<UserVO>>({
    url: '/api/system/users/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getUserDetailApi(id: number) {
  return request<UserVO>({
    url: `/api/system/users/${id}`,
    method: 'get',
  })
}

export function createUserApi(data: UserForm) {
  return request<number>({
    url: '/api/system/users',
    method: 'post',
    data,
  })
}

export function updateUserApi(id: number, data: Partial<UserForm>) {
  return request<void>({
    url: `/api/system/users/${id}`,
    method: 'put',
    data,
  })
}

export function deleteUserApi(id: number) {
  return request<void>({
    url: `/api/system/users/${id}`,
    method: 'delete',
  })
}

export function updateUserStatusApi(id: number, status: number) {
  return request<void>({
    url: `/api/system/users/${id}/status`,
    method: 'put',
    data: { status },
  })
}

// ---------- 角色管理 ----------
export function getRolePageApi(params: RolePageQuery) {
  return request<PageResult<RoleVO>>({
    url: '/api/system/roles/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getRoleDetailApi(id: number) {
  return request<RoleVO>({
    url: `/api/system/roles/${id}`,
    method: 'get',
  })
}

export function createRoleApi(data: RoleForm) {
  return request<number>({
    url: '/api/system/roles',
    method: 'post',
    data,
  })
}

export function updateRoleApi(id: number, data: RoleForm) {
  return request<void>({
    url: `/api/system/roles/${id}`,
    method: 'put',
    data,
  })
}

export function deleteRoleApi(id: number) {
  return request<void>({
    url: `/api/system/roles/${id}`,
    method: 'delete',
  })
}

export function assignRolePermissionsApi(id: number, permissionIds: number[]) {
  return request<void>({
    url: `/api/system/roles/${id}/permissions`,
    method: 'put',
    data: { permissionIds },
  })
}

// ---------- 权限管理 ----------
export function getPermissionTreeApi() {
  return request<PermissionTree[]>({
    url: '/api/system/permissions/tree',
    method: 'get',
  })
}

export function getPermissionDetailApi(id: number) {
  return request<PermissionTree>({
    url: `/api/system/permissions/${id}`,
    method: 'get',
  })
}

export function createPermissionApi(data: PermissionForm) {
  return request<number>({
    url: '/api/system/permissions',
    method: 'post',
    data,
  })
}

export function updatePermissionApi(id: number, data: PermissionForm) {
  return request<void>({
    url: `/api/system/permissions/${id}`,
    method: 'put',
    data,
  })
}

export function deletePermissionApi(id: number) {
  return request<void>({
    url: `/api/system/permissions/${id}`,
    method: 'delete',
  })
}

// ---------- 日志管理 ----------
export function getLoginLogPageApi(params: LoginLogPageQuery) {
  return request<PageResult<LoginLogVO>>({
    url: '/api/system/login-logs/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getOperationLogPageApi(params: OperationLogPageQuery) {
  return request<PageResult<OperationLogVO>>({
    url: '/api/system/operation-logs/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}
