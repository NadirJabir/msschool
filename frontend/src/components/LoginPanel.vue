<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import StatusMessage from './StatusMessage.vue'

const emit = defineEmits<{ close: [] }>()
const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const username = ref('')
const password = ref('')
const error = ref('')
const showPassword = ref(false)

async function submit(): Promise<void> {
  error.value = ''
  if (!username.value.trim() || !password.value) {
    error.value = 'feedback.missingCredentials'
    return
  }
  try {
    await auth.login(username.value.trim(), password.value)
    password.value = ''
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/portal'
    emit('close')
    await router.replace(redirect)
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : 'auth.invalid'
  }
}
</script>

<template>
  <form class="w-full max-w-md space-y-6" @submit.prevent="submit">
    <div>
      <p class="text-xs font-extrabold uppercase tracking-[.16em] text-amber-700">{{ $t('loginPage.formEyebrow') }}</p>
      <h1 class="mt-2 text-2xl font-extrabold tracking-tight text-forest-900 sm:text-3xl">{{ $t('auth.title') }}</h1>
      <p class="mt-3 text-sm leading-6 text-slate-600">{{ $t('loginPage.formIntro') }}</p>
    </div>

    <StatusMessage v-if="error" :error="error.startsWith('feedback.') || error.startsWith('auth.') ? $t(error) : error" />
    <p v-if="route.query.expired" class="status-error" role="alert">{{ $t('common.unauthorized') }}</p>

    <div>
      <label class="label block" for="login-username">{{ $t('auth.username') }}</label>
      <span class="relative mt-1 block">
        <svg class="pointer-events-none absolute left-3 top-1/2 h-5 w-5 -translate-y-1/2 text-slate-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" aria-hidden="true">
          <circle cx="12" cy="8" r="3.5" /><path stroke-linecap="round" stroke-linejoin="round" d="M5 20c.7-3.1 3.2-5 7-5s6.3 1.9 7 5" />
        </svg>
        <input id="login-username" v-model="username" class="field !mt-0 !pl-10" :placeholder="$t('formHints.loginUsername')" autocomplete="username" required maxlength="80">
      </span>
    </div>

    <div>
      <label class="label block" for="login-password">{{ $t('auth.password') }}</label>
      <span class="relative mt-1 block">
        <svg class="pointer-events-none absolute left-3 top-1/2 h-5 w-5 -translate-y-1/2 text-slate-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" aria-hidden="true">
          <rect x="4" y="10" width="16" height="11" rx="2" /><path stroke-linecap="round" d="M8 10V7a4 4 0 0 1 8 0v3" />
        </svg>
        <input id="login-password" v-model="password" class="field !mt-0 !pl-10 !pr-20" :type="showPassword ? 'text' : 'password'" :placeholder="$t('formHints.loginPassword')" autocomplete="current-password" required maxlength="128">
        <button class="absolute inset-y-0 right-2 my-auto rounded-md px-2 text-xs font-bold text-forest-800 transition hover:bg-amber-50" type="button" :aria-label="showPassword ? $t('loginPage.hidePassword') : $t('loginPage.showPassword')" @click="showPassword = !showPassword">
          {{ showPassword ? $t('loginPage.hidePassword') : $t('loginPage.showPassword') }}
        </button>
      </span>
    </div>

    <button class="button-primary w-full gap-2.5 !py-3.5" type="submit" :disabled="auth.loading">
      <svg v-if="auth.loading" class="h-4 w-4 animate-spin" viewBox="0 0 24 24" fill="none" aria-hidden="true">
        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 0 1 8-8v4a4 4 0 0 0-4 4H4Z" />
      </svg>
      {{ auth.loading ? $t('auth.loading') : $t('auth.submit') }}
      <span v-if="!auth.loading" aria-hidden="true">→</span>
    </button>

    <div class="flex items-start gap-3 border-t border-slate-100 pt-5">
      <span class="mt-0.5 text-amber-700" aria-hidden="true">ⓘ</span>
      <p class="text-xs leading-5 text-slate-500">{{ $t('auth.notice') }}</p>
    </div>
    <p class="text-center text-sm text-slate-500">
      {{ $t('loginPage.needHelp') }}
      <RouterLink class="font-bold text-forest-800 underline decoration-amber-400 underline-offset-4 hover:text-amber-800" to="/contact">{{ $t('loginPage.contactSupport') }}</RouterLink>
    </p>
  </form>
</template>
