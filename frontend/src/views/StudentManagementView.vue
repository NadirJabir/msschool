<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { SCHOOL_RECORDS_CHANGED_EVENT } from '../api/client'
import { registrarApi } from '../api/registrarApi'
import type { Page, Section } from '../api/types'
import { useAuthStore } from '../stores/auth'
import ManagementConsole from '../components/ManagementConsole.vue'
import StatusMessage from '../components/StatusMessage.vue'

const auth = useAuthStore()
const busy = ref(false)
const error = ref('')
const saved = ref(false)
const sections = ref<Section[]>([])
const sectionsLoading = ref(true)
const sectionsError = ref('')
const student = ref({ username: '', initialPassword: '', studentNumber: '', firstName: '', middleName: '', lastName: '', sectionId: '', dateOfBirth: '', gender: '', enrolledOn: new Date().toISOString().slice(0, 10) })
let sectionRequestId = 0

async function loadSections(): Promise<void> {
  const requestId = ++sectionRequestId
  sectionsLoading.value = true
  sectionsError.value = ''
  try {
    const allSections: Section[] = []
    let page = 0
    let totalPages = 1
    while (page < totalPages) {
      const response: Page<Section> = await registrarApi.sections(page, 100)
      allSections.push(...response.content)
      totalPages = response.totalPages
      page += 1
    }
    if (requestId === sectionRequestId) sections.value = allSections
  } catch (reason) {
    if (requestId === sectionRequestId) sectionsError.value = reason instanceof Error ? reason.message : 'common.error'
  } finally {
    if (requestId === sectionRequestId) sectionsLoading.value = false
  }
}

function refreshSectionsWhenVisible(): void {
  if (document.visibilityState === 'visible') void loadSections()
}

onMounted(() => {
  window.addEventListener(SCHOOL_RECORDS_CHANGED_EVENT, refreshSectionsWhenVisible)
  window.addEventListener('focus', refreshSectionsWhenVisible)
  document.addEventListener('visibilitychange', refreshSectionsWhenVisible)
  void loadSections()
})
onBeforeUnmount(() => {
  window.removeEventListener(SCHOOL_RECORDS_CHANGED_EVENT, refreshSectionsWhenVisible)
  window.removeEventListener('focus', refreshSectionsWhenVisible)
  document.removeEventListener('visibilitychange', refreshSectionsWhenVisible)
})

async function enroll(): Promise<void> {
  error.value = ''
  saved.value = false
  if (student.value.initialPassword.length < 12) {
    error.value = 'feedback.passwordLength'
    return
  }
  busy.value = true
  try {
    const sectionId = Number(student.value.sectionId)
    if (!Number.isSafeInteger(sectionId) || sectionId < 1 || sectionId > 9999) {
      throw new Error('Enter a valid section ID between 0001 and 9999.')
    }
    await registrarApi.enrollStudent({
      ...student.value,
      sectionId,
      middleName: student.value.middleName || undefined,
      dateOfBirth: student.value.dateOfBirth || undefined,
      gender: student.value.gender || undefined,
    })
    saved.value = true
    student.value = { username: '', initialPassword: '', studentNumber: '', firstName: '', middleName: '', lastName: '', sectionId: '', dateOfBirth: '', gender: '', enrolledOn: new Date().toISOString().slice(0, 10) }
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : 'common.error'
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <section class="w-full px-5 py-10 lg:px-8">
    <p class="text-sm font-bold uppercase tracking-widest text-clay-700">{{ $t('workspace.management') }}</p>
    <h1 class="section-title mt-2">{{ $t('crud.resources.students') }}</h1>
    <p class="mt-3 text-slate-600">{{ $t('workspace.studentsDescription') }}</p>
    <form class="card mt-6 space-y-4" @submit.prevent="enroll">
      <h2 class="text-lg font-bold text-forest-900">{{ $t('portal.enroll') }}</h2>
      <StatusMessage :error="error.startsWith('feedback.') || error.startsWith('common.') ? $t(error) : error" :success="saved ? $t('common.success') : ''" />
      <StatusMessage v-if="sectionsError" :error="sectionsError.startsWith('common.') ? $t(sectionsError) : sectionsError" />
      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <label class="label">{{ $t('portal.username') }}<input v-model="student.username" class="field" :placeholder="$t('formHints.username')" autocomplete="username" maxlength="80" required></label>
        <label class="label">{{ $t('portal.password') }}<input v-model="student.initialPassword" class="field" type="password" :placeholder="$t('formHints.initialPassword')" minlength="12" maxlength="72" autocomplete="new-password" required></label>
        <label class="label">{{ $t('portal.studentNumber') }}<input v-model="student.studentNumber" class="field" :placeholder="$t('formHints.studentNumber')" maxlength="40" required></label>
        <label class="label">{{ $t('portal.firstName') }}<input v-model="student.firstName" class="field" :placeholder="$t('formHints.firstName')" autocomplete="given-name" maxlength="100" required></label>
        <label class="label">{{ $t('crud.fields.middleName') }}<input v-model="student.middleName" class="field" :placeholder="$t('formHints.middleName')" autocomplete="additional-name" maxlength="100"></label>
        <label class="label">{{ $t('portal.lastName') }}<input v-model="student.lastName" class="field" :placeholder="$t('formHints.lastName')" autocomplete="family-name" maxlength="100" required></label>
        <label class="label">{{ $t('portal.sectionName') }}<select v-model="student.sectionId" class="field" required :disabled="sectionsLoading || !sections.length"><option value="">{{ sectionsLoading ? $t('lookup.loading') : $t('lookup.choose') }}</option><option v-for="section in sections" :key="section.id" :value="String(section.id)">{{ String(section.id).padStart(4, '0') }} · {{ section.name }} · {{ $t('portal.grade') }} {{ section.grade }}</option></select></label>
        <label class="label">{{ $t('crud.fields.dateOfBirth') }}<input v-model="student.dateOfBirth" class="field" type="date"></label>
        <label class="label">{{ $t('portal.date') }}<input v-model="student.enrolledOn" class="field" type="date" required></label>
        <label class="label">{{ $t('portal.gender') }}<select v-model="student.gender" class="field"><option value="">{{ $t('formHints.genderSelect') }}</option><option value="FEMALE">{{ $t('formHints.genderFemale') }}</option><option value="MALE">{{ $t('formHints.genderMale') }}</option><option value="OTHER">{{ $t('formHints.genderOther') }}</option><option value="UNSPECIFIED">{{ $t('formHints.genderUnspecified') }}</option></select></label>
      </div>
      <p v-if="!sectionsLoading && !sectionsError && !sections.length" class="text-sm text-amber-800">{{ $t('lookup.createFirst', { item: $t('crud.resources.sections') }) }} <RouterLink class="font-semibold underline" to="/workspace/sections">{{ $t('lookup.createNow', { item: $t('crud.resources.sections') }) }}</RouterLink></p>
      <button class="button-primary" :disabled="busy || sectionsLoading || !sections.length">{{ busy ? $t('common.saving') : $t('portal.enroll') }}</button>
    </form>
    <ManagementConsole class="mt-6" :super-admin="auth.role === 'SUPER_ADMIN'" resource="students" />
  </section>
</template>
