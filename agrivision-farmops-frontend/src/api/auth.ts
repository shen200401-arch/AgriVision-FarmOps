import { request } from '@/api/request'
import type { CurrentUser, LoginRequest, LoginResult } from '@/types/api'

export function loginApi(data: LoginRequest) {
  return request<LoginResult>({
    url: '/api/auth/login',
    method: 'post',
    data,
  })
}

export function logoutApi() {
  return request<void>({
    url: '/api/auth/logout',
    method: 'post',
  })
}

export function getProfileApi() {
  return request<CurrentUser>({
    url: '/api/auth/profile',
    method: 'get',
  })
}

export function getHealthApi() {
  return request<Record<string, unknown>>({
    url: '/api/health',
    method: 'get',
  })
}
