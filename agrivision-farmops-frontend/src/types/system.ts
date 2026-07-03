/** 分页结果 */
export interface PageResult<T> {
  total: number
  pages: number
  current: number
  size: number
  records: T[]
}

export interface RoleSimple {
  id: number
  roleName: string
  roleCode: string
}

export interface UserVO {
  id: number
  username: string
  nickname: string
  email?: string
  phone?: string
  avatar?: string
  status: number
  lastLoginTime?: string
  lastLoginIp?: string
  roles?: RoleSimple[]
  createTime?: string
  updateTime?: string
}

export interface UserPageQuery {
  pageNum?: number
  pageSize?: number
  username?: string
  nickname?: string
  status?: number | ''
}

export interface UserForm {
  username: string
  password?: string
  nickname: string
  email?: string
  phone?: string
  avatar?: string
  status: number
  roleIds: number[]
}

export interface RoleVO {
  id: number
  roleName: string
  roleCode: string
  description?: string
  status: number
  sort?: number
  permissionIds?: number[]
  createTime?: string
  updateTime?: string
}

export interface RolePageQuery {
  pageNum?: number
  pageSize?: number
  roleName?: string
  roleCode?: string
  status?: number | ''
}

export interface RoleForm {
  roleName: string
  roleCode: string
  description?: string
  status: number
  sort?: number
}

export interface PermissionTree {
  id: number
  parentId: number
  permissionName: string
  permissionCode: string
  permissionType: string
  path?: string
  httpMethod?: string
  icon?: string
  sort?: number
  status: number
  children?: PermissionTree[]
}

export interface PermissionForm {
  parentId: number
  permissionName: string
  permissionCode: string
  permissionType: string
  path?: string
  httpMethod?: string
  icon?: string
  sort?: number
  status: number
}

export interface LoginLogVO {
  id: number
  username: string
  loginIp?: string
  userAgent?: string
  status: number
  message?: string
  loginTime?: string
}

export interface LoginLogPageQuery {
  pageNum?: number
  pageSize?: number
  username?: string
  status?: number | ''
}

export interface OperationLogVO {
  id: number
  module?: string
  operation?: string
  methodName?: string
  requestMethod?: string
  requestUri?: string
  operatorId?: number
  operatorName?: string
  operationIp?: string
  requestParams?: string
  resultSummary?: string
  status: number
  errorMessage?: string
  operationTime?: string
  costMs?: number
}

export interface OperationLogPageQuery {
  pageNum?: number
  pageSize?: number
  module?: string
  operatorName?: string
  status?: number | ''
}
