<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { studentParentApi } from '../api/studentParentApi'
import type { ReportCard, Student } from '../api/types'
import { useAuthStore } from '../stores/auth'
import LoadingState from '../components/LoadingState.vue'

const auth = useAuthStore()
const report = ref<ReportCard | null>(null)
const children = ref<Student[]>([])
const selectedStudent = ref<number | ''>('')
const loading = ref(true)
const error = ref('')
const name = computed(() => report.value?.studentName ?? '')
function printReport(): void {
  window.print()
}

async function loadReport(id?: number | string): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    report.value = id ? await studentParentApi.report(id) : await studentParentApi.ownReport()
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : 'common.error'
  } finally { loading.value = false }
}
onMounted(async () => {
  if (auth.role === 'PARENT') {
    try {
      children.value = await studentParentApi.children()
      if (children.value[0]) {
        selectedStudent.value = children.value[0].id
        await loadReport(selectedStudent.value)
      } else loading.value = false
    } catch (reason) {
      error.value = reason instanceof Error ? reason.message : 'common.error'
      loading.value = false
    }
  } else await loadReport()
})
</script>

<template>
  <section class="w-full px-5 py-12">
    <div class="flex flex-wrap items-end justify-between gap-4">
      <div><p class="text-sm font-bold uppercase tracking-widest text-clay-700">{{ $t('portal.report') }}</p><h1 class="section-title mt-2">{{ name || $t(`portal.${auth.role === 'PARENT' ? 'parent' : 'student'}`) }}</h1></div>
      <div class="flex w-full flex-wrap gap-3 no-print sm:w-auto sm:flex-nowrap">
        <select v-if="auth.role === 'PARENT' && children.length" v-model="selectedStudent" class="field mt-0 min-w-0 flex-1 sm:w-auto sm:flex-none" @change="loadReport(selectedStudent)">
          <option v-for="child in children" :key="child.id" :value="child.id">{{ child.firstName }} {{ child.lastName }} · {{ child.studentNumber }}</option>
        </select>
        <button class="button-secondary" :disabled="loading || !report" @click="printReport">{{ $t('common.print') }}</button>
      </div>
    </div>
    <LoadingState v-if="loading" class="mt-8" />
    <p v-else-if="error" role="alert" class="status-error mt-8">{{ error }}</p>
    <p v-else-if="!report" class="card mt-8">{{ $t('common.empty') }}</p>
    <div v-else class="mt-8 space-y-6">
      <div class="grid gap-4 sm:grid-cols-2">
        <article class="card"><p class="text-sm text-slate-500">{{ $t('portal.attendance') }}</p><div class="mt-4 grid grid-cols-2 gap-3">
          <div v-for="status in ['PRESENT','ABSENT','LATE','EXCUSED'] as const" :key="status" class="rounded-xl bg-forest-50 p-3"><p class="text-xs uppercase text-slate-500">{{ $t(`portal.${status.toLowerCase()}`) }}</p><p class="mt-1 text-2xl font-bold text-forest-900">{{ report.attendanceCounts?.[status] ?? 0 }}</p></div>
        </div></article>
        <article class="card"><p class="text-sm text-slate-500">{{ $t('portal.term') }}</p><div class="mt-4 flex flex-wrap gap-3">
          <div v-for="(average, term) in report.termAverages" :key="term" class="min-w-24 rounded-xl bg-clay-100 p-4"><p class="text-xs text-clay-700">Term {{ term }}</p><p class="mt-1 text-2xl font-bold text-clay-700">{{ Number(average).toFixed(1) }}%</p></div>
          <p v-if="!Object.keys(report.termAverages ?? {}).length" class="text-sm text-slate-500">{{ $t('common.empty') }}</p>
        </div></article>
      </div>
      <article class="card overflow-x-auto">
        <div class="flex items-center justify-between"><h2 class="text-xl font-bold text-forest-900">{{ $t('portal.subjects') }}</h2><span class="text-sm text-slate-500">{{ report.subjects.length }}</span></div>
        <table class="mt-4 w-full min-w-[400px] text-left text-sm">
          <thead><tr class="border-b text-slate-500"><th class="py-3 font-semibold">{{ $t('portal.subjects') }}</th><th class="py-3 text-right font-semibold">{{ $t('portal.report') }}</th></tr></thead>
          <tbody><tr v-for="subject in report.subjects" :key="subject.subjectId" class="border-b last:border-0"><td class="py-3">{{ subject.subject }}</td><td class="py-3 text-right font-bold text-forest-800">{{ Number(subject.scorePercent).toFixed(1) }}%</td></tr></tbody>
        </table>
      </article>
    </div>
  </section>
</template>
