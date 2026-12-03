<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { SCHOOL_RECORDS_CHANGED_EVENT } from '../api/client'
import { registrarApi } from '../api/registrarApi'
import type { AcademicYear, Assessment, ManagementResource, ManagedTeacher, Page, Section, Student, Subject, TeachingAssignment } from '../api/types'
import StatusMessage from './StatusMessage.vue'

const props = defineProps<{ superAdmin?: boolean; resource?: ManagementResource }>()
const { t } = useI18n()
type Row = Record<string, unknown>
type EditValue = string | number | boolean | null
const idFields = new Set(['id', 'userNumber', 'academicYearId', 'sectionId', 'parentUserId', 'studentId', 'teacherId', 'subjectId', 'assignmentId', 'assessmentId', 'actorUserId', 'entityId', 'recordedBy', 'enteredBy'])
const resources: { id: ManagementResource; label: string; columns: string[]; editable: string[]; remove: boolean }[] = [
  { id: 'academic-years', label: 'academicYear', columns: ['id', 'name', 'startDate', 'endDate', 'current'], editable: ['name', 'startDate', 'endDate'], remove: true },
  { id: 'sections', label: 'sections', columns: ['id', 'name', 'grade', 'stream', 'academicYearId'], editable: ['name', 'grade', 'stream', 'academicYearId'], remove: true },
  { id: 'students', label: 'students', columns: ['id', 'studentNumber', 'firstName', 'lastName', 'sectionId', 'active'], editable: ['studentNumber', 'firstName', 'middleName', 'lastName', 'dateOfBirth', 'gender', 'sectionId', 'enrolledOn'], remove: true },
  { id: 'parents', label: 'parents', columns: ['userNumber', 'username', 'role', 'enabled'], editable: ['username', 'enabled', 'newPassword'], remove: true },
  { id: 'users', label: 'users', columns: ['userNumber', 'username', 'role', 'enabled'], editable: ['username', 'enabled', 'newPassword'], remove: true },
  { id: 'parent-links', label: 'parentLinks', columns: ['parentUserId', 'studentId', 'relationship'], editable: ['relationship'], remove: true },
  { id: 'teachers', label: 'teachers', columns: ['id', 'employeeNumber', 'firstName', 'lastName', 'active'], editable: ['employeeNumber', 'firstName', 'lastName', 'active'], remove: true },
  { id: 'subjects', label: 'subjects', columns: ['id', 'code', 'name', 'grade', 'stream', 'active'], editable: ['code', 'name', 'grade', 'stream', 'active'], remove: true },
  { id: 'teaching-assignments', label: 'assignments', columns: ['id', 'teacherId', 'subjectId', 'sectionId', 'academicYearId'], editable: ['teacherId', 'subjectId', 'sectionId', 'academicYearId'], remove: true },
  { id: 'assessments', label: 'assessments', columns: ['id', 'assignmentId', 'title', 'term', 'weight', 'maxRawScore', 'locked'], editable: ['title', 'term', 'weight', 'maxRawScore', 'locked'], remove: true },
  { id: 'attendance-records', label: 'attendanceRecords', columns: ['id', 'studentId', 'sectionId', 'attendanceDate', 'status', 'note', 'recordedBy'], editable: ['studentId', 'sectionId', 'attendanceDate', 'status', 'note'], remove: true },
  { id: 'scores', label: 'scores', columns: ['id', 'assessmentId', 'studentId', 'rawScore', 'remarks', 'enteredBy', 'updatedAt'], editable: ['assessmentId', 'studentId', 'rawScore', 'remarks'], remove: true },
  { id: 'notices', label: 'notices', columns: ['id', 'category', 'titleEn', 'published', 'publishedAt'], editable: ['category', 'titleEn', 'titleOm', 'titleAm', 'bodyEn', 'bodyOm', 'bodyAm', 'published'], remove: true },
  { id: 'blog-posts', label: 'blog', columns: ['id', 'slug', 'titleEn', 'published', 'publishedAt'], editable: ['titleEn', 'titleOm', 'titleAm', 'excerptEn', 'excerptOm', 'excerptAm', 'bodyEn', 'bodyOm', 'bodyAm', 'published'], remove: true },
  { id: 'audit-logs', label: 'audit', columns: ['id', 'action', 'entityType', 'entityId', 'actorUserId', 'occurredAt'], editable: [], remove: false },
]
const selected = ref<ManagementResource>(props.resource ?? 'academic-years')
const pageIndex = ref(0)
const page = ref<Page<unknown> | null>(null)
const loading = ref(false)
const error = ref('')
const saving = ref(false)
const saved = ref(false)
const editRow = ref<Row | null>(null)
const editValues = ref<Record<string, EditValue>>({})
const editLookups = ref({
  years: [] as AcademicYear[],
  sections: [] as Section[],
  students: [] as (Student & { active?: boolean })[],
  teachers: [] as ManagedTeacher[],
  subjects: [] as Subject[],
  assignments: [] as TeachingAssignment[],
  assessments: [] as Assessment[],
})
let pageRequestId = 0
const linkedFields = new Set(['sectionId', 'academicYearId', 'teacherId', 'subjectId', 'assignmentId', 'assessmentId', 'studentId'])
const selectedResource = computed(() => resources.find((resource) => resource.id === selected.value)!)
const resourceTitleKey = (resource: typeof resources[number]) =>
  resource.id === 'blog-posts' ? 'blog.management' : `crud.resources.${resource.label}`
const selectedResourceTitleKey = computed(() => resourceTitleKey(selectedResource.value))
const availableResources = computed(() => resources.filter((resource) => {
  if (props.resource && resource.id !== props.resource) return false
  return props.superAdmin || !['audit-logs', 'users'].includes(resource.id)
}))
const entries = computed(() => (page.value?.content ?? []).map(toRow))

function toRow(value: unknown): Row {
  return value !== null && typeof value === 'object' && !Array.isArray(value) ? value as Row : {}
}
function asPage<T>(value: Page<T>): Page<unknown> { return value as Page<unknown> }
async function fetchPage(): Promise<Page<unknown>> {
  switch (selected.value) {
    case 'academic-years': return asPage(await registrarApi.years(pageIndex.value))
    case 'sections': return asPage(await registrarApi.sections(pageIndex.value))
    case 'students': return asPage(await registrarApi.students(pageIndex.value))
    case 'parents': return asPage(await registrarApi.parents(pageIndex.value))
    case 'users': return asPage(await registrarApi.users(pageIndex.value))
    case 'parent-links': return asPage(await registrarApi.parentLinks(pageIndex.value))
    case 'teachers': return asPage(await registrarApi.teachers(pageIndex.value))
    case 'subjects': return asPage(await registrarApi.subjects(pageIndex.value))
    case 'teaching-assignments': return asPage(await registrarApi.assignments(pageIndex.value))
    case 'assessments': return asPage(await registrarApi.assessments(pageIndex.value))
    case 'attendance-records': return asPage(await registrarApi.attendanceRecords(pageIndex.value))
    case 'scores': return asPage(await registrarApi.scores(pageIndex.value))
    case 'notices': return asPage(await registrarApi.notices(pageIndex.value))
    case 'blog-posts': return asPage(await registrarApi.blogPosts(pageIndex.value))
    case 'audit-logs': return asPage(await registrarApi.auditLogs(pageIndex.value))
  }
}
async function load(preserveSaved = false): Promise<void> {
  const requestId = ++pageRequestId
  loading.value = true; error.value = ''
  if (!preserveSaved) saved.value = false
  try {
    const result = await fetchPage()
    if (requestId === pageRequestId) page.value = result
  } catch (reason) {
    if (requestId === pageRequestId) error.value = reason instanceof Error ? reason.message : 'common.error'
  } finally {
    if (requestId === pageRequestId) loading.value = false
  }
}
watch([selected, pageIndex], () => void load())
watch(() => props.resource, (resource) => {
  if (resource) selected.value = resource
})
function refreshWhenVisible(): void {
  if (document.visibilityState !== 'visible') return
  void load(true)
  if (editRow.value) {
    void loadEditLookups(selected.value).catch((reason: unknown) => {
      error.value = reason instanceof Error ? reason.message : 'common.error'
    })
  }
}

onMounted(() => {
  window.addEventListener(SCHOOL_RECORDS_CHANGED_EVENT, refreshWhenVisible)
  window.addEventListener('focus', refreshWhenVisible)
  document.addEventListener('visibilitychange', refreshWhenVisible)
  void load()
})
onBeforeUnmount(() => {
  window.removeEventListener(SCHOOL_RECORDS_CHANGED_EVENT, refreshWhenVisible)
  window.removeEventListener('focus', refreshWhenVisible)
  document.removeEventListener('visibilitychange', refreshWhenVisible)
})

function fieldValue(row: Row, field: string): EditValue {
  const value = row[field]
  if (value === null || typeof value === 'string' || typeof value === 'number' || typeof value === 'boolean') return value
  return ''
}
function displayValue(row: Row, field: string): string {
  const value = row[field]
  if (typeof value === 'number' && idFields.has(field)) return String(value).padStart(4, '0')
  return String(value ?? '—')
}
function fieldPlaceholder(field: string): string {
  if (['dateOfBirth', 'enrolledOn', 'startDate', 'endDate', 'attendanceDate'].includes(field)) return ''
  if (['academicYearId', 'sectionId', 'parentUserId', 'studentId', 'teacherId', 'subjectId'].includes(field)) return t('formHints.recordId')
  const hint = field === 'name' ? (selected.value === 'sections' ? 'sectionName' : 'yearName')
    : field === 'newPassword' ? 'initialPassword'
      : field === 'title' ? 'assessmentTitle'
        : field === 'code' ? 'subjectCode'
        : field === 'assignmentId' ? 'assignmentId'
          : field === 'assessmentId' ? 'assessmentId'
            : field
  const supportedHints = ['username', 'initialPassword', 'studentNumber', 'employeeNumber', 'firstName', 'middleName', 'lastName', 'yearName', 'grade', 'relationship', 'subjectCode', 'subjectName', 'assessmentTitle', 'term', 'weight', 'maxRawScore', 'rawScore', 'category', 'titleEn', 'titleOm', 'titleAm', 'bodyEn', 'bodyOm', 'bodyAm', 'note', 'remarks']
  return supportedHints.includes(hint) ? t(`formHints.${hint}`) : ''
}
const genderValues = ['FEMALE', 'MALE', 'OTHER', 'UNSPECIFIED']
async function loadAll<T>(fetchPage: (page: number, size: number) => Promise<Page<T>>): Promise<T[]> {
  const result: T[] = []
  let page = 0
  let totalPages = 1
  while (page < totalPages) {
    const response = await fetchPage(page, 100)
    result.push(...response.content)
    totalPages = response.totalPages
    page += 1
  }
  return result
}
async function loadEditLookups(resource: ManagementResource): Promise<void> {
  const requests: Promise<void>[] = []
  const load = <T>(fetch: (page: number, size: number) => Promise<Page<T>>, set: (items: T[]) => void) => {
    requests.push(loadAll(fetch).then(set))
  }
  if (resource === 'students') load(registrarApi.sections, (items) => { editLookups.value.sections = items })
  if (resource === 'teaching-assignments') {
    load(registrarApi.teachers, (items) => { editLookups.value.teachers = items })
    load(registrarApi.subjects, (items) => { editLookups.value.subjects = items })
    load(registrarApi.sections, (items) => { editLookups.value.sections = items })
    load(registrarApi.years, (items) => { editLookups.value.years = items })
  }
  if (resource === 'assessments') {
    load(registrarApi.assignments, (items) => { editLookups.value.assignments = items })
    load(registrarApi.teachers, (items) => { editLookups.value.teachers = items })
    load(registrarApi.subjects, (items) => { editLookups.value.subjects = items })
    load(registrarApi.sections, (items) => { editLookups.value.sections = items })
    load(registrarApi.years, (items) => { editLookups.value.years = items })
  }
  if (resource === 'attendance-records') {
    load(registrarApi.students, (items) => { editLookups.value.students = items })
    load(registrarApi.sections, (items) => { editLookups.value.sections = items })
  }
  if (resource === 'scores') {
    load(registrarApi.assessments, (items) => { editLookups.value.assessments = items })
    load(registrarApi.students, (items) => { editLookups.value.students = items })
  }
  await Promise.all(requests)
}
async function beginEdit(row: Row): Promise<void> {
  editRow.value = row
  editValues.value = Object.fromEntries(selectedResource.value.editable.map((field) => [field, fieldValue(row, field)]))
  if (selected.value === 'parents') editValues.value.newPassword = ''
  error.value = ''
  try {
    await loadEditLookups(selected.value)
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : 'common.error'
  }
}
function linkedOptions(field: string): { id: number; label: string }[] {
  const options = editLookups.value
  const formatId = (id: number) => String(id).padStart(4, '0')
  const assignmentLabel = (item: TeachingAssignment) => {
    const subject = options.subjects.find((entry) => entry.id === item.subjectId)
    const section = options.sections.find((entry) => entry.id === item.sectionId)
    const teacher = options.teachers.find((entry) => entry.id === item.teacherId)
    const year = options.years.find((entry) => entry.id === item.academicYearId)
    return [
      formatId(item.id),
      subject?.name ?? `${t('portal.subjectName')} ${formatId(item.subjectId)}`,
      section ? `${section.name} · ${t('portal.grade')} ${section.grade}` : `${t('portal.sectionName')} ${formatId(item.sectionId)}`,
      teacher ? `${teacher.firstName} ${teacher.lastName}` : `${t('portal.teacher')} ${formatId(item.teacherId)}`,
      year?.name ?? `${t('portal.academicYear')} ${formatId(item.academicYearId)}`,
    ].join(' · ')
  }
  if (field === 'sectionId') return options.sections.map((item) => ({ id: item.id, label: `${formatId(item.id)} · ${item.name} · Grade ${item.grade}` }))
  if (field === 'academicYearId') return options.years.map((item) => ({ id: item.id, label: `${formatId(item.id)} · ${item.name}` }))
  if (field === 'teacherId') return options.teachers.map((item) => ({ id: item.id, label: `${formatId(item.id)} · ${item.firstName} ${item.lastName}` }))
  if (field === 'subjectId') return options.subjects.map((item) => ({ id: item.id, label: `${formatId(item.id)} · ${item.name}` }))
  if (field === 'assignmentId') return options.assignments.map((item) => ({ id: item.id, label: assignmentLabel(item) }))
  if (field === 'assessmentId') return options.assessments.map((item) => ({ id: item.id, label: `${formatId(item.id)} · ${item.title}` }))
  if (field === 'studentId') return options.students.map((item) => ({ id: item.id, label: `${formatId(item.id)} · ${item.firstName} ${item.lastName}` }))
  return []
}
function linkedResource(field: string): { path: string; label: string } {
  if (field === 'sectionId') return { path: '/workspace/sections', label: 'sections' }
  if (field === 'academicYearId') return { path: '/workspace/academic-years', label: 'academicYear' }
  if (field === 'teacherId') return { path: '/workspace/teachers', label: 'teachers' }
  if (field === 'subjectId') return { path: '/workspace/subjects', label: 'subjects' }
  if (field === 'assignmentId') return { path: '/workspace/assignments', label: 'assignments' }
  if (field === 'assessmentId') return { path: '/workspace/assessments', label: 'assessments' }
  return { path: '/workspace/students', label: 'students' }
}
function requestBody(): Row {
  const result: Row = { ...editValues.value }
  const id = String(editRow.value?.id ?? '')
  for (const field of ['academicYearId', 'sectionId', 'parentUserId', 'studentId', 'teacherId', 'subjectId', 'assignmentId', 'assessmentId']) {
    if (result[field] !== undefined && result[field] !== null && result[field] !== '') {
      const numericId = Number(result[field])
      if (!Number.isSafeInteger(numericId) || numericId < 1 || numericId > 9999) {
        throw new Error('IDs must be whole numbers from 0001 to 9999.')
      }
      result[field] = numericId
    }
  }
  if (selected.value === 'students') {
    result.dateOfBirth = result.dateOfBirth || null
    result.middleName = result.middleName || null
    result.gender = result.gender || null
  }
  if (selected.value === 'parents' && !result.newPassword) delete result.newPassword
  if (selected.value === 'users' && !result.newPassword) delete result.newPassword
  if (selected.value === 'sections' || selected.value === 'subjects') result.grade = Number(result.grade)
  if (selected.value === 'assessments') {
    result.term = Number(result.term)
    result.weight = Number(result.weight)
    result.maxRawScore = Number(result.maxRawScore)
  }
  if (selected.value === 'scores') result.rawScore = Number(result.rawScore)
  if (selected.value === 'sections' || selected.value === 'subjects') {
    const grade = Number(result.grade)
    const stream = String(result.stream)
    if ((grade <= 10 && stream !== 'GENERAL') || (grade >= 11 && stream === 'GENERAL')) {
      throw new Error('Grades 9–10 must use General; Grades 11–12 must use Natural or Social Science.')
    }
  }
  if (selected.value === 'academic-years') return result
  if (selected.value === 'sections') return { ...result, grade: Number(result.grade) }
  if (selected.value === 'students') return result
  if (selected.value === 'parents') return result
  if (selected.value === 'teachers') return result
  if (selected.value === 'subjects') return { ...result, grade: Number(result.grade) }
  if (selected.value === 'teaching-assignments') return result
  if (selected.value === 'notices') return result
  if (selected.value === 'blog-posts') return result
  return { id }
}
async function saveEdit(): Promise<void> {
  if (!editRow.value) return
  saving.value = true; error.value = ''; saved.value = false
  try {
    if (selected.value === 'parent-links') {
      await registrarApi.updateParentLink(String(editRow.value.parentUserId), String(editRow.value.studentId), String(editValues.value.relationship ?? ''))
    } else if (selected.value === 'notices') {
      await registrarApi.updateNotice(String(editRow.value.id), requestBody())
    } else if (selected.value === 'users') {
      await registrarApi.updateUser(String(editRow.value.id), requestBody() as { username: string; enabled: boolean; newPassword?: string })
    } else {
      await registrarApi.update(selected.value, String(editRow.value.id), requestBody())
    }
    editRow.value = null
    saved.value = true
    await load(true)
  } catch (reason) { error.value = reason instanceof Error ? reason.message : 'common.error' }
  finally { saving.value = false }
}
async function remove(row: Row): Promise<void> {
  const confirmation = window.confirm(t('crud.confirmAction'))
  if (!confirmation) return
  error.value = ''; saved.value = false
  try {
    if (selected.value === 'parent-links') {
      await registrarApi.removeParentLink(String(row.parentUserId), String(row.studentId))
    } else {
      await registrarApi.remove(selected.value, String(row.id))
    }
    saved.value = true
    await load(true)
  } catch (reason) { error.value = reason instanceof Error ? reason.message : 'common.error' }
}
async function reactivate(row: Row): Promise<void> {
  try {
    await registrarApi.reactivateStudent(String(row.id))
    saved.value = true
    await load(true)
  } catch (reason) { error.value = reason instanceof Error ? reason.message : 'common.error' }
}
</script>

<template>
  <section class="card">
    <div class="flex flex-wrap items-start justify-between gap-4">
      <div><h2 class="text-xl font-bold text-forest-900">{{ $t('crud.management') }}</h2><p class="mt-1 text-sm text-slate-500">{{ $t('crud.managementHint') }}</p></div>
      <button class="button-secondary" type="button" :disabled="loading" @click="load()">{{ $t('crud.refresh') }}</button>
    </div>
    <div v-if="!props.resource" class="mt-5 flex gap-2 overflow-x-auto pb-2" role="tablist">
      <button v-for="resource in availableResources" :key="resource.id" class="workspace-tab" :class="{ 'workspace-tab-active': selected === resource.id }" role="tab" :aria-selected="selected === resource.id" @click="selected = resource.id; pageIndex = 0">{{ $t(resourceTitleKey(resource)) }}</button>
    </div>
    <StatusMessage class="mt-4" :error="error" :success="saved ? $t('common.success') : ''" />
    <div v-if="loading" class="mt-5 space-y-3" aria-busy="true"><div class="skeleton h-10"></div><div class="skeleton h-16"></div><div class="skeleton h-16"></div></div>
    <div v-else-if="entries.length" class="mt-4 overflow-x-auto">
      <table class="w-full min-w-[700px] text-left text-sm">
        <thead><tr class="border-b border-slate-200 text-slate-500"><th v-for="column in selectedResource.columns" :key="column" class="px-3 py-3 font-semibold">{{ $t(`crud.fields.${column}`) }}</th><th v-if="selectedResource.editable.length || selectedResource.remove" class="px-3 py-3 text-right font-semibold">{{ $t('crud.actions') }}</th></tr></thead>
        <tbody>
          <tr v-for="row in entries" :key="String(row.id ?? `${row.parentUserId}-${row.studentId}`)" class="border-b last:border-0">
            <td v-for="column in selectedResource.columns" :key="column" class="max-w-72 px-3 py-3 text-slate-700">
              <span v-if="typeof row[column] === 'boolean'" class="rounded-full px-2 py-1 text-xs font-semibold" :class="row[column] ? 'bg-green-50 text-green-700' : 'bg-slate-100 text-slate-600'">{{ row[column] ? $t('crud.yes') : $t('crud.no') }}</span>
              <span v-else class="block truncate" :title="displayValue(row, column)">{{ displayValue(row, column) }}</span>
            </td>
            <td v-if="selectedResource.editable.length || selectedResource.remove" class="px-3 py-3 text-right">
              <button v-if="selectedResource.editable.length" type="button" class="table-action" @click="beginEdit(row)">{{ $t('crud.edit') }}</button>
              <button v-if="selectedResource.remove && !(selected === 'students' && row.active === false)" type="button" class="table-action table-action-danger ml-2" @click="remove(row)">{{ $t(['students', 'teachers', 'subjects', 'parents', 'users'].includes(selected) ? 'crud.deactivate' : 'crud.delete') }}</button>
              <button v-if="selected === 'students' && row.active === false" type="button" class="table-action ml-2" @click="reactivate(row)">{{ $t('crud.reactivate') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <p v-else-if="!loading" class="mt-5 rounded-xl bg-slate-50 p-6 text-center text-sm text-slate-600">{{ $t('common.empty') }}</p>
    <div v-if="page && page.totalPages > 1" class="mt-5 flex flex-col gap-3 border-t pt-4 text-sm sm:flex-row sm:items-center sm:justify-between">
      <span>{{ $t('common.page') }} {{ page.number + 1 }} {{ $t('common.of') }} {{ page.totalPages }} · {{ page.totalElements }} {{ $t('crud.records') }}</span>
      <div class="flex flex-wrap gap-2"><button class="button-secondary" :disabled="pageIndex === 0" @click="pageIndex--">{{ $t('common.previous') }}</button><button class="button-secondary" :disabled="pageIndex + 1 >= page.totalPages" @click="pageIndex++">{{ $t('common.next') }}</button></div>
    </div>
    <div v-if="editRow" class="fixed inset-0 z-50 grid place-items-center overflow-y-auto bg-slate-950/50 p-4" role="presentation" @click.self="editRow = null">
      <form class="card max-h-[90vh] w-full max-w-2xl overflow-y-auto" role="dialog" aria-modal="true" :aria-label="$t('crud.edit')" @submit.prevent="saveEdit">
        <div class="flex items-start justify-between gap-3"><h3 class="min-w-0 text-xl font-bold text-forest-900">{{ $t('crud.edit') }} · {{ $t(selectedResourceTitleKey) }}</h3><button class="button-secondary shrink-0" type="button" :aria-label="$t('crud.close')" @click="editRow = null">×</button></div>
        <div class="mt-5 grid gap-4 sm:grid-cols-2">
          <label v-for="field in selectedResource.editable" :key="field" class="label">{{ field.startsWith('excerpt') ? $t(`blog.fields.${field}`) : $t(`crud.fields.${field}`) }}
            <select v-if="field === 'gender'" v-model="editValues[field]" class="field"><option value="">{{ $t('formHints.genderSelect') }}</option><option value="FEMALE">{{ $t('formHints.genderFemale') }}</option><option value="MALE">{{ $t('formHints.genderMale') }}</option><option value="OTHER">{{ $t('formHints.genderOther') }}</option><option value="UNSPECIFIED">{{ $t('formHints.genderUnspecified') }}</option><option v-if="editValues[field] && !genderValues.includes(String(editValues[field]))" :value="editValues[field]">{{ editValues[field] }}</option></select>
            <select v-else-if="field === 'stream'" v-model="editValues[field]" class="field"><option v-if="Number(editValues.grade) <= 10" value="GENERAL">{{ $t('academics.general') }}</option><option v-if="Number(editValues.grade) >= 11" value="NATURAL_SCIENCE">{{ $t('academics.natural') }}</option><option v-if="Number(editValues.grade) >= 11" value="SOCIAL_SCIENCE">{{ $t('academics.social') }}</option></select>
            <template v-else-if="linkedFields.has(field)">
              <select v-model="editValues[field]" class="field" required><option value="">{{ $t('lookup.choose') }}</option><option v-for="item in linkedOptions(field)" :key="item.id" :value="item.id">{{ item.label }}</option></select>
              <p v-if="!error && !linkedOptions(field).length" class="mt-1 text-xs text-amber-800">{{ $t('lookup.createFirst', { item: $t(`crud.resources.${linkedResource(field).label}`) }) }} <RouterLink class="font-semibold underline" :to="linkedResource(field).path">{{ $t('lookup.createNow', { item: $t(`crud.resources.${linkedResource(field).label}`) }) }}</RouterLink></p>
            </template>
            <select v-else-if="field === 'status'" v-model="editValues[field]" class="field"><option value="PRESENT">{{ $t('portal.present') }}</option><option value="ABSENT">{{ $t('portal.absent') }}</option><option value="LATE">{{ $t('portal.late') }}</option><option value="EXCUSED">{{ $t('portal.excused') }}</option></select>
            <select v-else-if="field === 'category'" v-model="editValues[field]" class="field" required><option v-for="category in ['GENERAL', 'ACADEMIC', 'EVENT', 'URGENT']" :key="category" :value="category">{{ $t(`notices.categories.${category}`) }}</option><option v-if="editValues[field] && !['GENERAL', 'ACADEMIC', 'EVENT', 'URGENT'].includes(String(editValues[field]))" :value="editValues[field]">{{ editValues[field] }}</option></select>
            <select v-else-if="typeof editValues[field] === 'boolean'" v-model="editValues[field]" class="field"><option :value="true">{{ $t('crud.yes') }}</option><option :value="false">{{ $t('crud.no') }}</option></select>
            <textarea v-else-if="field.startsWith('body') || field.startsWith('excerpt')" v-model="editValues[field]" class="field min-h-28" :placeholder="fieldPlaceholder(field)"></textarea>
            <input v-else v-model="editValues[field]" class="field" :type="field.toLowerCase().includes('date') || field === 'enrolledOn' ? 'date' : field === 'grade' || ['term','weight','maxRawScore','rawScore'].includes(field) ? 'number' : field === 'newPassword' ? 'password' : 'text'" :placeholder="fieldPlaceholder(field)" :inputmode="idFields.has(field) ? 'numeric' : undefined" :pattern="idFields.has(field) ? '[0-9]{1,4}' : undefined" :maxlength="idFields.has(field) ? 4 : undefined" :required="!['middleName','dateOfBirth','gender','newPassword'].includes(field)" :minlength="field === 'newPassword' ? 12 : undefined">
          </label>
        </div>
        <div class="mt-6 flex flex-col-reverse gap-3 sm:flex-row sm:justify-end"><button class="button-secondary w-full sm:w-auto" type="button" @click="editRow = null">{{ $t('crud.cancel') }}</button><button class="button-primary w-full sm:w-auto" type="submit" :disabled="saving">{{ saving ? $t('common.saving') : $t('common.save') }}</button></div>
      </form>
    </div>
  </section>
</template>
