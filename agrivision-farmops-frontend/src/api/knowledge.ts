import { request } from '@/api/request'
import type {
  KnowledgeArticleForm,
  KnowledgeArticleOptions,
  KnowledgeArticlePageQuery,
  KnowledgeArticleVO,
  PageResult,
} from '@/types/knowledge'

function buildParams(params: Record<string, unknown>) {
  const query: Record<string, unknown> = {}
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      query[key] = value
    }
  })
  return query
}

export function getKnowledgeArticlePageApi(params: KnowledgeArticlePageQuery) {
  return request<PageResult<KnowledgeArticleVO>>({
    url: '/api/knowledge/articles/page',
    method: 'get',
    params: buildParams(params as Record<string, unknown>),
  })
}

export function getKnowledgeArticleDetailApi(id: number) {
  return request<KnowledgeArticleVO>({
    url: `/api/knowledge/articles/${id}`,
    method: 'get',
  })
}

export function getKnowledgeArticleOptionsApi() {
  return request<KnowledgeArticleOptions>({
    url: '/api/knowledge/articles/options',
    method: 'get',
  })
}

export function createKnowledgeArticleApi(data: KnowledgeArticleForm) {
  return request<number>({
    url: '/api/knowledge/articles',
    method: 'post',
    data,
  })
}

export function updateKnowledgeArticleApi(id: number, data: KnowledgeArticleForm) {
  return request<void>({
    url: `/api/knowledge/articles/${id}`,
    method: 'put',
    data,
  })
}

export function deleteKnowledgeArticleApi(id: number) {
  return request<void>({
    url: `/api/knowledge/articles/${id}`,
    method: 'delete',
  })
}

export function updateKnowledgeArticlePublishStatusApi(id: number, publishStatus: string) {
  return request<void>({
    url: `/api/knowledge/articles/${id}/publish-status`,
    method: 'put',
    data: { publishStatus },
  })
}
