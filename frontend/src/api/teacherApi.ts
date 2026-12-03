import { apiRequest, jsonBody } from './client'
import type { Assessment, AttendanceStatus, StudentRosterEntry, TeachingAssignment } from './types'

export const teacherApi = {
  assignments: () => apiRequest<TeachingAssignment[]>('/api/v1/teacher/assignments'),
  assessments: (assignmentId: number | string) =>
    apiRequest<Assessment[]>(`/api/v1/teacher/assignments/${encodeURIComponent(assignmentId)}/assessments`),
  students: (assignmentId: number | string) =>
    apiRequest<StudentRosterEntry[]>(`/api/v1/teacher/assignments/${encodeURIComponent(assignmentId)}/students`),
  recordAttendance: (data: { sectionId: number; attendanceDate: string; records: { studentId: number; status: AttendanceStatus }[] }) =>
    apiRequest('/api/v1/teacher/attendance', { method: 'POST', body: jsonBody(data) }),
  createAssessment: (data: { assignmentId: number; title: string; term: number; weight: number; maxRawScore: number }) =>
    apiRequest<Assessment>('/api/v1/teacher/assessments', { method: 'POST', body: jsonBody(data) }),
  recordScores: (id: number | string, scores: { studentId: number; rawScore: number; remarks?: string }[]) =>
    apiRequest(`/api/v1/teacher/assessments/${encodeURIComponent(id)}/scores`, {
      method: 'POST', body: jsonBody({ scores }),
    }),
}
