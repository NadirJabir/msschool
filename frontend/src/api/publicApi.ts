import { apiRequest } from './client'
import type { BlogPostDetail, BlogPostSummary, Notice, Page, SchoolInfo } from './types'

export const publicApi = {
  schoolInfo: () => apiRequest<SchoolInfo>('/api/v1/public/school-info'),
  notices: (params: { page?: number; size?: number; category?: string; lang?: string } = {}) => {
    const query = new URLSearchParams()
    query.set('page', String(params.page ?? 0))
    query.set('size', String(params.size ?? 8))
    query.set('lang', params.lang ?? 'en')
    if (params.category) query.set('category', params.category)
    return apiRequest<Page<Notice>>(`/api/v1/public/notices?${query}`)
  },
  blogPosts: (params: { page?: number; size?: number; lang?: string } = {}) => {
    const query = new URLSearchParams()
    query.set('page', String(params.page ?? 0))
    query.set('size', String(params.size ?? 8))
    query.set('lang', params.lang ?? 'en')
    return apiRequest<Page<BlogPostSummary>>(`/api/v1/public/blog-posts?${query}`)
  },
  blogPost: (slug: string, lang = 'en') => {
    const query = new URLSearchParams({ lang })
    return apiRequest<BlogPostDetail>(`/api/v1/public/blog-posts/${encodeURIComponent(slug)}?${query}`)
  },
}
