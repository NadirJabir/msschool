<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { publicApi } from '../api/publicApi'
import type { SchoolInfo } from '../api/types'
import LoadingState from '../components/LoadingState.vue'

const info = ref<SchoolInfo | null>(null)
const loading = ref(true)
const failed = ref(false)

onMounted(async () => {
  try {
    info.value = await publicApi.schoolInfo()
  } catch {
    failed.value = true
  } finally {
    loading.value = false
  }
})

const localizedStreams: Record<string, string> = {
  GENERAL: 'academics.general',
  NATURAL_SCIENCE: 'academics.natural',
  SOCIAL_SCIENCE: 'academics.social',
}

const pathways = computed(() => {
  const grades = [...(info.value?.grades ?? ['9', '10', '11', '12'])].sort(
    (first, second) => Number(first) - Number(second),
  )
  const streams = info.value?.streams ?? ['GENERAL', 'NATURAL_SCIENCE', 'SOCIAL_SCIENCE']

  return [
    {
      key: 'foundation',
      grades: grades.filter((grade) => Number(grade) <= 10),
      streams: streams.filter((stream) => stream === 'GENERAL'),
      title: 'academics.foundationTitle',
      description: 'academics.foundationText',
    },
    {
      key: 'specialization',
      grades: grades.filter((grade) => Number(grade) > 10),
      streams: streams.filter((stream) => stream !== 'GENERAL'),
      title: 'academics.specializationTitle',
      description: 'academics.specializationText',
    },
  ].filter((pathway) => pathway.grades.length > 0)
})
</script>

<template>
  <div>
    <section class="public-hero relative overflow-hidden text-white">
      <div class="public-hero-pattern" aria-hidden="true"></div>
      <div class="relative mx-auto grid max-w-7xl items-center gap-10 px-5 py-14 sm:py-16 lg:grid-cols-[1.2fr_.8fr] lg:py-20">
        <div class="relative z-10">
          <p class="mb-4 inline-flex items-center gap-2 rounded-full border border-amber-300/25 bg-amber-300/10 px-3 py-1.5 text-xs font-bold tracking-[.16em] text-amber-200">
            <span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>{{ $t('academics.eyebrow') }}
          </p>
          <h1 class="max-w-3xl text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">{{ $t('academics.title') }}</h1>
          <p class="mt-5 max-w-2xl text-base leading-7 text-slate-200 sm:text-lg sm:leading-8">{{ $t('academics.intro') }}</p>
          <div class="mt-7 flex flex-wrap gap-3">
            <RouterLink class="button-primary gap-2" to="/notices">{{ $t('academics.noticesAction') }} <span aria-hidden="true">→</span></RouterLink>
            <RouterLink class="public-hero-secondary" to="/login">{{ $t('academics.portalAction') }}</RouterLink>
          </div>
        </div>
        <div class="public-overview-card relative z-10">
          <p class="text-xs font-bold uppercase tracking-[.16em] text-amber-300">{{ $t('academics.journeyTitle') }}</p>
          <p class="mt-3 text-lg font-bold leading-7 text-white">{{ $t('academics.journeyText') }}</p>
          <div class="mt-6 grid grid-cols-2 gap-3">
            <div class="public-overview-stat">
              <p class="text-3xl font-extrabold">{{ info?.grades[0] ?? '9' }}–{{ info?.grades.at(-1) ?? '12' }}</p>
              <p class="mt-1 text-xs font-medium text-slate-300">{{ $t('home.grades') }}</p>
            </div>
            <div class="public-overview-stat">
              <p class="text-3xl font-extrabold">{{ info?.streams.length ?? 3 }}</p>
              <p class="mt-1 text-xs font-medium text-slate-300">{{ $t('home.streams') }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="mx-auto max-w-7xl px-5 py-12 sm:py-16">
      <div class="mb-8 max-w-3xl">
        <p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('academics.curriculum') }}</p>
        <h2 class="section-title mt-2">{{ $t('academics.pathwaysTitle') }}</h2>
        <p class="mt-4 leading-7 text-slate-600">{{ $t('academics.pathwaysIntro') }}</p>
      </div>

      <LoadingState v-if="loading" />
      <p v-else-if="failed" class="status-error">{{ $t('common.error') }}</p>
      <div v-else class="grid gap-5 md:grid-cols-2">
        <article v-for="pathway in pathways" :key="pathway.key" class="public-pathway-card">
          <div class="flex items-start justify-between gap-3">
            <span class="public-pathway-grade">{{ $t('gradeRangeLabel', { range: `${pathway.grades[0]}–${pathway.grades.at(-1)}` }) }}</span>
            <span class="public-pathway-mark" aria-hidden="true">{{ pathway.key === 'foundation' ? '01' : '02' }}</span>
          </div>
          <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t(pathway.title) }}</h3>
          <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t(pathway.description) }}</p>
          <ul class="mt-5 space-y-2 border-t border-slate-100 pt-4 text-sm font-semibold text-slate-700">
            <li v-for="stream in pathway.streams" :key="stream" class="flex items-center gap-2">
              <span class="h-1.5 w-1.5 rounded-full bg-amber-500" aria-hidden="true"></span>
              {{ $t(localizedStreams[stream] ?? 'academics.general') }}
            </li>
          </ul>
        </article>
      </div>
    </section>

    <section class="bg-white">
      <div class="mx-auto max-w-7xl px-5 py-12 sm:py-16">
        <div class="mb-8 max-w-3xl">
          <p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('academics.learningEyebrow') }}</p>
          <h2 class="section-title mt-2">{{ $t('academics.learningTitle') }}</h2>
          <p class="mt-4 leading-7 text-slate-600">{{ $t('academics.learningIntro') }}</p>
        </div>
        <div class="grid gap-4 md:grid-cols-3">
          <article class="public-link-card">
            <span class="public-link-icon" aria-hidden="true">01</span>
            <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('academics.prepareTitle') }}</h3>
            <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('academics.prepareText') }}</p>
          </article>
          <article class="public-link-card">
            <span class="public-link-icon" aria-hidden="true">02</span>
            <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('academics.practiceTitle') }}</h3>
            <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('academics.practiceText') }}</p>
          </article>
          <article class="public-link-card">
            <span class="public-link-icon" aria-hidden="true">03</span>
            <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('academics.progressTitle') }}</h3>
            <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('academics.progressText') }}</p>
          </article>
        </div>
      </div>
    </section>

    <section class="mx-auto grid max-w-7xl gap-5 px-5 py-12 sm:py-16 lg:grid-cols-3">
      <article class="public-pathway-card">
        <span class="public-link-icon" aria-hidden="true">A</span>
        <h2 class="mt-5 text-xl font-bold text-forest-900">{{ $t('academics.calendar') }}</h2>
        <p class="mt-3 leading-7 text-slate-600">{{ $t('academics.calendarText') }}</p>
        <RouterLink class="public-text-link mt-5" to="/notices">{{ $t('academics.noticesAction') }} <span aria-hidden="true">→</span></RouterLink>
      </article>
      <article class="public-pathway-card">
        <span class="public-link-icon" aria-hidden="true">B</span>
        <h2 class="mt-5 text-xl font-bold text-forest-900">{{ $t('academics.timetable') }}</h2>
        <p class="mt-3 leading-7 text-slate-600">{{ $t('academics.timetableText') }}</p>
        <RouterLink class="public-text-link mt-5" to="/contact">{{ $t('nav.contact') }} <span aria-hidden="true">→</span></RouterLink>
      </article>
      <article class="public-pathway-card">
        <span class="public-link-icon" aria-hidden="true">C</span>
        <h2 class="mt-5 text-xl font-bold text-forest-900">{{ $t('schoolSocial.title') }}</h2>
        <p class="mt-3 leading-7 text-slate-600">{{ $t('schoolSocial.text') }}</p>
        <a
          class="public-text-link mt-5"
          href="https://web.facebook.com/Mecharasecschool/"
          target="_blank"
          rel="noopener noreferrer"
        >{{ $t('schoolSocial.action') }} <span aria-hidden="true">↗</span></a>
      </article>
    </section>

    <section class="px-5 pb-14">
      <div class="public-footer-cta mx-auto flex max-w-7xl flex-col items-start justify-between gap-6 rounded-2xl px-6 py-8 sm:flex-row sm:items-center sm:px-8">
        <div>
          <h2 class="text-xl font-bold text-white">{{ $t('academics.familyTitle') }}</h2>
          <p class="mt-2 max-w-2xl text-sm leading-6 text-slate-300">{{ $t('academics.familyText') }}</p>
        </div>
        <RouterLink class="button-primary shrink-0" to="/login">{{ $t('academics.portalAction') }} <span class="ml-2" aria-hidden="true">→</span></RouterLink>
      </div>
    </section>
  </div>
</template>
