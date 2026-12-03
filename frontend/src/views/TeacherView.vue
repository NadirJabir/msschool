<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { SCHOOL_RECORDS_CHANGED_EVENT } from '../api/client'
import { teacherApi } from '../api/teacherApi'
import type { Assessment, AttendanceStatus, StudentRosterEntry, TeachingAssignment } from '../api/types'
import LoadingState from '../components/LoadingState.vue'
import StatusMessage from '../components/StatusMessage.vue'

const assignments = ref<TeachingAssignment[]>([])
const assignmentId = ref<number | ''>('')
const assessments = ref<Assessment[]>([])
const students = ref<StudentRosterEntry[]>([])
const assessmentId = ref<number | ''>('')
const loading = ref(true)
const busy = ref(false)
const error = ref('')
const success = ref('')
const attendanceDate = ref(new Date().toISOString().slice(0, 10))
const attendanceRows = ref<{ studentId: number | ''; status: AttendanceStatus }[]>([{ studentId: '', status: 'PRESENT' }])
const title = ref('')
const term = ref(1)
const weight = ref(10)
const maxRawScore = ref(20)
const scoreStudentId = ref<number | ''>('')
const rawScore = ref<number | null>(null)
const selectedAssessment = computed(() => assessments.value.find((entry) => entry.id === assessmentId.value))
function formatId(id: number): string {
  return String(id).padStart(4, '0')
}

async function loadAssessments(): Promise<void> {
  assessments.value = []
  students.value = []
  assessmentId.value = ''
  scoreStudentId.value = ''
  attendanceRows.value = [{ studentId: '', status: 'PRESENT' }]
  if (!assignmentId.value) return
  try {
    const [availableAssessments, roster] = await Promise.all([
      teacherApi.assessments(assignmentId.value),
      teacherApi.students(assignmentId.value),
    ])
    assessments.value = availableAssessments
    students.value = roster
  } catch (reason) { error.value = reason instanceof Error ? reason.message : 'common.error' }
}
async function refreshRosterWhenVisible(): Promise<void> {
  if (document.visibilityState !== 'visible' || !assignmentId.value) return
  const requestedAssignmentId = assignmentId.value
  try {
    const roster = await teacherApi.students(requestedAssignmentId)
    if (assignmentId.value === requestedAssignmentId) students.value = roster
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : 'common.error'
  }
}
onMounted(async () => {
  window.addEventListener(SCHOOL_RECORDS_CHANGED_EVENT, refreshRosterWhenVisible)
  window.addEventListener('focus', refreshRosterWhenVisible)
  document.addEventListener('visibilitychange', refreshRosterWhenVisible)
  try {
    assignments.value = await teacherApi.assignments()
    assignmentId.value = assignments.value[0]?.id ?? ''
    await loadAssessments()
  } catch (reason) { error.value = reason instanceof Error ? reason.message : 'common.error' } finally { loading.value = false }
})
onBeforeUnmount(() => {
  window.removeEventListener(SCHOOL_RECORDS_CHANGED_EVENT, refreshRosterWhenVisible)
  window.removeEventListener('focus', refreshRosterWhenVisible)
  document.removeEventListener('visibilitychange', refreshRosterWhenVisible)
})
watch(assignmentId, () => void loadAssessments())

async function recordAttendance(): Promise<void> {
  const rows = attendanceRows.value.map((row) => ({ studentId: Number(row.studentId), status: row.status })).filter((row) => Number.isSafeInteger(row.studentId) && row.studentId > 0 && row.studentId <= 9999)
  const ids = rows.map((row) => row.studentId)
  if (!assignmentId.value || ids.length === 0 || new Set(ids).size !== ids.length || !attendanceDate.value) { error.value = 'feedback.attendanceInvalid'; return }
  busy.value = true; error.value = ''; success.value = ''
  try {
    const sectionId = assignments.value.find((entry) => entry.id === assignmentId.value)?.sectionId
    if (!sectionId) throw new Error('The assignment does not include a section.')
    await teacherApi.recordAttendance({ sectionId, attendanceDate: attendanceDate.value, records: rows })
    success.value = 'common.success'
  } catch (reason) { error.value = reason instanceof Error ? reason.message : 'common.error' } finally { busy.value = false }
}
async function createAssessment(): Promise<void> {
  error.value = ''; success.value = ''
  if (!assignmentId.value || !title.value.trim() || term.value < 1 || term.value > 4 || weight.value <= 0 || weight.value > 100 || maxRawScore.value <= 0) { error.value = 'feedback.assessmentInvalid'; return }
  busy.value = true
  try {
    const created = await teacherApi.createAssessment({ assignmentId: assignmentId.value, title: title.value.trim(), term: term.value, weight: weight.value, maxRawScore: maxRawScore.value })
    assessments.value = [...assessments.value, created]
    assessmentId.value = created.id
    success.value = 'common.success'
    title.value = ''
  } catch (reason) { error.value = reason instanceof Error ? reason.message : 'common.error' } finally { busy.value = false }
}
async function submitScore(): Promise<void> {
  const assessment = selectedAssessment.value
  if (!assessment || assessment.locked || !scoreStudentId.value || rawScore.value === null || rawScore.value < 0 || rawScore.value > assessment.maxRawScore) {
    error.value = 'feedback.scoreInvalid'
    return
  }
  busy.value = true; error.value = ''; success.value = ''
  try {
    const studentId = Number(scoreStudentId.value)
    if (!Number.isSafeInteger(studentId) || studentId <= 0 || studentId > 9999) { error.value = 'feedback.scoreInvalid'; return }
    await teacherApi.recordScores(assessment.id, [{ studentId, rawScore: rawScore.value }])
    success.value = 'common.success'
    rawScore.value = null
  } catch (reason) { error.value = reason instanceof Error ? reason.message : 'common.error' } finally { busy.value = false }
}
function addAttendanceRow(): void {
  if (attendanceRows.value.length < 500) attendanceRows.value.push({ studentId: '', status: 'PRESENT' })
}
</script>

<template>
  <section class="w-full px-5 py-12">
    <p class="text-sm font-bold uppercase tracking-widest text-clay-700">{{ $t('portal.teacher') }}</p><h1 class="section-title mt-2">{{ $t('portal.assignments') }}</h1>
    <LoadingState v-if="loading" class="mt-8" />
    <template v-else>
      <div class="card mt-8">
        <label class="label">{{ $t('portal.selectAssignment') }}
          <select v-model="assignmentId" class="field"><option value="">{{ $t('portal.noAssignments') }}</option><option v-for="assignment in assignments" :key="assignment.id" :value="assignment.id">{{ formatId(assignment.subjectId) }} · {{ formatId(assignment.sectionId) }}</option></select>
        </label>
      </div>
      <StatusMessage class="mt-4" :error="error.startsWith('feedback.') ? $t(error) : error" :success="success ? $t(success) : ''" />
      <div v-if="assignments.length" class="mt-5 grid gap-5 lg:grid-cols-2">
        <form class="card space-y-4" @submit.prevent="recordAttendance">
          <h2 class="text-lg font-bold text-forest-900">{{ $t('portal.recordAttendance') }}</h2>
          <label class="label">{{ $t('portal.attendanceDate') }}<input v-model="attendanceDate" class="field" type="date" required></label>
          <div class="space-y-3">
            <div v-for="(row, index) in attendanceRows" :key="index" class="grid grid-cols-1 items-end gap-2 sm:grid-cols-[minmax(0,1fr)_minmax(0,1fr)_auto]">
              <label class="label">{{ $t('portal.studentName') }}<select v-model="row.studentId" class="field" required :disabled="!students.length"><option value="">{{ $t('lookup.choose') }}</option><option v-for="student in students" :key="student.id" :value="student.id">{{ formatId(student.id) }} · {{ student.firstName }} {{ student.lastName }}</option></select></label>
              <label class="label">{{ $t('common.status') }}<select v-model="row.status" class="field"><option value="PRESENT">{{ $t('portal.present') }}</option><option value="ABSENT">{{ $t('portal.absent') }}</option><option value="LATE">{{ $t('portal.late') }}</option><option value="EXCUSED">{{ $t('portal.excused') }}</option></select></label>
              <button v-if="attendanceRows.length > 1" class="button-secondary mb-0.5" type="button" :aria-label="`Remove student ${index + 1}`" @click="attendanceRows.splice(index, 1)">×</button>
            </div>
            <button class="button-secondary" type="button" :disabled="attendanceRows.length >= 500" @click="addAttendanceRow">+ {{ $t('portal.addStudent') }}</button>
          </div>
          <p v-if="!students.length" class="text-sm text-amber-800">{{ $t('lookup.noStudentsForAssignment') }}</p>
          <button class="button-primary" :disabled="busy || !students.length">{{ $t('portal.recordAttendance') }}</button>
        </form>
        <form class="card space-y-4" @submit.prevent="createAssessment">
          <h2 class="text-lg font-bold text-forest-900">{{ $t('portal.createAssessment') }}</h2>
          <label class="label">{{ $t('portal.assessment') }}<input v-model="title" class="field" :placeholder="$t('formHints.assessmentTitle')" required maxlength="120"></label>
          <div class="grid grid-cols-1 gap-3 sm:grid-cols-3"><label class="label">{{ $t('portal.term') }}<input v-model.number="term" class="field" type="number" min="1" max="4" :placeholder="$t('formHints.term')"></label><label class="label">{{ $t('portal.weight') }}<input v-model.number="weight" class="field" type="number" min="0.01" max="100" step="0.01" :placeholder="$t('formHints.weight')"></label><label class="label">{{ $t('portal.maxScore') }}<input v-model.number="maxRawScore" class="field" type="number" min="0.01" step="0.01" :placeholder="$t('formHints.maxRawScore')"></label></div>
          <button class="button-primary" :disabled="busy">{{ $t('portal.createAssessment') }}</button>
        </form>
        <form class="card space-y-4 lg:col-span-2" @submit.prevent="submitScore">
          <h2 class="text-lg font-bold text-forest-900">{{ $t('portal.scores') }}</h2>
          <label class="label">{{ $t('portal.assessments') }}<select v-model="assessmentId" class="field"><option value="">—</option><option v-for="assessment in assessments" :key="assessment.id" :value="assessment.id">{{ assessment.title }} · max {{ assessment.maxRawScore }}{{ assessment.locked ? ` · ${$t('portal.locked')}` : '' }}</option></select></label>
          <div v-if="selectedAssessment?.locked" role="status" class="rounded-xl bg-amber-50 p-3 text-sm text-amber-900">{{ $t('portal.locked') }}</div>
          <div class="grid gap-4 sm:grid-cols-2"><label class="label">{{ $t('portal.studentName') }}<select v-model="scoreStudentId" class="field" required :disabled="!students.length"><option value="">{{ $t('lookup.choose') }}</option><option v-for="student in students" :key="student.id" :value="student.id">{{ formatId(student.id) }} · {{ student.firstName }} {{ student.lastName }}</option></select></label><label class="label">{{ $t('portal.rawScore') }}<input v-model.number="rawScore" class="field" type="number" min="0" :max="selectedAssessment?.maxRawScore ?? 0" step="0.01" :placeholder="$t('formHints.rawScore')" required></label></div>
          <button class="button-primary" :disabled="busy || !selectedAssessment || selectedAssessment.locked">{{ $t('portal.scores') }}</button>
        </form>
      </div>
      <p v-else-if="!error" class="card mt-5 text-slate-600">{{ $t('portal.noAssignments') }}</p>
    </template>
  </section>
</template>
