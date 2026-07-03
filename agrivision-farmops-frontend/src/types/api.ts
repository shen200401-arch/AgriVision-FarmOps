/** 后端统一返回结构 */
export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

/** 当前登录用户信息 */
export interface CurrentUser {
  id: number
  username: string
  nickname: string
  avatar?: string
  roles: string[]
  permissions: string[]
}

/** 登录请求参数 */
export interface LoginRequest {
  username: string
  password: string
}

/** 登录响应数据 */
export interface LoginResult {
  token: string
  tokenType: string
  expiresIn: number
  user: CurrentUser
}

/** 健康检查响应数据 */
export interface HealthInfo {
  application: string
  status: string
  serverTime: string
  javaVersion: string
}
