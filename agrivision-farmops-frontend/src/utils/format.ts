export function formatDateTime(value?: string | null): string {
  if (!value) return '-'
  return value.replace('T', ' ')
}

export function formatStatus(status?: number | null): string {
  if (status === 1) return '启用'
  if (status === 0) return '禁用'
  return '-'
}

export function formatSuccessStatus(status?: number | null): string {
  if (status === 1) return '成功'
  if (status === 0) return '失败'
  return '-'
}

export const PERMISSION_TYPE_MAP: Record<string, string> = {
  DIRECTORY: '目录',
  MENU: '菜单',
  BUTTON: '按钮',
  API: '接口',
}
