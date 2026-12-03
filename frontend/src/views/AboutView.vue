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

const grades = computed(() => info.value?.grades ?? ['9', '10', '11', '12'])
const streams = computed(() => info.value?.streams ?? ['GENERAL', 'NATURAL_SCIENCE', 'SOCIAL_SCIENCE'])
const mapUrl = 'https://maps.app.goo.gl/4e8FnU8MzCMpdVt28'
const streamLabels: Record<string, string> = {
  GENERAL: 'academics.general',
  NATURAL_SCIENCE: 'academics.natural',
  SOCIAL_SCIENCE: 'academics.social',
}
</script>

<template>
  <div>
    <section class="public-hero relative overflow-hidden text-white">
      <div class="public-hero-pattern" aria-hidden="true"></div>
      <div class="relative mx-auto grid max-w-7xl items-center gap-10 px-5 py-14 sm:py-16 lg:grid-cols-[1.15fr_.85fr] lg:py-20">
        <div class="relative z-10">
          <p class="mb-4 inline-flex items-center gap-2 rounded-full border border-amber-300/25 bg-amber-300/10 px-3 py-1.5 text-xs font-bold tracking-[.16em] text-amber-200">
            <span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>{{ $t('about.eyebrow') }}
          </p>
          <h1 class="max-w-3xl text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">{{ $t('about.title') }}</h1>
          <p class="mt-5 max-w-2xl text-base leading-7 text-slate-200 sm:text-lg sm:leading-8">{{ $t('about.intro') }}</p>
          <div class="mt-7 flex flex-wrap gap-3">
            <RouterLink class="button-primary gap-2" to="/academics">{{ $t('about.academicsAction') }} <span aria-hidden="true">→</span></RouterLink>
            <RouterLink class="public-hero-secondary" to="/contact">{{ $t('nav.contact') }}</RouterLink>
          </div>
        </div>
        <div class="public-overview-card relative z-10">
          <div class="flex items-start gap-4">
            <span class="grid h-12 w-12 shrink-0 place-items-center rounded-xl bg-amber-400 text-slate-950" aria-hidden="true">
              <img src="/favicon.svg" alt="" class="h-10 w-10">
            </span>
            <div>
              <p class="text-xs font-bold uppercase tracking-[.16em] text-amber-300">{{ $t('about.commitmentEyebrow') }}</p>
              <h2 class="mt-2 text-xl font-bold leading-snug text-white">{{ $t('about.commitmentTitle') }}</h2>
            </div>
          </div>
          <p class="mt-5 border-t border-white/10 pt-4 text-sm leading-6 text-slate-300">{{ $t('about.commitmentText') }}</p>
          <div class="mt-5 flex items-center gap-3">
            <span class="grid h-9 w-9 place-items-center rounded-lg bg-white/10 text-amber-300" aria-hidden="true">⌖</span>
            <p class="text-sm leading-6 text-slate-300">{{ info?.location ?? $t('contact.location') }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="mx-auto max-w-7xl px-5 py-12 sm:py-16">
      <div class="mb-8 max-w-3xl">
        <p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('about.profileEyebrow') }}</p>
        <h2 class="section-title mt-2">{{ $t('about.profileTitle') }}</h2>
        <p class="mt-4 leading-7 text-slate-600">{{ $t('about.profileText') }}</p>
      </div>

      <LoadingState v-if="loading" />
      <div v-else-if="failed" class="mb-5 rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-sm leading-6 text-amber-950" role="status">
        {{ $t('about.factsUnavailable') }}
      </div>
      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <article class="public-pathway-card">
          <span class="public-link-icon" aria-hidden="true">01</span>
          <p class="mt-5 text-3xl font-extrabold tracking-tight text-forest-900">{{ grades[0] }}–{{ grades[grades.length - 1] }}</p>
          <h3 class="mt-2 text-sm font-bold text-slate-700">{{ $t('about.gradeSpan') }}</h3>
        </article>
        <article class="public-pathway-card">
          <span class="public-link-icon" aria-hidden="true">02</span>
          <p class="mt-5 text-3xl font-extrabold tracking-tight text-forest-900">{{ grades.length }}</p>
          <h3 class="mt-2 text-sm font-bold text-slate-700">{{ $t('about.gradeLevels') }}</h3>
        </article>
        <article class="public-pathway-card">
          <span class="public-link-icon" aria-hidden="true">03</span>
          <p class="mt-5 text-3xl font-extrabold tracking-tight text-forest-900">{{ streams.length }}</p>
          <h3 class="mt-2 text-sm font-bold text-slate-700">{{ $t('about.pathways') }}</h3>
        </article>
        <article class="public-pathway-card">
          <span class="public-link-icon" aria-hidden="true">04</span>
          <p class="mt-5 text-lg font-extrabold leading-8 text-forest-900">{{ info?.location ?? $t('contact.location') }}</p>
          <h3 class="mt-2 text-sm font-bold text-slate-700">{{ $t('about.locationLabel') }}</h3>
        </article>
      </div>
    </section>

    <section class="mx-auto max-w-7xl px-5 py-12 sm:py-16">
      <div class="mb-8 max-w-3xl">
        <p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('about.messageEyebrow') }}</p>
        <h2 class="section-title mt-2">{{ $t('about.messageTitle') }}</h2>
      </div>
      <div class="grid gap-5 md:grid-cols-3">
        <article class="public-pathway-card">
          <span class="public-link-icon" aria-hidden="true">01</span>
          <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('about.opportunityTitle') }}</h3>
          <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('about.opportunityText') }}</p>
        </article>
        <article class="public-pathway-card">
          <span class="public-link-icon" aria-hidden="true">02</span>
          <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('about.purposeTitle') }}</h3>
          <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('about.purposeText') }}</p>
        </article>
        <article class="public-pathway-card">
          <span class="public-link-icon" aria-hidden="true">03</span>
          <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('about.partnershipTitle') }}</h3>
          <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('about.partnershipText') }}</p>
        </article>
      </div>
    </section>

    <section class="bg-white">
      <div class="mx-auto max-w-7xl px-5 py-12 sm:py-16">
        <div class="mb-8 max-w-3xl">
          <p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('about.approachEyebrow') }}</p>
          <h2 class="section-title mt-2">{{ $t('about.approachTitle') }}</h2>
          <p class="mt-4 leading-7 text-slate-600">{{ $t('about.approachIntro') }}</p>
        </div>
        <div class="grid gap-5 md:grid-cols-3">
          <article class="public-link-card">
            <span class="public-link-icon" aria-hidden="true">01</span>
            <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('about.foundationTitle') }}</h3>
            <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('about.foundationText') }}</p>
          </article>
          <article class="public-link-card">
            <span class="public-link-icon" aria-hidden="true">02</span>
            <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('about.pathwayTitle') }}</h3>
            <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('about.pathwayText') }}</p>
            <div class="mt-4 flex flex-wrap gap-2">
              <span v-for="stream in streams" :key="stream" class="public-tag">{{ $t(streamLabels[stream] ?? 'academics.general') }}</span>
            </div>
          </article>
          <article class="public-link-card">
            <span class="public-link-icon" aria-hidden="true">03</span>
            <h3 class="mt-5 text-lg font-bold text-forest-900">{{ $t('about.communityTitle') }}</h3>
            <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('about.communityText') }}</p>
          </article>
        </div>
      </div>
    </section>

    <section class="mx-auto grid max-w-7xl gap-6 px-5 py-12 sm:py-16 lg:grid-cols-[1fr_.9fr]">
      <article class="public-pathway-card flex flex-col justify-between">
        <div>
          <p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('about.locationEyebrow') }}</p>
          <h2 class="section-title mt-2">{{ $t('about.locationTitle') }}</h2>
          <p class="mt-4 max-w-xl leading-7 text-slate-600">{{ $t('about.locationText') }}</p>
        </div>
        <div class="mt-6 flex flex-wrap gap-3">
          <a class="button-primary gap-2" :href="mapUrl" target="_blank" rel="noopener noreferrer">
            {{ $t('contactPage.mapAction') }} <span aria-hidden="true">↗</span>
          </a>
          <RouterLink class="button-secondary" to="/contact">{{ $t('nav.contact') }}</RouterLink>
        </div>
      </article>
      <div class="overflow-hidden rounded-2xl border border-slate-200 bg-slate-50 p-6 sm:p-8">
        <div class="flex h-full flex-col justify-between gap-8">
          <div>
            <span class="public-link-icon" aria-hidden="true">⌖</span>
            <h3 class="mt-5 text-xl font-bold text-forest-900">{{ info?.location ?? $t('contact.location') }}</h3>
            <p class="mt-2 text-sm leading-6 text-slate-600">{{ $t('about.coordinates') }}</p>
          </div>
          <a class="flex items-center justify-between gap-4 rounded-xl border border-slate-200 bg-white p-4 text-sm font-bold text-forest-900 no-underline transition hover:border-amber-300 hover:shadow-md" href="https://web.facebook.com/Mecharasecschool/" target="_blank" rel="noopener noreferrer">
            <span class="flex items-center gap-3">
              <span class="grid h-10 w-10 place-items-center rounded-lg bg-blue-50 text-lg font-bold text-blue-700" aria-hidden="true">f</span>
              <span><span class="block">{{ $t('about.facebookTitle') }}</span><span class="mt-1 block text-xs font-medium text-slate-500">{{ $t('about.facebookText') }}</span></span>
            </span>
            <span aria-hidden="true">↗</span>
          </a>
        </div>
      </div>
    </section>

    <section class="px-5 pb-14">
      <div class="public-footer-cta mx-auto flex max-w-7xl flex-col items-start justify-between gap-6 rounded-2xl px-6 py-8 sm:flex-row sm:items-center sm:px-8">
        <div>
          <h2 class="text-xl font-bold text-white">{{ $t('aboutCta.title') }}</h2>
          <p class="mt-2 max-w-2xl text-sm leading-6 text-slate-300">{{ $t('aboutCta.text') }}</p>
        </div>
        <div class="flex w-full flex-col gap-3 sm:w-auto sm:flex-row">
          <RouterLink class="button-primary shrink-0" to="/academics">{{ $t('about.academicsAction') }}</RouterLink>
          <RouterLink class="public-hero-secondary shrink-0" to="/contact">{{ $t('nav.contact') }}</RouterLink>
        </div>
      </div>
    </section>
  </div>
</template>
