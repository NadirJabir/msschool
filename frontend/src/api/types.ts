export type Role = 'SUPER_ADMIN' | 'REGISTRAR' | 'TEACHER' | 'STUDENT' | 'PARENT'
export type Stream = 'GENERAL' | 'NATURAL_SCIENCE' | 'SOCIAL_SCIENCE'
export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED'
export type ManagementResource = 'academic-years' | 'sections' | 'students' | 'parents' | 'users' | 'parent-links' | 'teachers' | 'subjects' | 'teaching-assignments' | 'assessments' | 'attendance-records' | 'scores' | 'notices' | 'blog-posts' | 'audit-logs'

export interface TokenResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  role?: Role
  userNumber: string
}

export interface SchoolInfo {
  name: string
  location: string
  grades: string[]
  streams: Stream[]
  languages: string[]
}

export interface Notice {
  id: number
  category: string
  title: string
  body: string
  publishedAt: string
}

export interface BlogPostSummary {
  id: number
  slug: string
  title: string
  excerpt: string
  publishedAt: string
}

export interface BlogPostDetail extends BlogPostSummary {
  body: string
}

export interface ManagedBlogPost {
  id: number
  slug: string
  titleEn: string
  titleOm: string | null
  titleAm: string | null
  excerptEn: string | null
  excerptOm: string | null
  excerptAm: string | null
  bodyEn: string
  bodyOm: string | null
  bodyAm: string | null
  published: boolean
  publishedAt: string | null
  createdBy: number | null
  createdAt: string
}

export interface Page<T> {
  content: T[]
  totalPages: number
  totalElements: number
  number: number
  size: number
}

export interface ReportCard {
  studentId: number
  studentName: string
  subjects: { subjectId: number; subject: string; scorePercent: number }[]
  termAverages: Record<string, number>
  attendanceCounts: Partial<Record<AttendanceStatus, number>>
}

export interface TeachingAssignment {
  id: number
  teacherId: number
  subjectId: number
  sectionId: number
  academicYearId: number
}

export interface Assessment {
  id: number
  assignmentId: number
  title: string
  term: number
  weight: number
  maxRawScore: number
  locked: boolean
}

export interface Student {
  id: number
  studentNumber: string
  firstName: string
  middleName?: string
  lastName: string
  sectionId: number
}

export interface StudentRosterEntry {
  id: number
  studentNumber: string
  firstName: string
  middleName?: string
  lastName: string
  sectionId: number
}

export interface AcademicYear {
  id: number
  name: string
  startDate: string
  endDate: string
  current: boolean
}

export interface Section {
  id: number
  name: string
  grade: number
  stream: Stream
  academicYearId: number
}

export interface ManagedTeacher {
  id: number
  userId: number
  employeeNumber: string
  firstName: string
  lastName: string
  active: boolean
}

export interface Subject {
  id: number
  code: string
  name: string
  grade: number
  stream: Stream
  active: boolean
}

export interface ManagedUser {
  id: number
  userNumber: string
  username: string
  role: Role
  enabled: boolean
}

export interface AuditLog {
  id: number
  actorUserId: number | null
  action: string
  entityType: string
  entityId: number | null
  details: Record<string, unknown>
  occurredAt: string
}

export interface ManagedAttendanceRecord {
  id: number
  studentId: number
  sectionId: number
  attendanceDate: string
  status: AttendanceStatus
  note: string | null
  recordedBy: number
}

export interface ManagedScore {
  id: number
  assessmentId: number
  studentId: number
  rawScore: number
  remarks: string | null
  enteredBy: number
  updatedAt: string
}
