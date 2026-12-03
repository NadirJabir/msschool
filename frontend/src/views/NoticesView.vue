<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { publicApi } from '../api/publicApi'
import type { Notice, Page } from '../api/types'
import LoadingState from '../components/LoadingState.vue'
import { useAcademicStore } from '../stores/academic'

const { locale, t, te } = useI18n()
const academic = useAcademicStore()
const results = ref<Page<Notice> | null>(null)
const loading = ref(false)
const error = ref('')
const categories = ['GENERAL', 'ACADEMIC', 'EVENT', 'URGENT']
let requestId = 0

function categoryLabel(category: string): string {
  const value = category.trim()
  const key = `notices.categories.${value.toUpperCase()}`
  return te(key) ? t(key) : value
}

function categoryStyle(category: string): string {
  switch (category.toUpperCase()) {
    case 'URGENT': return 'border-red-500 bg-red-50 text-red-800'
    case 'ACADEMIC': return 'border-blue-500 bg-blue-50 text-blue-800'
    case 'EVENT': return 'border-emerald-500 bg-emerald-50 text-emerald-800'
    default: return 'border-amber-500 bg-amber-50 text-amber-900'
  }
}

function formatDate(value: string): string {
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  const language = locale.value === 'om' ? 'om-ET' : locale.value === 'am' ? 'am-ET' : 'en'
  return new Intl.DateTimeFormat(language, { day: 'numeric', month: 'long', year: 'numeric' }).format(date)
}

const filtered = computed(() => (results.value?.content ?? []).filter((notice) =>
  `${notice.title} ${notice.body} ${notice.category}`
    .toLocaleLowerCase()
    .includes(academic.noticeSearch.trim().toLocaleLowerCase())))

async function load(reset = false): Promise<void> {
  if (reset) academic.page = 0
  const currentRequest = ++requestId
  loading.value = true
  error.value = ''
  try {
    const response = await publicApi.notices({
      page: academic.page,
      size: 8,
      category: academic.noticeCategory,
      lang: locale.value,
    })
    if (currentRequest === requestId) results.value = response
  } catch {
    if (currentRequest === requestId) error.value = 'common.error'
  } finally {
    if (currentRequest === requestId) loading.value = false
  }
}

function clearFilters(): void {
  academic.noticeSearch = ''
  academic.noticeCategory = ''
}

onMounted(() => void load())
watch([() => academic.noticeCategory, locale], () => void load(true))
</script>

<template>
  <div>
    <section class="public-hero relative overflow-hidden text-white">
      <div class="public-hero-pattern" aria-hidden="true"></div>
      <div class="relative mx-auto grid max-w-7xl items-end gap-8 px-5 py-14 sm:py-16 lg:grid-cols-[1fr_auto] lg:py-20">
        <div class="relative z-10 max-w-3xl">
          <p class="mb-4 inline-flex items-center gap-2 rounded-full border border-amber-300/25 bg-amber-300/10 px-3 py-1.5 text-xs font-bold tracking-[.16em] text-amber-200">
            <span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>{{ $t('notices.eyebrow') }}
          </p>
          <h1 class="text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">{{ $t('notices.title') }}</h1>
          <p class="mt-5 max-w-2xl text-base leading-7 text-slate-200 sm:text-lg sm:leading-8">{{ $t('notices.intro') }}</p>
        </div>
        <div class="relative z-10 hidden min-w-56 rounded-2xl border border-white/15 bg-white/[0.07] p-5 backdrop-blur-sm sm:block">
          <div class="flex items-center gap-3">
            <span class="flex h-11 w-11 items-center justify-center rounded-xl bg-amber-300/15 text-amber-200" aria-hidden="true">
              <svg class="h-5 w-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path stroke-linecap="round" stroke-linejoin="round" d="M12 6v6l4 2m5-2a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z" />
              </svg>
            </span>
            <div>
              <p class="text-xs font-bold uppercase tracking-wider text-amber-200">{{ $t('notices.officialUpdates') }}</p>
              <p class="mt-1 text-sm font-semibold text-white">{{ $t('notices.subtitle') }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="mx-auto max-w-7xl px-5 py-9 sm:py-12">
      <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-card sm:p-6">
        <div class="mb-4">
          <p class="text-xs font-extrabold uppercase tracking-[.16em] text-amber-700">{{ $t('notices.filterEyebrow') }}</p>
          <h2 class="mt-1 text-lg font-bold text-forest-900">{{ $t('notices.filterTitle') }}</h2>
        </div>
        <div class="grid gap-4 md:grid-cols-[1fr_16rem_auto] md:items-end">
          <label class="label">
            {{ $t('notices.searchLabel') }}
            <span class="relative block">
              <svg class="pointer-events-none absolute left-3 top-1/2 h-5 w-5 -translate-y-1/2 text-slate-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                <circle cx="11" cy="11" r="7" /><path stroke-linecap="round" d="m20 20-4-4" />
              </svg>
              <input v-model="academic.noticeSearch" class="field pl-10" type="search" :placeholder="$t('notices.search')">
            </span>
          </label>
          <label class="label">
            {{ $t('notices.categoryLabel') }}
            <select v-model="academic.noticeCategory" class="field">
              <option value="">{{ $t('notices.all') }}</option>
              <option v-for="category in categories" :key="category" :value="category">{{ $t(`notices.categories.${category}`) }}</option>
            </select>
          </label>
          <button v-if="academic.noticeSearch || academic.noticeCategory" class="button-secondary min-h-11" type="button" @click="clearFilters">
            {{ $t('notices.clearFilters') }}
          </button>
        </div>
      </div>

      <div class="mb-4 mt-8 flex flex-wrap items-end justify-between gap-3">
        <div>
          <p class="text-xs font-bold uppercase tracking-[.15em] text-slate-500">{{ $t('notices.resultsEyebrow') }}</p>
          <h2 class="mt-1 text-xl font-extrabold text-forest-900">{{ $t('notices.resultsTitle') }}</h2>
        </div>
        <p v-if="results" class="text-sm font-medium text-slate-500">
          {{ $t('notices.resultsCount', { count: filtered.length }) }}
        </p>
      </div>

      <LoadingState v-if="loading && !results" class="mt-6" />
      <div v-else-if="error" class="status-error mt-6" role="alert">
        {{ $t(error) }}
        <button class="ml-3 font-semibold underline" type="button" @click="load()">{{ $t('common.retry') }}</button>
      </div>
      <div v-else-if="!filtered.length" class="rounded-2xl border border-dashed border-slate-300 bg-white px-6 py-12 text-center">
        <span class="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-amber-50 text-amber-700" aria-hidden="true">
          <svg class="h-7 w-7" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
            <path stroke-linecap="round" stroke-linejoin="round" d="M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01" />
          </svg>
        </span>
        <h3 class="mt-4 text-lg font-bold text-forest-900">{{ academic.noticeSearch ? $t('notices.noMatches') : $t('notices.emptyTitle') }}</h3>
        <p class="mx-auto mt-2 max-w-md leading-6 text-slate-600">{{ academic.noticeSearch ? $t('notices.noMatchesText') : $t('notices.empty') }}</p>
        <button v-if="academic.noticeSearch || academic.noticeCategory" class="button-secondary mt-5" type="button" @click="clearFilters">
          {{ $t('notices.clearFilters') }}
        </button>
      </div>
      <div v-else class="grid gap-4 lg:grid-cols-2" :class="{ 'opacity-60': loading }" aria-live="polite">
        <article v-for="notice in filtered" :key="notice.id" class="group relative overflow-hidden rounded-2xl border border-slate-200 bg-white p-5 shadow-card transition hover:-translate-y-0.5 hover:border-amber-300 hover:shadow-lg sm:p-6">
          <div class="absolute inset-y-0 left-0 w-1" :class="categoryStyle(notice.category).split(' ')[0]" aria-hidden="true"></div>
          <div class="flex flex-wrap items-center justify-between gap-3 pl-2">
            <span class="inline-flex items-center gap-2 rounded-full border px-3 py-1 text-xs font-bold" :class="categoryStyle(notice.category)">
              <span class="h-1.5 w-1.5 rounded-full bg-current" aria-hidden="true"></span>{{ categoryLabel(notice.category) }}
            </span>
            <time v-if="formatDate(notice.publishedAt)" class="text-xs font-semibold tracking-wide text-slate-500">{{ formatDate(notice.publishedAt) }}</time>
          </div>
          <h3 class="mt-5 pl-2 text-xl font-bold leading-snug text-forest-900">{{ notice.title }}</h3>
          <p class="mt-3 whitespace-pre-line break-words pl-2 text-sm leading-7 text-slate-600 sm:text-base">{{ notice.body }}</p>
        </article>
      </div>

      <nav v-if="results && results.totalPages > 1" class="mt-8 flex flex-wrap items-center justify-center gap-3" :aria-label="$t('notices.pagination')">
        <button class="button-secondary" type="button" :disabled="academic.page === 0 || loading" @click="academic.page--; load()">{{ $t('common.previous') }}</button>
        <span class="text-sm font-medium text-slate-600">{{ $t('common.page') }} {{ academic.page + 1 }} {{ $t('common.of') }} {{ results.totalPages }}</span>
        <button class="button-secondary" type="button" :disabled="academic.page + 1 >= results.totalPages || loading" @click="academic.page++; load()">{{ $t('common.next') }}</button>
      </nav>
    </section>
  </div>
</template>
