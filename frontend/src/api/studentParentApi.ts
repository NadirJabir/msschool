import { apiRequest } from './client'
import type { ReportCard, Student } from './types'

export const studentParentApi = {
  ownReport: () => apiRequest<ReportCard>('/api/v1/students/me/report-card'),
  report: (studentId: number | string) => apiRequest<ReportCard>(`/api/v1/students/${encodeURIComponent(studentId)}/report-card`),
  children: () => apiRequest<Student[]>('/api/v1/students/me/children'),
}
