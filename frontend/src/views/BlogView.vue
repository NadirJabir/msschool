<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { publicApi } from '../api/publicApi'
import type { BlogPostSummary, Page } from '../api/types'
import LoadingState from '../components/LoadingState.vue'

const { locale } = useI18n()
const results = ref<Page<BlogPostSummary> | null>(null)
const pageIndex = ref(0)
const loading = ref(false)
const error = ref('')
let requestId = 0

async function load(page = 0): Promise<void> {
  const currentRequest = ++requestId
  pageIndex.value = page
  loading.value = true
  error.value = ''
  try {
    const response = await publicApi.blogPosts({ page, size: 8, lang: locale.value })
    if (currentRequest === requestId) results.value = response
  } catch (reason) {
    if (currentRequest === requestId) error.value = reason instanceof Error ? reason.message : 'common.error'
  } finally {
    if (currentRequest === requestId) loading.value = false
  }
}

function publishedDate(value: string): string {
  return new Date(value).toLocaleDateString(locale.value, { year: 'numeric', month: 'long', day: 'numeric' })
}

onMounted(() => void load())
watch(locale, () => void load(0))
</script>

<template>
  <div>
    <section class="public-hero relative overflow-hidden text-white">
      <div class="public-hero-pattern" aria-hidden="true"></div>
      <div class="relative mx-auto max-w-7xl px-5 py-14 sm:py-16 lg:py-20">
        <p class="mb-4 inline-flex items-center gap-2 rounded-full border border-amber-300/25 bg-amber-300/10 px-3 py-1.5 text-xs font-bold tracking-[.16em] text-amber-200">
          <span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>{{ $t('blog.eyebrow') }}
        </p>
        <h1 class="max-w-3xl text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">{{ $t('blog.title') }}</h1>
        <p class="mt-5 max-w-2xl text-base leading-7 text-slate-200 sm:text-lg sm:leading-8">{{ $t('blog.intro') }}</p>
      </div>
    </section>

    <section class="mx-auto max-w-7xl px-5 py-10 sm:py-14">
      <LoadingState v-if="loading && !results" />
      <div v-else-if="error" class="status-error">
        {{ error.startsWith('common.') ? $t(error) : error }}
        <button class="ml-3 font-semibold underline" type="button" @click="load(pageIndex)">{{ $t('common.retry') }}</button>
      </div>
      <div v-else-if="!results?.content.length" class="card text-center">
        <h2 class="text-xl font-bold text-forest-900">{{ $t('blog.emptyTitle') }}</h2>
        <p class="mt-2 text-slate-600">{{ $t('blog.emptyText') }}</p>
      </div>
      <template v-else>
        <div class="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
          <article v-for="post in results.content" :key="post.id" class="public-pathway-card flex flex-col">
            <p class="text-xs font-bold uppercase tracking-[.14em] text-amber-800">{{ publishedDate(post.publishedAt) }}</p>
            <h2 class="mt-3 text-xl font-bold leading-snug text-forest-900">{{ post.title }}</h2>
            <p class="mt-3 flex-1 whitespace-pre-line break-words leading-7 text-slate-600">{{ post.excerpt }}</p>
            <RouterLink class="public-text-link mt-5" :to="{ name: 'blog-post', params: { slug: post.slug } }">
              {{ $t('blog.readArticle') }} <span aria-hidden="true">→</span>
            </RouterLink>
          </article>
        </div>
        <nav v-if="results.totalPages > 1" class="mt-8 flex flex-wrap items-center justify-center gap-3" :aria-label="$t('blog.pagination')">
          <button class="button-secondary" type="button" :disabled="pageIndex === 0 || loading" @click="load(pageIndex - 1)">{{ $t('common.previous') }}</button>
          <span class="text-sm text-slate-600">{{ $t('common.page') }} {{ pageIndex + 1 }} {{ $t('common.of') }} {{ results.totalPages }}</span>
          <button class="button-secondary" type="button" :disabled="pageIndex + 1 >= results.totalPages || loading" @click="load(pageIndex + 1)">{{ $t('common.next') }}</button>
        </nav>
      </template>
    </section>
  </div>
</template>
