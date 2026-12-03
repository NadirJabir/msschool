import { apiRequest, jsonBody } from './client'
import type { AcademicYear, Assessment, AuditLog, ManagedAttendanceRecord, ManagedBlogPost, ManagedScore, ManagedTeacher, ManagedUser, Page, Section, Stream, Student, Subject, TeachingAssignment } from './types'

export interface ManagedNotice {
  id: number
  category: string
  titleEn: string
  titleOm: string | null
  titleAm: string | null
  bodyEn: string
  bodyOm: string | null
  bodyAm: string | null
  published: boolean
  publishedAt: string | null
}

export const registrarApi = {
  years: (page = 0, size = 20) => apiRequest<Page<AcademicYear>>(`/api/v1/admin/academic-years?page=${page}&size=${size}`),
  sections: (page = 0, size = 20) => apiRequest<Page<Section>>(`/api/v1/admin/sections?page=${page}&size=${size}`),
  students: (page = 0, size = 20) => apiRequest<Page<Student & { active: boolean }>>(`/api/v1/admin/students?page=${page}&size=${size}`),
  parents: (page = 0, size = 20) => apiRequest<Page<ManagedUser>>(`/api/v1/admin/parents?page=${page}&size=${size}`),
  users: (page = 0, size = 20) => apiRequest<Page<ManagedUser>>(`/api/v1/admin/users?page=${page}&size=${size}`),
  teachers: (page = 0, size = 20) => apiRequest<Page<ManagedTeacher>>(`/api/v1/admin/teachers?page=${page}&size=${size}`),
  subjects: (page = 0, size = 20) => apiRequest<Page<Subject>>(`/api/v1/admin/subjects?page=${page}&size=${size}`),
  assignments: (page = 0, size = 20) => apiRequest<Page<TeachingAssignment>>(`/api/v1/admin/teaching-assignments?page=${page}&size=${size}`),
  parentLinks: (page = 0, size = 20) => apiRequest<Page<{ parentUserId: number; studentId: number; relationship: string | null }>>(`/api/v1/admin/parent-links?page=${page}&size=${size}`),
  notices: (page = 0, size = 20) => apiRequest<Page<ManagedNotice>>(`/api/v1/admin/notices?page=${page}&size=${size}`),
  blogPosts: (page = 0, size = 10) => apiRequest<Page<ManagedBlogPost>>(`/api/v1/admin/blog-posts?page=${page}&size=${size}`),
  auditLogs: (page = 0, size = 20) => apiRequest<Page<AuditLog>>(`/api/v1/admin/audit-logs?page=${page}&size=${size}`),
  assessments: (page = 0, size = 20) => apiRequest<Page<Assessment>>(`/api/v1/admin/assessments?page=${page}&size=${size}`),
  attendanceRecords: (page = 0, size = 20) => apiRequest<Page<ManagedAttendanceRecord>>(`/api/v1/admin/attendance-records?page=${page}&size=${size}`),
  scores: (page = 0, size = 20) => apiRequest<Page<ManagedScore>>(`/api/v1/admin/scores?page=${page}&size=${size}`),
  createYear: (data: { name: string; startDate: string; endDate: string }) =>
    apiRequest('/api/v1/admin/academic-years', { method: 'POST', body: jsonBody(data) }),
  activateYear: (id: number | string) =>
    apiRequest(`/api/v1/admin/academic-years/${encodeURIComponent(id)}/activate`, { method: 'POST' }),
  createSection: (data: { name: string; grade: number; stream: Stream; academicYearId: number }) =>
    apiRequest('/api/v1/admin/sections', { method: 'POST', body: jsonBody(data) }),
  enrollStudent: (data: Record<string, string | number | undefined>) =>
    apiRequest<{ id: number }>('/api/v1/admin/students', { method: 'POST', body: jsonBody(data) }),
  createParent: (data: { username: string; initialPassword: string }) =>
    apiRequest<{ id: number; userNumber: string; username: string; role: string }>('/api/v1/admin/parents', { method: 'POST', body: jsonBody(data) }),
  createRegistrar: (data: { username: string; initialPassword: string }) =>
    apiRequest('/api/v1/admin/users/registrars', { method: 'POST', body: jsonBody(data) }),
  linkParent: (data: { parentUserId: number; studentId: number; relationship?: string }) =>
    apiRequest('/api/v1/admin/parent-links', { method: 'POST', body: jsonBody(data) }),
  createTeacher: (data: Record<string, string>) =>
    apiRequest('/api/v1/admin/teachers', { method: 'POST', body: jsonBody(data) }),
  createSubject: (data: { code: string; name: string; grade: number; stream: Stream }) =>
    apiRequest('/api/v1/admin/subjects', { method: 'POST', body: jsonBody(data) }),
  createNotice: (data: { category: string; titleEn: string; titleOm?: string; titleAm?: string; bodyEn: string; bodyOm?: string; bodyAm?: string; published: boolean }) =>
    apiRequest('/api/v1/admin/notices', { method: 'POST', body: jsonBody(data) }),
  createBlogPost: (data: { titleEn: string; titleOm?: string; titleAm?: string; excerptEn?: string; excerptOm?: string; excerptAm?: string; bodyEn: string; bodyOm?: string; bodyAm?: string; published: boolean }) =>
    apiRequest('/api/v1/admin/blog-posts', { method: 'POST', body: jsonBody(data) }),
  createManagedAssessment: (data: { assignmentId: number; title: string; term: number; weight: number; maxRawScore: number }) =>
    apiRequest('/api/v1/admin/assessments', { method: 'POST', body: jsonBody(data) }),
  createAttendanceRecord: (data: { studentId: number; sectionId: number; attendanceDate: string; status: string; note?: string }) =>
    apiRequest('/api/v1/admin/attendance-records', { method: 'POST', body: jsonBody(data) }),
  createManagedScore: (data: { assessmentId: number; studentId: number; rawScore: number; remarks?: string }) =>
    apiRequest('/api/v1/admin/scores', { method: 'POST', body: jsonBody(data) }),
  assignTeacher: (data: { teacherId: number; subjectId: number; sectionId: number; academicYearId: number }) =>
    apiRequest('/api/v1/admin/teaching-assignments', { method: 'POST', body: jsonBody(data) }),
  update: (resource: string, id: number | string, data: unknown) =>
    apiRequest(`/api/v1/admin/${resource}/${encodeURIComponent(id)}`, { method: 'PUT', body: jsonBody(data) }),
  updateUser: (id: number | string, data: { username: string; enabled: boolean; newPassword?: string }) =>
    apiRequest(`/api/v1/admin/users/${encodeURIComponent(id)}`, { method: 'PUT', body: jsonBody(data) }),
  remove: (resource: string, id: number | string) =>
    apiRequest<void>(`/api/v1/admin/${resource}/${encodeURIComponent(id)}`, { method: 'DELETE' }),
  reactivateStudent: (id: number | string) =>
    apiRequest(`/api/v1/admin/students/${encodeURIComponent(id)}/reactivate`, { method: 'POST' }),
  updateNotice: (id: number | string, data: unknown) =>
    apiRequest(`/api/v1/admin/notices/${encodeURIComponent(id)}`, { method: 'PUT', body: jsonBody(data) }),
  updateParentLink: (parentId: number | string, studentId: number | string, relationship: string) =>
    apiRequest(`/api/v1/admin/parent-links/${encodeURIComponent(parentId)}/${encodeURIComponent(studentId)}`, {
      method: 'PUT', body: jsonBody({ relationship }),
    }),
  removeParentLink: (parentId: number | string, studentId: number | string) =>
    apiRequest<void>(`/api/v1/admin/parent-links/${encodeURIComponent(parentId)}/${encodeURIComponent(studentId)}`, { method: 'DELETE' }),
}
