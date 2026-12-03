<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { publicApi } from '../api/publicApi'
import type { BlogPostDetail } from '../api/types'
import LoadingState from '../components/LoadingState.vue'

const route = useRoute()
const { locale } = useI18n()
const post = ref<BlogPostDetail | null>(null)
const loading = ref(true)
const error = ref('')
const slug = computed(() => String(route.params.slug ?? ''))
let requestId = 0

async function load(): Promise<void> {
  const currentRequest = ++requestId
  loading.value = true
  error.value = ''
  post.value = null
  try {
    const result = await publicApi.blogPost(slug.value, locale.value)
    if (currentRequest === requestId) post.value = result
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
watch([slug, locale], () => void load())
</script>

<template>
  <section class="mx-auto max-w-4xl px-5 py-10 sm:py-14">
    <RouterLink class="public-text-link" :to="{ name: 'blog' }">← {{ $t('blog.backToBlog') }}</RouterLink>
    <LoadingState v-if="loading" class="mt-8" />
    <div v-else-if="error" class="status-error mt-8">
      {{ error.startsWith('common.') ? $t(error) : error }}
      <button class="ml-3 font-semibold underline" type="button" @click="load">{{ $t('common.retry') }}</button>
    </div>
    <article v-else-if="post" class="card mt-6 px-5 py-7 sm:px-8 sm:py-9">
      <time class="text-sm font-semibold text-amber-800">{{ publishedDate(post.publishedAt) }}</time>
      <h1 class="mt-3 text-3xl font-extrabold leading-tight tracking-tight text-forest-900 sm:text-4xl">{{ post.title }}</h1>
      <p v-if="post.excerpt" class="mt-5 border-l-4 border-amber-400 pl-4 text-lg leading-7 text-slate-600">{{ post.excerpt }}</p>
      <div class="mt-7 whitespace-pre-line break-words text-base leading-8 text-slate-700">{{ post.body }}</div>
    </article>
    <p v-else class="card mt-8 text-slate-600">{{ $t('blog.notFound') }}</p>
  </section>
</template>
