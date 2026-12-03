<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { SCHOOL_RECORDS_CHANGED_EVENT } from '../api/client'
import { registrarApi } from '../api/registrarApi'
import type { AcademicYear, Assessment, ManagementResource, ManagedTeacher, ManagedUser, Page, Section, Stream, Student, Subject, TeachingAssignment } from '../api/types'
import { useAcademicStore } from '../stores/academic'
import StatusMessage from './StatusMessage.vue'

const props = defineProps<{ resource: ManagementResource }>()
const emit = defineEmits<{ created: [] }>()
const { t } = useI18n()
const academic = useAcademicStore()
const busy = ref(false)
const lookupLoading = ref(false)
const error = ref('')
const lookupError = ref('')
const success = ref(false)
const createdParentId = ref('')
const year = ref({ name: '', startDate: '', endDate: '' })
const yearId = ref('')
const section = ref({ name: '', grade: 9, stream: 'GENERAL' as Stream, academicYearId: '' })
const parentAccount = ref({ username: '', initialPassword: '' })
const parentLink = ref({ parentUserId: '', studentId: '', relationship: '' })
const assignment = ref({ teacherId: '', subjectId: '', sectionId: '', academicYearId: '' })
const registrar = ref({ username: '', initialPassword: '' })
const subject = ref({ code: '', name: '', grade: 9, stream: 'GENERAL' as Stream })
const notice = ref({ category: '', titleEn: '', titleOm: '', titleAm: '', bodyEn: '', bodyOm: '', bodyAm: '', published: false })
const blogPost = ref({ titleEn: '', titleOm: '', titleAm: '', excerptEn: '', excerptOm: '', excerptAm: '', bodyEn: '', bodyOm: '', bodyAm: '', published: false })
const assessment = ref({ assignmentId: '', title: '', term: 1, weight: 10, maxRawScore: 20 })
const attendance = ref({ studentId: '', sectionId: '', attendanceDate: new Date().toISOString().slice(0, 10), status: 'PRESENT', note: '' })
const score = ref({ assessmentId: '', studentId: '', rawScore: 0, remarks: '' })
const years = ref<AcademicYear[]>([])
const sections = ref<Section[]>([])
const students = ref<(Student & { active: boolean })[]>([])
const parents = ref<ManagedUser[]>([])
const teachers = ref<ManagedTeacher[]>([])
const subjects = ref<Subject[]>([])
const assignments = ref<TeachingAssignment[]>([])
const assessments = ref<Assessment[]>([])
let lookupRequestId = 0
const formTitleKeys: Partial<Record<ManagementResource, string>> = {
  'academic-years': 'portal.academicYear',
  sections: 'portal.createSection',
  parents: 'portal.parentAccount',
  'parent-links': 'portal.parentAssignment',
  users: 'crud.createRegistrar',
  subjects: 'portal.createSubject',
  'teaching-assignments': 'portal.assignments',
  assessments: 'crud.createAssessment',
  'attendance-records': 'crud.createAttendance',
  scores: 'crud.createScore',
  notices: 'crud.createNotice',
  'blog-posts': 'blog.create',
}
const hasCreateForm = computed(() => formTitleKeys[props.resource] !== undefined)
const formTitle = computed(() => t(formTitleKeys[props.resource] ?? 'crud.createRecords'))
const activeStudents = computed(() => students.value.filter((student) => student.active))
const sectionStudents = computed(() => activeStudents.value.filter((student) => student.sectionId === Number(attendance.value.sectionId)))
const activeParents = computed(() => parents.value.filter((parent) => parent.enabled))
const activeTeachers = computed(() => teachers.value.filter((teacher) => teacher.active))
const activeSubjects = computed(() => subjects.value.filter((subject) => subject.active))
const assignmentSections = computed(() => assignment.value.academicYearId
  ? sections.value.filter((item) => item.academicYearId === Number(assignment.value.academicYearId))
  : sections.value)
const assignmentSubjects = computed(() => {
  const selectedSection = sections.value.find((item) => item.id === Number(assignment.value.sectionId))
  return selectedSection ? activeSubjects.value.filter((item) => item.grade === selectedSection.grade && item.stream === selectedSection.stream) : activeSubjects.value
})
function assignmentLabel(item: TeachingAssignment): string {
  const subject = subjects.value.find((entry) => entry.id === item.subjectId)
  const sectionEntry = sections.value.find((entry) => entry.id === item.sectionId)
  const teacher = teachers.value.find((entry) => entry.id === item.teacherId)
  const yearEntry = years.value.find((entry) => entry.id === item.academicYearId)
  const sectionName = sectionEntry
    ? `${sectionEntry.name} · ${t('portal.grade')} ${sectionEntry.grade}`
    : `${t('portal.sectionName')} ${optionId(item.sectionId)}`
  const teacherName = teacher
    ? `${teacher.firstName} ${teacher.lastName}`
    : `${t('portal.teacher')} ${optionId(item.teacherId)}`
  return [
    optionId(item.id),
    subject?.name ?? `${t('portal.subjectName')} ${optionId(item.subjectId)}`,
    sectionName,
    teacherName,
    yearEntry?.name ?? `${t('portal.academicYear')} ${optionId(item.academicYearId)}`,
  ].join(' · ')
}
const scoreStudents = computed(() => {
  const selectedAssessment = assessments.value.find((item) => item.id === Number(score.value.assessmentId))
  const selectedAssignment = assignments.value.find((item) => item.id === selectedAssessment?.assignmentId)
  return selectedAssignment
    ? activeStudents.value.filter((student) => student.sectionId === selectedAssignment.sectionId)
    : activeStudents.value
})

watch(() => section.value.grade, (grade) => {
  section.value.stream = grade <= 10 ? 'GENERAL' : 'NATURAL_SCIENCE'
})
watch(() => subject.value.grade, (grade) => {
  subject.value.stream = grade <= 10 ? 'GENERAL' : 'NATURAL_SCIENCE'
})
watch(() => attendance.value.sectionId, () => { attendance.value.studentId = '' })
watch(() => score.value.assessmentId, () => { score.value.studentId = '' })
watch(() => assignment.value.academicYearId, () => {
  assignment.value.sectionId = ''
  assignment.value.subjectId = ''
})
watch(() => assignment.value.sectionId, () => { assignment.value.subjectId = '' })
watch(() => props.resource, () => void loadLookups())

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

async function loadLookups(): Promise<void> {
  const requestId = ++lookupRequestId
  lookupLoading.value = true
  lookupError.value = ''
  try {
    const resource = props.resource
    const requests: Promise<void>[] = []
    const load = <T>(target: { value: T[] }, fetch: (page: number, size: number) => Promise<Page<T>>) => {
      requests.push(loadAll(fetch).then((items) => {
        if (requestId === lookupRequestId) target.value = items
      }))
    }
    if (['academic-years', 'sections', 'teaching-assignments', 'assessments'].includes(resource)) load(years, registrarApi.years)
    if (['sections', 'parent-links', 'teaching-assignments', 'assessments', 'attendance-records', 'scores'].includes(resource)) load(sections, registrarApi.sections)
    if (['parent-links', 'attendance-records', 'scores'].includes(resource)) {
      load(students, registrarApi.students)
      attendance.value.sectionId = ''
      score.value.assessmentId = ''
    }
    if (resource === 'parent-links') load(parents, registrarApi.parents)
    if (['teaching-assignments', 'assessments', 'scores'].includes(resource)) load(assignments, registrarApi.assignments)
    if (['teaching-assignments', 'assessments'].includes(resource)) {
      load(teachers, registrarApi.teachers)
      load(subjects, registrarApi.subjects)
    }
    if (['assessments', 'scores'].includes(resource)) load(assessments, registrarApi.assessments)
    await Promise.all(requests)
  } catch (reason) {
    if (requestId === lookupRequestId) lookupError.value = reason instanceof Error ? reason.message : 'common.error'
  } finally {
    if (requestId === lookupRequestId) lookupLoading.value = false
  }
}

function refreshLookupsWhenVisible(): void {
  if (document.visibilityState === 'visible') void loadLookups()
}

onMounted(() => {
  window.addEventListener(SCHOOL_RECORDS_CHANGED_EVENT, refreshLookupsWhenVisible)
  window.addEventListener('focus', refreshLookupsWhenVisible)
  document.addEventListener('visibilitychange', refreshLookupsWhenVisible)
  void loadLookups()
})
onBeforeUnmount(() => {
  window.removeEventListener(SCHOOL_RECORDS_CHANGED_EVENT, refreshLookupsWhenVisible)
  window.removeEventListener('focus', refreshLookupsWhenVisible)
  document.removeEventListener('visibilitychange', refreshLookupsWhenVisible)
})

function optionId(id: number): string {
  return String(id).padStart(4, '0')
}

const errorMessage = computed(() => error.value.startsWith('feedback.') || error.value.startsWith('common.')
  ? t(error.value)
  : error.value)

async function submit(action: () => Promise<unknown>, onSuccess?: (result: unknown) => void): Promise<void> {
  busy.value = true
  error.value = ''
  success.value = false
  createdParentId.value = ''
  try {
    const result = await action()
    onSuccess?.(result)
    success.value = true
    emit('created')
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : 'common.error'
  } finally {
    busy.value = false
  }
}

function parseId(value: string): number {
  const id = Number(value.trim())
  if (!Number.isSafeInteger(id) || id < 1 || id > 9999) {
    throw new Error('Enter a valid ID between 0001 and 9999.')
  }
  return id
}

function createYear(): Promise<void> {
  if (!year.value.startDate || !year.value.endDate || new Date(year.value.startDate) >= new Date(year.value.endDate)) {
    error.value = 'feedback.yearDates'
    return Promise.resolve()
  }
  return submit(() => registrarApi.createYear(year.value))
}

function activateYear(): Promise<void> {
  if (!yearId.value.trim()) {
    error.value = 'feedback.yearId'
    return Promise.resolve()
  }
  return submit(() => registrarApi.activateYear(parseId(yearId.value)), () => academic.setAcademicYear(yearId.value.trim()))
}

function createSection(): Promise<void> {
  return submit(() => registrarApi.createSection({
    ...section.value,
    academicYearId: parseId(section.value.academicYearId),
  }))
}

function createParent(): Promise<void> {
  if (parentAccount.value.initialPassword.length < 12) {
    error.value = 'feedback.passwordLength'
    return Promise.resolve()
  }
  return submit(() => registrarApi.createParent(parentAccount.value), (result) => {
    const created = result as { id: number }
    createdParentId.value = String(created.id).padStart(4, '0')
  })
}

function createParentLink(): Promise<void> {
  return submit(() => registrarApi.linkParent({
    parentUserId: parseId(parentLink.value.parentUserId),
    studentId: parseId(parentLink.value.studentId),
    relationship: parentLink.value.relationship || undefined,
  }))
}

function createRegistrar(): Promise<void> {
  if (registrar.value.initialPassword.length < 12) {
    error.value = 'feedback.passwordLength'
    return Promise.resolve()
  }
  return submit(() => registrarApi.createRegistrar(registrar.value))
}

function createSubject(): Promise<void> {
  return submit(() => registrarApi.createSubject(subject.value))
}

function assignTeacher(): Promise<void> {
  return submit(() => registrarApi.assignTeacher({
    teacherId: parseId(assignment.value.teacherId),
    subjectId: parseId(assignment.value.subjectId),
    sectionId: parseId(assignment.value.sectionId),
    academicYearId: parseId(assignment.value.academicYearId),
  }))
}

function createAssessment(): Promise<void> {
  if (assessment.value.term < 1 || assessment.value.term > 4
      || assessment.value.weight <= 0 || assessment.value.weight > 100 || assessment.value.maxRawScore <= 0) {
    error.value = 'feedback.assessmentInvalid'
    return Promise.resolve()
  }
  return submit(() => registrarApi.createManagedAssessment({
    ...assessment.value,
    assignmentId: parseId(assessment.value.assignmentId),
  }))
}

function createAttendance(): Promise<void> {
  if (!attendance.value.attendanceDate) {
    error.value = 'feedback.attendanceInvalid'
    return Promise.resolve()
  }
  return submit(() => registrarApi.createAttendanceRecord({
    ...attendance.value,
    studentId: parseId(attendance.value.studentId),
    sectionId: parseId(attendance.value.sectionId),
    note: attendance.value.note || undefined,
  }))
}

function createScore(): Promise<void> {
  if (score.value.rawScore < 0) {
    error.value = 'feedback.scoreInvalid'
    return Promise.resolve()
  }
  return submit(() => registrarApi.createManagedScore({
    ...score.value,
    assessmentId: parseId(score.value.assessmentId),
    studentId: parseId(score.value.studentId),
    remarks: score.value.remarks || undefined,
  }))
}

function createNotice(): Promise<void> {
  if (!notice.value.category.trim() || !notice.value.titleEn.trim() || !notice.value.bodyEn.trim()) {
    error.value = 'feedback.requiredNoticeFields'
    return Promise.resolve()
  }
  return submit(() => registrarApi.createNotice(notice.value))
}

function createBlogPost(): Promise<void> {
  if (!blogPost.value.titleEn.trim() || !blogPost.value.bodyEn.trim()) {
    error.value = 'blog.requiredFields'
    return Promise.resolve()
  }
  return submit(() => registrarApi.createBlogPost({
    ...blogPost.value,
    titleOm: blogPost.value.titleOm || undefined,
    titleAm: blogPost.value.titleAm || undefined,
    excerptEn: blogPost.value.excerptEn || undefined,
    excerptOm: blogPost.value.excerptOm || undefined,
    excerptAm: blogPost.value.excerptAm || undefined,
    bodyOm: blogPost.value.bodyOm || undefined,
    bodyAm: blogPost.value.bodyAm || undefined,
  }), () => {
    blogPost.value = { titleEn: '', titleOm: '', titleAm: '', excerptEn: '', excerptOm: '', excerptAm: '', bodyEn: '', bodyOm: '', bodyAm: '', published: false }
  })
}
</script>

<template>
  <section v-if="hasCreateForm" class="card">
    <h2 class="text-xl font-bold text-forest-900">{{ formTitle }}</h2>
    <StatusMessage class="mt-4" :error="errorMessage" :success="success ? $t('common.success') : ''" />
    <StatusMessage v-if="lookupError" class="mt-4" :error="lookupError.startsWith('common.') ? $t(lookupError) : lookupError" />

    <form v-if="resource === 'academic-years'" class="mt-5 grid gap-4 md:grid-cols-2" @submit.prevent="createYear">
      <label class="label md:col-span-2">{{ $t('portal.academicYear') }} · {{ $t('crud.fields.name') }}<input v-model="year.name" class="field" :placeholder="$t('formHints.yearName')" maxlength="40" required></label>
      <label class="label">{{ $t('portal.startDate') }}<input v-model="year.startDate" class="field" type="date" required></label>
      <label class="label">{{ $t('portal.endDate') }}<input v-model="year.endDate" class="field" type="date" required></label>
      <button class="button-primary md:col-span-2 md:justify-self-start" :disabled="busy">{{ busy ? $t('common.saving') : $t('portal.createYear') }}</button>
    </form>

    <form v-if="resource === 'academic-years'" class="mt-6 grid gap-4 border-t border-slate-100 pt-5 sm:grid-cols-[1fr_auto]" @submit.prevent="activateYear">
      <label class="label">{{ $t('portal.activate') }} · {{ $t('crud.fields.id') }}<select v-model="yearId" class="field" required :disabled="lookupLoading || !years.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in years" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.name }}</option></select></label>
      <button class="button-secondary self-end" :disabled="busy || lookupLoading || !years.length">{{ $t('portal.activate') }}</button>
      <p v-if="!lookupLoading && !lookupError && !years.length" class="text-sm text-amber-800 sm:col-span-2">{{ $t('lookup.createFirst', { item: $t('crud.resources.academicYear') }) }} <RouterLink class="font-semibold underline" to="/workspace/academic-years">{{ $t('lookup.createNow', { item: $t('crud.resources.academicYear') }) }}</RouterLink></p>
    </form>

    <form v-if="resource === 'sections'" class="mt-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4" @submit.prevent="createSection">
      <label class="label">{{ $t('portal.sectionName') }}<input v-model="section.name" class="field" :placeholder="$t('formHints.sectionName')" maxlength="80" required></label>
      <label class="label">{{ $t('portal.grade') }}<select v-model.number="section.grade" class="field"><option v-for="grade in [9, 10, 11, 12]" :key="grade" :value="grade">{{ grade }}</option></select></label>
      <label class="label">{{ $t('portal.stream') }}<select v-model="section.stream" class="field"><option v-if="section.grade <= 10" value="GENERAL">{{ $t('academics.general') }}</option><option v-if="section.grade >= 11" value="NATURAL_SCIENCE">{{ $t('academics.natural') }}</option><option v-if="section.grade >= 11" value="SOCIAL_SCIENCE">{{ $t('academics.social') }}</option></select></label>
      <label class="label">{{ $t('portal.academicYear') }}<select v-model="section.academicYearId" class="field" required :disabled="lookupLoading || !years.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in years" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.name }}</option></select></label>
      <button class="button-primary sm:col-span-2 lg:col-span-4 lg:justify-self-start" :disabled="busy || lookupLoading || !years.length">{{ busy ? $t('common.saving') : $t('portal.createSection') }}</button>
      <p v-if="!lookupLoading && !lookupError && !years.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.createFirst', { item: $t('crud.resources.academicYear') }) }} <RouterLink class="font-semibold underline" to="/workspace/academic-years">{{ $t('lookup.createNow', { item: $t('crud.resources.academicYear') }) }}</RouterLink></p>
    </form>

    <form v-if="resource === 'parents'" class="mt-5 grid gap-4 sm:grid-cols-2" @submit.prevent="createParent">
      <label class="label">{{ $t('portal.username') }}<input v-model="parentAccount.username" class="field" :placeholder="$t('formHints.username')" autocomplete="username" maxlength="80" required></label>
      <label class="label">{{ $t('portal.password') }}<input v-model="parentAccount.initialPassword" class="field" type="password" :placeholder="$t('formHints.initialPassword')" autocomplete="new-password" minlength="12" maxlength="72" required></label>
      <button class="button-primary sm:col-span-2 sm:justify-self-start" :disabled="busy">{{ busy ? $t('common.saving') : $t('portal.parentAccount') }}</button>
      <p v-if="createdParentId" class="text-sm font-semibold text-forest-800">{{ $t('auth.userId') }}: {{ createdParentId }}</p>
    </form>

    <form v-if="resource === 'parent-links'" class="mt-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4" @submit.prevent="createParentLink">
      <label class="label">{{ $t('crud.fields.parentUserId') }}<select v-model="parentLink.parentUserId" class="field" required :disabled="lookupLoading || !activeParents.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in activeParents" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.username }}</option></select></label>
      <label class="label">{{ $t('portal.studentName') }}<select v-model="parentLink.studentId" class="field" required :disabled="lookupLoading || !activeStudents.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in activeStudents" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.firstName }} {{ item.lastName }}</option></select></label>
      <label class="label">{{ $t('portal.relationship') }}<input v-model="parentLink.relationship" class="field" :placeholder="$t('formHints.relationship')" maxlength="40"></label>
      <button class="button-primary self-end" :disabled="busy || lookupLoading || !activeParents.length || !activeStudents.length">{{ busy ? $t('common.saving') : $t('portal.parentAssignment') }}</button>
      <p v-if="!lookupLoading && !lookupError && !activeParents.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.createFirst', { item: $t('crud.resources.parents') }) }} <RouterLink class="font-semibold underline" to="/workspace/parents">{{ $t('lookup.createNow', { item: $t('crud.resources.parents') }) }}</RouterLink></p>
      <p v-if="!lookupLoading && !lookupError && !activeStudents.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.createFirst', { item: $t('crud.resources.students') }) }} <RouterLink class="font-semibold underline" to="/workspace/students">{{ $t('lookup.createNow', { item: $t('crud.resources.students') }) }}</RouterLink></p>
    </form>

    <form v-if="resource === 'users'" class="mt-5 grid gap-4 sm:grid-cols-2" @submit.prevent="createRegistrar">
      <label class="label">{{ $t('portal.username') }}<input v-model="registrar.username" class="field" :placeholder="$t('formHints.username')" autocomplete="username" maxlength="80" required></label>
      <label class="label">{{ $t('portal.password') }}<input v-model="registrar.initialPassword" class="field" type="password" :placeholder="$t('formHints.initialPassword')" autocomplete="new-password" minlength="12" maxlength="72" required></label>
      <button class="button-primary sm:col-span-2 sm:justify-self-start" :disabled="busy">{{ busy ? $t('common.saving') : $t('crud.createRegistrar') }}</button>
    </form>

    <form v-if="resource === 'subjects'" class="mt-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4" @submit.prevent="createSubject">
      <label class="label">{{ $t('portal.subjectCode') }}<input v-model="subject.code" class="field" :placeholder="$t('formHints.subjectCode')" maxlength="30" required></label>
      <label class="label">{{ $t('portal.subjectName') }}<input v-model="subject.name" class="field" :placeholder="$t('formHints.subjectName')" maxlength="100" required></label>
      <label class="label">{{ $t('portal.grade') }}<select v-model.number="subject.grade" class="field"><option v-for="grade in [9, 10, 11, 12]" :key="grade" :value="grade">{{ grade }}</option></select></label>
      <label class="label">{{ $t('portal.stream') }}<select v-model="subject.stream" class="field"><option v-if="subject.grade <= 10" value="GENERAL">{{ $t('academics.general') }}</option><option v-if="subject.grade >= 11" value="NATURAL_SCIENCE">{{ $t('academics.natural') }}</option><option v-if="subject.grade >= 11" value="SOCIAL_SCIENCE">{{ $t('academics.social') }}</option></select></label>
      <button class="button-primary sm:col-span-2 lg:col-span-4 lg:justify-self-start" :disabled="busy">{{ busy ? $t('common.saving') : $t('portal.createSubject') }}</button>
    </form>

    <form v-if="resource === 'teaching-assignments'" class="mt-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4" @submit.prevent="assignTeacher">
      <label class="label">{{ $t('portal.academicYear') }}<select v-model="assignment.academicYearId" class="field" required :disabled="lookupLoading || !years.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in years" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.name }}</option></select></label>
      <label class="label">{{ $t('portal.sectionName') }}<select v-model="assignment.sectionId" class="field" required :disabled="lookupLoading || !assignment.academicYearId || !assignmentSections.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : !assignment.academicYearId ? $t('lookup.chooseAcademicYearFirst') : $t('lookup.choose') }}</option><option v-for="item in assignmentSections" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.name }} · {{ item.grade }}</option></select></label>
      <label class="label">{{ $t('portal.subjectName') }}<select v-model="assignment.subjectId" class="field" required :disabled="lookupLoading || !assignment.sectionId || !assignmentSubjects.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : !assignment.sectionId ? $t('lookup.chooseSectionFirst') : $t('lookup.choose') }}</option><option v-for="item in assignmentSubjects" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.name }} ({{ item.grade }})</option></select></label>
      <label class="label">{{ $t('portal.teacher') }}<select v-model="assignment.teacherId" class="field" required :disabled="lookupLoading || !activeTeachers.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in activeTeachers" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.firstName }} {{ item.lastName }}</option></select></label>
      <button class="button-primary sm:col-span-2 lg:col-span-4 lg:justify-self-start" :disabled="busy || lookupLoading || !activeTeachers.length || !assignmentSubjects.length || !assignmentSections.length || !years.length">{{ busy ? $t('common.saving') : $t('portal.assignments') }}</button>
      <p v-if="!lookupLoading && !lookupError && !activeTeachers.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.createFirst', { item: $t('crud.resources.teachers') }) }} <RouterLink class="font-semibold underline" to="/workspace/teachers">{{ $t('lookup.createNow', { item: $t('crud.resources.teachers') }) }}</RouterLink></p>
      <p v-if="!lookupLoading && !lookupError && !activeSubjects.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.createFirst', { item: $t('crud.resources.subjects') }) }} <RouterLink class="font-semibold underline" to="/workspace/subjects">{{ $t('lookup.createNow', { item: $t('crud.resources.subjects') }) }}</RouterLink></p>
      <p v-if="!lookupLoading && !lookupError && assignment.sectionId && !assignmentSubjects.length && activeSubjects.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.noSubjectsForSection') }}</p>
      <p v-if="!lookupLoading && !lookupError && !assignmentSections.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.createFirst', { item: $t('crud.resources.sections') }) }} <RouterLink class="font-semibold underline" to="/workspace/sections">{{ $t('lookup.createNow', { item: $t('crud.resources.sections') }) }}</RouterLink></p>
      <p v-if="!lookupLoading && !lookupError && !years.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.createFirst', { item: $t('crud.resources.academicYear') }) }} <RouterLink class="font-semibold underline" to="/workspace/academic-years">{{ $t('lookup.createNow', { item: $t('crud.resources.academicYear') }) }}</RouterLink></p>
    </form>

    <form v-if="resource === 'assessments'" class="mt-5 grid gap-4 sm:grid-cols-2 2xl:grid-cols-6" @submit.prevent="createAssessment">
      <label class="label">{{ $t('portal.assignment') }}<select v-model="assessment.assignmentId" class="field" required :disabled="lookupLoading || !assignments.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in assignments" :key="item.id" :value="String(item.id)">{{ assignmentLabel(item) }}</option></select></label>
      <label class="label 2xl:col-span-2">{{ $t('portal.assessment') }}<input v-model="assessment.title" class="field" :placeholder="$t('formHints.assessmentTitle')" maxlength="120" required></label>
      <label class="label">{{ $t('portal.term') }}<input v-model.number="assessment.term" class="field" type="number" min="1" max="4" :placeholder="$t('formHints.term')" required></label>
      <label class="label">{{ $t('portal.weight') }}<input v-model.number="assessment.weight" class="field" type="number" min="0.01" max="100" step="0.01" :placeholder="$t('formHints.weight')" required></label>
      <label class="label">{{ $t('portal.maxScore') }}<input v-model.number="assessment.maxRawScore" class="field" type="number" min="0.01" step="0.01" :placeholder="$t('formHints.maxRawScore')" required></label>
      <button class="button-primary sm:col-span-2 2xl:col-span-6 2xl:justify-self-start" :disabled="busy || lookupLoading || !assignments.length">{{ busy ? $t('common.saving') : $t('crud.createAssessment') }}</button>
      <p v-if="!lookupLoading && !lookupError && !assignments.length" class="text-sm text-amber-800 sm:col-span-2 2xl:col-span-6">{{ $t('lookup.createFirst', { item: $t('crud.resources.assignments') }) }} <RouterLink class="font-semibold underline" to="/workspace/assignments">{{ $t('lookup.createNow', { item: $t('crud.resources.assignments') }) }}</RouterLink></p>
    </form>

    <form v-if="resource === 'attendance-records'" class="mt-5 grid gap-4 sm:grid-cols-2 2xl:grid-cols-5" @submit.prevent="createAttendance">
      <label class="label">{{ $t('portal.sectionName') }}<select v-model="attendance.sectionId" class="field" required :disabled="lookupLoading || !sections.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in sections" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.name }}</option></select></label>
      <label class="label">{{ $t('portal.studentName') }}<select v-model="attendance.studentId" class="field" required :disabled="lookupLoading || !sectionStudents.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in sectionStudents" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.firstName }} {{ item.lastName }}</option></select></label>
      <label class="label">{{ $t('portal.attendanceDate') }}<input v-model="attendance.attendanceDate" class="field" type="date" required></label>
      <label class="label">{{ $t('common.status') }}<select v-model="attendance.status" class="field"><option value="PRESENT">{{ $t('portal.present') }}</option><option value="ABSENT">{{ $t('portal.absent') }}</option><option value="LATE">{{ $t('portal.late') }}</option><option value="EXCUSED">{{ $t('portal.excused') }}</option></select></label>
      <label class="label">{{ $t('crud.fields.note') }}<input v-model="attendance.note" class="field" :placeholder="$t('formHints.note')" maxlength="500"></label>
      <button class="button-primary sm:col-span-2 2xl:col-span-5 2xl:justify-self-start" :disabled="busy || lookupLoading || !sections.length || !sectionStudents.length">{{ busy ? $t('common.saving') : $t('crud.createAttendance') }}</button>
      <p v-if="!lookupLoading && !lookupError && !sections.length" class="text-sm text-amber-800 sm:col-span-2 2xl:col-span-5">{{ $t('lookup.createFirst', { item: $t('crud.resources.sections') }) }} <RouterLink class="font-semibold underline" to="/workspace/sections">{{ $t('lookup.createNow', { item: $t('crud.resources.sections') }) }}</RouterLink></p>
      <p v-else-if="!lookupLoading && !lookupError && attendance.sectionId && !sectionStudents.length" class="text-sm text-amber-800 sm:col-span-2 2xl:col-span-5">{{ $t('lookup.noStudentsForAssignment') }} <RouterLink class="font-semibold underline" to="/workspace/students">{{ $t('lookup.createNow', { item: $t('crud.resources.students') }) }}</RouterLink></p>
    </form>

    <form v-if="resource === 'scores'" class="mt-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4" @submit.prevent="createScore">
      <label class="label">{{ $t('portal.assessments') }}<select v-model="score.assessmentId" class="field" required :disabled="lookupLoading || !assessments.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in assessments.filter((entry) => !entry.locked)" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.title }} ({{ item.maxRawScore }})</option></select></label>
      <label class="label">{{ $t('portal.studentName') }}<select v-model="score.studentId" class="field" required :disabled="lookupLoading || !scoreStudents.length"><option value="">{{ lookupLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="item in scoreStudents" :key="item.id" :value="String(item.id)">{{ optionId(item.id) }} · {{ item.firstName }} {{ item.lastName }}</option></select></label>
      <label class="label">{{ $t('portal.rawScore') }}<input v-model.number="score.rawScore" class="field" type="number" min="0" step="0.01" :placeholder="$t('formHints.rawScore')" required></label>
      <label class="label">{{ $t('crud.fields.remarks') }}<input v-model="score.remarks" class="field" :placeholder="$t('formHints.remarks')" maxlength="500"></label>
      <button class="button-primary sm:col-span-2 lg:col-span-4 lg:justify-self-start" :disabled="busy || lookupLoading || !assessments.some((item) => !item.locked) || !scoreStudents.length">{{ busy ? $t('common.saving') : $t('crud.createScore') }}</button>
      <p v-if="!lookupLoading && !lookupError && !assessments.some((item) => !item.locked)" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.createFirst', { item: $t('crud.resources.assessments') }) }} <RouterLink class="font-semibold underline" to="/workspace/assessments">{{ $t('lookup.createNow', { item: $t('crud.resources.assessments') }) }}</RouterLink></p>
      <p v-else-if="!lookupLoading && !lookupError && score.assessmentId && !scoreStudents.length" class="text-sm text-amber-800 sm:col-span-2 lg:col-span-4">{{ $t('lookup.noStudentsForAssessment') }} <RouterLink class="font-semibold underline" to="/workspace/students">{{ $t('lookup.createNow', { item: $t('crud.resources.students') }) }}</RouterLink></p>
    </form>

    <form v-if="resource === 'notices'" class="mt-5 space-y-4" @submit.prevent="createNotice">
      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <label class="label">{{ $t('portal.category') }}<select v-model="notice.category" class="field" required><option value="" disabled>{{ $t('lookup.choose') }}</option><option v-for="category in ['GENERAL', 'ACADEMIC', 'EVENT', 'URGENT']" :key="category" :value="category">{{ $t(`notices.categories.${category}`) }}</option></select></label>
        <label class="label">{{ $t('crud.fields.titleEn') }}<input v-model="notice.titleEn" class="field" :placeholder="$t('formHints.titleEn')" maxlength="200" required></label>
        <label class="label">{{ $t('crud.fields.titleOm') }}<input v-model="notice.titleOm" class="field" :placeholder="$t('formHints.titleOm')" maxlength="200"></label>
        <label class="label">{{ $t('crud.fields.titleAm') }}<input v-model="notice.titleAm" class="field" :placeholder="$t('formHints.titleAm')" maxlength="200"></label>
      </div>
      <div class="grid gap-4 lg:grid-cols-3">
        <label class="label">{{ $t('crud.fields.bodyEn') }}<textarea v-model="notice.bodyEn" class="field min-h-28" :placeholder="$t('formHints.bodyEn')" required></textarea></label>
        <label class="label">{{ $t('crud.fields.bodyOm') }}<textarea v-model="notice.bodyOm" class="field min-h-28" :placeholder="$t('formHints.bodyOm')"></textarea></label>
        <label class="label">{{ $t('crud.fields.bodyAm') }}<textarea v-model="notice.bodyAm" class="field min-h-28" :placeholder="$t('formHints.bodyAm')"></textarea></label>
      </div>
      <label class="flex items-center gap-2 text-sm"><input v-model="notice.published" type="checkbox" class="rounded border-slate-300 text-forest-700 focus:ring-forest-600">{{ $t('crud.fields.published') }}</label>
      <button class="button-primary" :disabled="busy">{{ busy ? $t('common.saving') : $t('crud.createNotice') }}</button>
    </form>

    <form v-if="resource === 'blog-posts'" class="mt-5 space-y-5" @submit.prevent="createBlogPost">
      <p class="text-sm leading-6 text-slate-600">{{ $t('blog.editorIntro') }}</p>
      <div class="grid gap-4 sm:grid-cols-2">
        <label class="label">{{ $t('crud.fields.titleEn') }}<input v-model="blogPost.titleEn" class="field" maxlength="200" required></label>
        <label class="label">{{ $t('crud.fields.titleOm') }}<input v-model="blogPost.titleOm" class="field" maxlength="200"></label>
        <label class="label">{{ $t('crud.fields.titleAm') }}<input v-model="blogPost.titleAm" class="field" maxlength="200"></label>
      </div>
      <div class="grid gap-4 sm:grid-cols-2">
        <label class="label">{{ $t('blog.fields.excerptEn') }}<textarea v-model="blogPost.excerptEn" class="field min-h-24" maxlength="500"></textarea></label>
        <label class="label">{{ $t('blog.fields.excerptOm') }}<textarea v-model="blogPost.excerptOm" class="field min-h-24" maxlength="500"></textarea></label>
        <label class="label">{{ $t('blog.fields.excerptAm') }}<textarea v-model="blogPost.excerptAm" class="field min-h-24" maxlength="500"></textarea></label>
      </div>
      <div class="grid gap-4 lg:grid-cols-3">
        <label class="label">{{ $t('crud.fields.bodyEn') }}<textarea v-model="blogPost.bodyEn" class="field min-h-40" maxlength="20000" required></textarea></label>
        <label class="label">{{ $t('crud.fields.bodyOm') }}<textarea v-model="blogPost.bodyOm" class="field min-h-40" maxlength="20000"></textarea></label>
        <label class="label">{{ $t('crud.fields.bodyAm') }}<textarea v-model="blogPost.bodyAm" class="field min-h-40" maxlength="20000"></textarea></label>
      </div>
      <label class="flex items-center gap-2 text-sm"><input v-model="blogPost.published" type="checkbox" class="rounded border-slate-300 text-forest-700 focus:ring-forest-600">{{ $t('blog.publishImmediately') }}</label>
      <button class="button-primary" :disabled="busy">{{ busy ? $t('common.saving') : $t('blog.create') }}</button>
    </form>
  </section>
</template>
