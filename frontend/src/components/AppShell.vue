<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import LanguageSwitcher from './LanguageSwitcher.vue'
import LoginPanel from './LoginPanel.vue'
import { useTheme } from '../composables/useTheme'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const { theme, toggleTheme } = useTheme()
const currentYear = new Date().getFullYear()
const retryingIdentity = ref(false)
const mobilePublicNavOpen = ref(false)
const loginDrawerOpen = ref(false)
function expire(): void {
  auth.logout()
  void router.push({ name: 'login', query: { expired: '1' } })
}
function signOut(): void {
  auth.logout()
  void router.push('/')
}
async function retryIdentity(): Promise<void> {
  retryingIdentity.value = true
  const restored = await auth.loadIdentity(true)
  retryingIdentity.value = false
  if (restored) await router.replace({ name: 'workspace-home' })
}
onMounted(() => window.addEventListener('session-expired', expire))
onUnmounted(() => window.removeEventListener('session-expired', expire))
watch(() => route.fullPath, () => {
  mobilePublicNavOpen.value = false
  loginDrawerOpen.value = false
})
watch(() => auth.authenticated, (authenticated) => {
  if (authenticated) loginDrawerOpen.value = false
})
</script>

<template>
  <div class="min-h-screen flex flex-col">
    <header class="app-topbar sticky top-0 z-50 border-b border-slate-200/80 bg-white/95 backdrop-blur-xl" :class="{ 'workspace-app-topbar': auth.authenticated }">
      <div class="mx-auto flex h-16 items-center justify-between gap-2 px-3 sm:gap-4 sm:px-6 lg:px-8" :class="auth.authenticated ? 'w-full' : 'max-w-[1600px]'">
        <RouterLink :to="auth.authenticated ? '/workspace' : '/'" class="flex min-w-0 flex-1 items-center gap-2.5 no-underline sm:gap-3">
          <img src="/favicon.svg" alt="" aria-hidden="true" class="h-10 w-10 shrink-0 rounded-xl">
          <span class="min-w-0">
            <strong class="block truncate text-[15px] font-bold tracking-tight text-forest-900 sm:text-base">{{ $t('school') }}</strong>
            <small class="hidden text-xs text-slate-500 sm:block">{{ auth.authenticated ? $t('workspace.navigation') : $t('tagline') }}</small>
          </span>
        </RouterLink>
        <nav v-if="!auth.authenticated" class="hidden items-center gap-1 rounded-2xl bg-slate-50 p-1 xl:flex" aria-label="Main navigation">
          <RouterLink class="public-nav-link" to="/" exact-active-class="public-nav-link-active">{{ $t('nav.home') }}</RouterLink>
          <RouterLink class="public-nav-link" to="/about" exact-active-class="public-nav-link-active">{{ $t('nav.about') }}</RouterLink>
          <RouterLink class="public-nav-link" to="/academics" exact-active-class="public-nav-link-active">{{ $t('nav.academics') }}</RouterLink>
          <RouterLink class="public-nav-link" to="/notices" exact-active-class="public-nav-link-active">{{ $t('nav.notices') }}</RouterLink>
          <RouterLink class="public-nav-link" to="/blog" exact-active-class="public-nav-link-active">{{ $t('blog.nav') }}</RouterLink>
          <RouterLink class="public-nav-link" to="/contact" exact-active-class="public-nav-link-active">{{ $t('nav.contact') }}</RouterLink>
        </nav>
        <div class="flex shrink-0 items-center gap-1.5 sm:gap-3">
          <button class="grid h-10 w-10 place-items-center rounded-lg border border-slate-200 bg-white text-slate-700 shadow-sm transition hover:border-amber-300 hover:bg-amber-50 hover:text-amber-800" type="button" :aria-label="$t(theme === 'dark' ? 'theme.switchToLight' : 'theme.switchToDark')" :title="$t(theme === 'dark' ? 'theme.switchToLight' : 'theme.switchToDark')" :aria-pressed="theme === 'dark'" @click="toggleTheme">
            <svg v-if="theme === 'dark'" class="h-5 w-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <circle cx="12" cy="12" r="4" /><path stroke-linecap="round" d="M12 2v2m0 16v2M4.93 4.93l1.42 1.42m11.3 11.3 1.42 1.42M2 12h2m16 0h2M4.93 19.07l1.42-1.42m11.3-11.3 1.42-1.42" />
            </svg>
            <svg v-else class="h-5 w-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" d="M20.5 15.2A8.5 8.5 0 0 1 8.8 3.5 8.5 8.5 0 1 0 20.5 15.2Z" />
            </svg>
          </button>
          <LanguageSwitcher />
          <button v-if="!auth.authenticated" class="button-primary whitespace-nowrap !rounded-xl !px-2.5 !py-2.5 text-sm shadow-sm sm:!px-4" type="button" aria-haspopup="dialog" :aria-expanded="loginDrawerOpen" @click="loginDrawerOpen = true">{{ $t('nav.login') }}</button>
          <template v-else>
            <div class="hidden items-center gap-2.5 border-l border-slate-200 pl-3 sm:flex">
              <span class="grid h-9 w-9 place-items-center rounded-lg bg-amber-100 text-sm font-bold uppercase text-amber-900 ring-1 ring-amber-200">{{ auth.username.charAt(0) }}</span>
              <span class="max-w-36">
                <strong class="block truncate text-xs font-bold text-slate-800">{{ auth.username }}</strong>
                <small class="block text-[11px] text-slate-500">{{ $t('auth.userId') }} {{ auth.userNumber }}</small>
              </span>
            </div>
            <button class="signout-button" type="button" :aria-label="$t('nav.logout')" @click="signOut">
              <svg aria-hidden="true" viewBox="0 0 20 20" fill="none" class="h-4 w-4"><path d="M8 3.5H4.75A1.25 1.25 0 0 0 3.5 4.75v10.5c0 .69.56 1.25 1.25 1.25H8m3.5-3 3.5-3.5-3.5-3.5m3.25 3.5H7.5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>
              <span class="hidden sm:inline">{{ $t('nav.logout') }}</span>
            </button>
          </template>
          <button v-if="!auth.authenticated" class="mobile-menu-button xl:hidden" type="button" :aria-expanded="mobilePublicNavOpen" :aria-label="$t('workspace.navigation')" @click="mobilePublicNavOpen = !mobilePublicNavOpen">
            <span class="sr-only">{{ $t('workspace.navigation') }}</span>
            <svg aria-hidden="true" viewBox="0 0 20 20" fill="none" class="h-5 w-5"><path d="M3 5.5h14M3 10h14M3 14.5h14" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/></svg>
          </button>
        </div>
      </div>
      <nav v-if="!auth.authenticated && mobilePublicNavOpen" class="space-y-1 border-t border-slate-100 bg-white px-4 py-3 xl:hidden" aria-label="Main navigation">
        <RouterLink class="mobile-public-link" to="/" exact-active-class="mobile-public-link-active">{{ $t('nav.home') }}</RouterLink>
        <RouterLink class="mobile-public-link" to="/about" exact-active-class="mobile-public-link-active">{{ $t('nav.about') }}</RouterLink>
        <RouterLink class="mobile-public-link" to="/academics" exact-active-class="mobile-public-link-active">{{ $t('nav.academics') }}</RouterLink>
        <RouterLink class="mobile-public-link" to="/notices" exact-active-class="mobile-public-link-active">{{ $t('nav.notices') }}</RouterLink>
        <RouterLink class="mobile-public-link" to="/blog" exact-active-class="mobile-public-link-active">{{ $t('blog.nav') }}</RouterLink>
        <RouterLink class="mobile-public-link" to="/contact" exact-active-class="mobile-public-link-active">{{ $t('nav.contact') }}</RouterLink>
      </nav>
    </header>
    <Transition name="login-drawer">
      <aside v-if="loginDrawerOpen && !auth.authenticated" class="fixed inset-y-0 right-0 z-[70] flex w-[min(90vw,28rem)] flex-col border-l border-slate-200 bg-white shadow-2xl shadow-slate-950/20" role="dialog" :aria-label="$t('auth.title')" @keydown.esc.stop="loginDrawerOpen = false">
        <div class="flex items-center justify-between gap-4 border-b border-slate-200 bg-[#172638] px-5 py-4 text-white">
          <div class="flex min-w-0 items-center gap-3">
            <img src="/favicon.svg" alt="" aria-hidden="true" class="h-10 w-10 shrink-0 rounded-lg bg-white p-1">
            <div class="min-w-0">
              <p class="truncate text-sm font-bold">{{ $t('school') }}</p>
              <p class="mt-1 text-[10px] font-bold uppercase tracking-[.14em] text-amber-300">{{ $t('loginPage.eyebrow') }}</p>
            </div>
          </div>
          <button class="grid h-10 w-10 shrink-0 place-items-center rounded-lg border border-white/15 bg-white/5 text-xl leading-none text-white transition hover:bg-white/10" type="button" :aria-label="$t('crud.close')" @click="loginDrawerOpen = false">×</button>
        </div>
        <div class="flex flex-1 items-center overflow-y-auto px-6 py-8 sm:px-8">
          <LoginPanel @close="loginDrawerOpen = false" />
        </div>
      </aside>
    </Transition>
    <div v-if="auth.identityError" class="mx-auto mt-4 flex w-[min(100%-2rem,88rem)] flex-wrap items-center justify-between gap-3 rounded-2xl border border-amber-300 bg-amber-50 px-5 py-4 text-sm text-amber-950 shadow-sm" role="alert">
      <p>{{ $t('auth.restoreFailed') }}</p>
      <button class="button-secondary !py-2" type="button" :disabled="retryingIdentity" @click="retryIdentity">
        {{ retryingIdentity ? $t('common.loading') : $t('auth.retryRestore') }}
      </button>
    </div>
    <main class="flex-1"><RouterView /></main>
    <footer v-if="!auth.authenticated" class="mt-auto border-t-4 border-amber-400 bg-slate-950 text-slate-300">
      <div class="mx-auto grid max-w-7xl gap-10 px-5 py-10 sm:py-12" :class="auth.authenticated ? 'md:grid-cols-2' : 'md:grid-cols-[1.2fr_.8fr_1fr]'">
        <div>
          <RouterLink :to="auth.authenticated ? '/workspace' : '/'" class="inline-flex items-center gap-3 no-underline">
            <img src="/favicon.svg" alt="" aria-hidden="true" class="h-12 w-12 rounded-xl bg-white p-1">
            <span>
              <strong class="block text-base font-extrabold tracking-tight text-white">{{ $t('school') }}</strong>
              <span class="mt-1 block text-xs text-slate-400">{{ $t('tagline') }}</span>
            </span>
          </RouterLink>
          <p class="mt-5 max-w-sm text-sm leading-6 text-slate-400">{{ $t('footer.description') }}</p>
        </div>

        <nav v-if="!auth.authenticated" class="flex flex-col items-start gap-3" :aria-label="$t('footer.quickLinks')">
          <h2 class="mb-1 text-sm font-bold uppercase tracking-wider text-white">{{ $t('footer.quickLinks') }}</h2>
          <RouterLink class="text-sm text-slate-300 no-underline transition hover:text-amber-300" to="/about">{{ $t('nav.about') }}</RouterLink>
          <RouterLink class="text-sm text-slate-300 no-underline transition hover:text-amber-300" to="/academics">{{ $t('nav.academics') }}</RouterLink>
          <RouterLink class="text-sm text-slate-300 no-underline transition hover:text-amber-300" to="/notices">{{ $t('nav.notices') }}</RouterLink>
          <RouterLink class="text-sm text-slate-300 no-underline transition hover:text-amber-300" to="/blog">{{ $t('blog.nav') }}</RouterLink>
          <RouterLink class="text-sm text-slate-300 no-underline transition hover:text-amber-300" to="/contact">{{ $t('nav.contact') }}</RouterLink>
        </nav>

        <div class="space-y-4">
          <h2 class="text-sm font-bold uppercase tracking-wider text-white">{{ $t('footer.visitUs') }}</h2>
          <div>
            <p class="text-xs font-semibold uppercase tracking-wide text-slate-500">{{ $t('footer.locationLabel') }}</p>
            <p class="mt-1 text-sm leading-6 text-slate-300">{{ $t('contact.location') }}</p>
          </div>
          <div>
            <p class="text-xs font-semibold uppercase tracking-wide text-slate-500">{{ $t('footer.officeHours') }}</p>
            <p class="mt-1 text-sm leading-6 text-slate-300">{{ $t('contact.hoursText') }}</p>
          </div>
          <div class="flex flex-wrap gap-x-5 gap-y-3 pt-1">
            <a class="text-sm font-semibold text-amber-300 no-underline hover:text-amber-200" href="https://maps.app.goo.gl/4e8FnU8MzCMpdVt28" target="_blank" rel="noopener noreferrer">{{ $t('contactPage.mapAction') }} ↗</a>
            <a class="text-sm font-semibold text-amber-300 no-underline hover:text-amber-200" href="https://web.facebook.com/Mecharasecschool/" target="_blank" rel="noopener noreferrer">{{ $t('footer.facebook') }} ↗</a>
          </div>
        </div>
      </div>
      <div class="border-t border-white/10">
        <div class="mx-auto flex max-w-7xl flex-col gap-2 px-5 py-4 text-xs text-slate-400 sm:flex-row sm:items-center sm:justify-between">
          <span>{{ $t('footer.copyright', { year: currentYear }) }}</span>
          <span>{{ $t('footer.credit') }}</span>
        </div>
      </div>
    </footer>
  </div>
</template>
