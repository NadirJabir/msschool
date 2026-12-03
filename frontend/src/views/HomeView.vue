<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { publicApi } from '../api/publicApi'
import type { SchoolInfo } from '../api/types'
import LoadingState from '../components/LoadingState.vue'

const info = ref<SchoolInfo | null>(null)
const loading = ref(true)
const failed = ref(false)
onMounted(async () => {
  try { info.value = await publicApi.schoolInfo() } catch { failed.value = true } finally { loading.value = false }
})
</script>

<template>
  <div>
    <section class="public-hero relative overflow-hidden text-white">
      <div class="public-hero-pattern" aria-hidden="true"></div>
      <div class="relative mx-auto grid max-w-7xl items-center gap-12 px-5 py-16 sm:py-20 lg:grid-cols-[1.15fr_.85fr] lg:py-24">
        <div class="relative z-10">
          <p class="mb-5 inline-flex items-center gap-2 rounded-full border border-amber-300/25 bg-amber-300/10 px-3 py-1.5 text-xs font-bold tracking-[.16em] text-amber-200">
            <span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>{{ $t('home.eyebrow') }}
          </p>
          <h1 class="max-w-3xl text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl lg:text-6xl">{{ $t('home.title') }}</h1>
          <p class="mt-6 max-w-2xl text-base leading-7 text-slate-200 sm:text-lg sm:leading-8">{{ $t('home.intro') }}</p>
          <div class="mt-8 flex flex-wrap gap-3">
            <RouterLink class="button-primary gap-2" to="/academics">{{ $t('home.explore') }} <span aria-hidden="true">→</span></RouterLink>
            <RouterLink class="public-hero-secondary" to="/contact">{{ $t('nav.contact') }}</RouterLink>
          </div>
        </div>
        <div class="public-overview-card relative z-10">
          <div class="flex items-start justify-between gap-4">
            <div><p class="text-xs font-bold uppercase tracking-[.16em] text-amber-300">{{ $t('home.welcome') }}</p><p class="mt-2 text-xl font-bold leading-snug text-white">{{ $t('home.students') }}</p></div>
            <span class="grid h-12 w-12 shrink-0 place-items-center rounded-xl bg-amber-400 text-xl font-black text-slate-950" aria-hidden="true">M</span>
          </div>
          <div class="mt-7 grid grid-cols-2 gap-3">
            <div class="public-overview-stat"><p class="text-3xl font-extrabold">{{ info?.grades[0] ?? '9' }}–{{ info?.grades.at(-1) ?? '12' }}</p><p class="mt-1 text-xs font-medium text-slate-300">{{ $t('home.grades') }}</p></div>
            <div class="public-overview-stat"><p class="text-3xl font-extrabold">{{ info?.streams.length ?? 3 }}</p><p class="mt-1 text-xs font-medium text-slate-300">{{ $t('home.streams') }}</p></div>
          </div>
          <div class="mt-5 flex items-center gap-3 border-t border-white/10 pt-4">
            <span class="grid h-9 w-9 place-items-center rounded-lg bg-white/10 text-amber-300" aria-hidden="true">⌖</span>
            <p class="text-sm leading-6 text-slate-300">{{ $t('contact.location') }}</p>
          </div>
        </div>
      </div>
    </section>
    <section class="mx-auto max-w-7xl px-5 py-14 sm:py-16">
      <div class="mb-8 flex flex-wrap items-end justify-between gap-4">
        <div><p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('home.eyebrow') }}</p><h2 class="section-title mt-2">{{ $t('home.pathwayTitle') }}</h2><p class="mt-4 max-w-2xl leading-7 text-slate-600">{{ $t('home.pathwayIntro') }}</p></div>
        <RouterLink class="public-text-link" to="/academics">{{ $t('home.explore') }} <span aria-hidden="true">→</span></RouterLink>
      </div>
      <LoadingState v-if="loading" />
      <div v-else-if="failed" class="card text-slate-600">{{ $t('common.error') }}</div>
      <div v-else class="grid gap-4 lg:grid-cols-2">
        <article class="public-pathway-card">
          <div class="flex items-start justify-between gap-4"><span class="public-pathway-grade">09–10</span><span class="public-pathway-mark" aria-hidden="true">01</span></div>
          <h3 class="mt-6 text-xl font-bold text-forest-900">{{ $t('home.foundationTitle') }}</h3>
          <p class="mt-2 leading-7 text-slate-600">{{ $t('home.foundationText') }}</p>
          <span class="public-tag mt-5">{{ $t('academics.general') }}</span>
        </article>
        <article class="public-pathway-card">
          <div class="flex items-start justify-between gap-4"><span class="public-pathway-grade">11–12</span><span class="public-pathway-mark" aria-hidden="true">02</span></div>
          <h3 class="mt-6 text-xl font-bold text-forest-900">{{ $t('home.specializationTitle') }}</h3>
          <p class="mt-2 leading-7 text-slate-600">{{ $t('home.specializationText') }}</p>
          <div class="mt-5 flex flex-wrap gap-2"><span class="public-tag">{{ $t('academics.natural') }}</span><span class="public-tag">{{ $t('academics.social') }}</span></div>
        </article>
      </div>
    </section>
    <section class="bg-white">
      <div class="mx-auto max-w-7xl px-5 py-14 sm:py-16">
        <div class="mb-8"><p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('home.metrics') }}</p><h2 class="section-title mt-2">{{ $t('home.discoverTitle') }}</h2></div>
        <div class="grid gap-4 md:grid-cols-3">
          <RouterLink to="/academics" class="public-link-card"><span class="public-link-icon" aria-hidden="true">01</span><h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('academics.curriculum') }}</h3><p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('academics.intro') }}</p><span class="public-text-link mt-5">{{ $t('home.explore') }} →</span></RouterLink>
          <RouterLink to="/notices" class="public-link-card"><span class="public-link-icon" aria-hidden="true">02</span><h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('notices.title') }}</h3><p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('academics.calendarText') }}</p><span class="public-text-link mt-5">{{ $t('nav.notices') }} →</span></RouterLink>
          <RouterLink to="/contact" class="public-link-card"><span class="public-link-icon" aria-hidden="true">03</span><h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('contact.title') }}</h3><p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('contact.location') }}</p><span class="public-text-link mt-5">{{ $t('nav.contact') }} →</span></RouterLink>
        </div>
      </div>
    </section>
    <section class="mx-auto max-w-7xl px-5 py-12">
      <article class="public-community-card">
        <span class="grid h-12 w-12 shrink-0 place-items-center rounded-xl bg-amber-100 text-xl font-bold text-amber-800" aria-hidden="true">✦</span>
        <div class="flex-1"><h2 class="text-xl font-bold text-forest-900">{{ $t('home.leadership') }}</h2><p class="mt-2 leading-7 text-slate-600">{{ $t('home.leadershipText') }}</p></div>
        <RouterLink class="button-secondary shrink-0" to="/contact">{{ $t('nav.contact') }}</RouterLink>
      </article>
    </section>
    <section class="px-5 pb-14">
      <div class="public-footer-cta mx-auto flex max-w-7xl flex-col items-start justify-between gap-6 rounded-2xl px-6 py-8 sm:flex-row sm:items-center sm:px-8">
        <div><h2 class="text-xl font-bold text-white">{{ $t('home.portalCta') }}</h2><p class="mt-2 max-w-2xl text-sm leading-6 text-slate-300">{{ $t('home.portalText') }}</p></div>
        <RouterLink class="button-primary shrink-0" to="/login">{{ $t('nav.login') }} <span class="ml-2" aria-hidden="true">→</span></RouterLink>
      </div>
    </section>
  </div>
</template>
