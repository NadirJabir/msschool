<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { registrarApi } from '../api/registrarApi'
import { useAuthStore } from '../stores/auth'
import StatusMessage from '../components/StatusMessage.vue'

const auth = useAuthStore()
const statsLoading = ref(false)
const statsError = ref('')
const stats = ref<{ to: string; label: string; value: number; icon: string }[]>([])
const isAdministrator = computed(() => auth.role === 'SUPER_ADMIN' || auth.role === 'REGISTRAR')
const roleLabel = computed(() => {
  if (auth.role === 'SUPER_ADMIN') return 'portal.admin'
  if (auth.role === 'REGISTRAR') return 'portal.registrar'
  if (auth.role === 'TEACHER') return 'portal.teacher'
  if (auth.role === 'STUDENT') return 'portal.student'
  if (auth.role === 'PARENT') return 'portal.parent'
  return 'workspace.dashboard'
})
const cards = computed(() => {
  if (isAdministrator.value) return [
    { to: '/workspace/students', title: 'crud.resources.students', description: 'workspace.studentsDescription' },
    { to: '/workspace/teachers', title: 'crud.resources.teachers', description: 'workspace.teachersDescription' },
    { to: '/workspace/academic-years', title: 'crud.resources.academicYear', description: 'workspace.academicYearsDescription' },
    { to: '/workspace/sections', title: 'crud.resources.sections', description: 'workspace.sectionsDescription' },
    { to: '/workspace/assessments', title: 'crud.resources.assessments', description: 'workspace.assessmentsDescription' },
  ]
  if (auth.role === 'TEACHER') return [
    { to: '/workspace/teacher', title: 'portal.teacher', description: 'workspace.teacherDescription' },
  ]
  if (auth.role === 'STUDENT') return [
    { to: '/workspace/student', title: 'portal.report', description: 'workspace.studentDescription' },
  ]
  if (auth.role === 'PARENT') return [
    { to: '/workspace/parent', title: 'portal.report', description: 'workspace.parentDescription' },
  ]
  return []
})

onMounted(async () => {
  if (!isAdministrator.value) return
  statsLoading.value = true
  statsError.value = ''
  try {
    const [students, teachers, parents, years] = await Promise.all([
      registrarApi.students(0, 1),
      registrarApi.teachers(0, 1),
      registrarApi.parents(0, 1),
      registrarApi.years(0, 1),
    ])
    stats.value = [
      { to: '/workspace/students', label: 'crud.resources.students', value: students.totalElements, icon: 'ST' },
      { to: '/workspace/teachers', label: 'crud.resources.teachers', value: teachers.totalElements, icon: 'TC' },
      { to: '/workspace/parents', label: 'crud.resources.parents', value: parents.totalElements, icon: 'PA' },
      { to: '/workspace/academic-years', label: 'crud.resources.academicYear', value: years.totalElements, icon: 'AY' },
    ]
  } catch (reason) {
    statsError.value = reason instanceof Error ? reason.message : 'common.error'
  } finally {
    statsLoading.value = false
  }
})
</script>

<template>
  <section class="w-full px-5 py-10 lg:px-8">
    <div class="dashboard-hero relative overflow-hidden rounded-xl px-6 py-7 text-white shadow-lg sm:px-8 sm:py-8">
      <div class="dashboard-hero-orb dashboard-hero-orb-one" aria-hidden="true"></div>
      <div class="dashboard-hero-orb dashboard-hero-orb-two" aria-hidden="true"></div>
      <div class="relative z-10 flex flex-wrap items-end justify-between gap-6">
        <div class="max-w-3xl">
          <span class="inline-flex items-center gap-2 rounded-md border border-amber-300/25 bg-amber-300/10 px-3 py-1.5 text-xs font-semibold tracking-wide text-amber-200">
            <span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>{{ $t(roleLabel) }}
          </span>
          <h1 class="mt-3 text-2xl font-extrabold tracking-tight sm:text-3xl">{{ $t('workspace.welcome', { name: auth.username }) }}</h1>
          <p class="mt-2 max-w-2xl text-sm leading-6 text-slate-200 sm:text-base">{{ $t('workspace.dashboardDescription') }}</p>
        </div>
        <div class="rounded-lg border border-white/15 bg-white/10 px-4 py-3 backdrop-blur-sm">
          <p class="text-[11px] font-bold uppercase tracking-[0.16em] text-slate-300">{{ $t('auth.userId') }}</p>
          <p class="mt-1 text-2xl font-extrabold tracking-wider">{{ auth.userNumber }}</p>
        </div>
      </div>
    </div>
    <div v-if="isAdministrator" class="mt-6">
      <StatusMessage v-if="statsError" :error="statsError" />
      <div v-else-if="statsLoading" class="grid gap-3 sm:grid-cols-2 xl:grid-cols-4" aria-busy="true">
        <div v-for="item in 4" :key="item" class="skeleton h-24 rounded-xl"></div>
      </div>
      <div v-else class="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
        <RouterLink v-for="stat in stats" :key="stat.to" :to="stat.to" class="dashboard-stat">
          <span class="dashboard-stat-icon" aria-hidden="true">{{ stat.icon }}</span>
          <span class="min-w-0">
            <span class="block text-xs font-semibold text-slate-500">{{ $t(stat.label) }}</span>
            <span class="mt-1 block text-2xl font-extrabold tracking-tight text-slate-900">{{ stat.value.toLocaleString() }}</span>
          </span>
          <svg aria-hidden="true" viewBox="0 0 20 20" fill="none" class="ml-auto h-4 w-4 shrink-0 text-slate-300"><path d="M4 10h11m-4-4 4 4-4 4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>
        </RouterLink>
      </div>
    </div>
    <div class="mt-9 flex flex-wrap items-end justify-between gap-3">
      <div>
        <p class="text-xs font-bold uppercase tracking-[0.16em] text-amber-700">{{ $t('workspace.quickActions') }}</p>
        <h2 class="mt-1 text-xl font-bold tracking-tight text-slate-900">{{ $t('workspace.workspaceModules') }}</h2>
      </div>
      <p class="text-sm text-slate-500">{{ $t('workspace.chooseModule') }}</p>
    </div>
    <div class="mt-5 grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
      <RouterLink v-for="(card, index) in cards" :key="card.to" :to="card.to" class="dashboard-card group">
        <div class="flex items-start justify-between gap-4">
          <span class="dashboard-card-icon" aria-hidden="true">{{ String(index + 1).padStart(2, '0') }}</span>
          <svg aria-hidden="true" viewBox="0 0 20 20" fill="none" class="mt-1 h-5 w-5 text-slate-300 transition group-hover:translate-x-1 group-hover:text-forest-700"><path d="M4 10h11m-4-4 4 4-4 4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>
        </div>
        <h3 class="mt-5 text-lg font-bold text-slate-900 transition group-hover:text-forest-800">{{ $t(card.title) }}</h3>
        <p class="mt-2 text-sm leading-6 text-slate-500">{{ $t(card.description) }}</p>
      </RouterLink>
    </div>
    <p v-if="!cards.length" class="mt-6 rounded-xl border border-amber-200 bg-amber-50 p-5 text-sm text-amber-900">{{ $t('portal.workspaceUnavailable') }}</p>
  </section>
</template>
