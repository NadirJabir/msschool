<script setup lang="ts">
import LoginPanel from '../components/LoginPanel.vue'
</script>

<template>
  <section class="bg-slate-100 px-4 py-8 sm:px-6 sm:py-12 lg:py-16">
    <div class="mx-auto grid w-full max-w-6xl overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-xl shadow-slate-900/10 lg:min-h-[640px] lg:grid-cols-2">
      <aside class="relative flex flex-col justify-between overflow-hidden bg-[#172638] px-6 py-8 text-white sm:px-10 sm:py-10 lg:px-12 lg:py-12">
        <div class="pointer-events-none absolute -right-24 -top-24 h-72 w-72 rounded-full border border-amber-300/10 shadow-[0_0_0_32px_rgba(244,194,13,0.04),0_0_0_64px_rgba(255,255,255,0.02)]" aria-hidden="true"></div>
        <div class="relative z-10">
          <RouterLink to="/" class="inline-flex items-center gap-3 text-white no-underline">
            <img src="/favicon.svg" alt="" aria-hidden="true" class="h-12 w-12 rounded-xl bg-white p-1">
            <span>
              <span class="block text-xs font-bold uppercase tracking-[.16em] text-amber-300">{{ $t('loginPage.eyebrow') }}</span>
              <strong class="mt-1 block text-base font-bold">{{ $t('school') }}</strong>
            </span>
          </RouterLink>
        </div>

        <div class="relative z-10 my-10 max-w-lg lg:my-0">
          <p class="mb-4 inline-flex items-center gap-2 rounded-full border border-amber-300/20 bg-amber-300/10 px-3 py-1.5 text-xs font-bold tracking-wide text-amber-200">
            <span class="h-1.5 w-1.5 rounded-full bg-amber-400" aria-hidden="true"></span>{{ $t('loginPage.gradeRange') }}
          </p>
          <h2 class="text-3xl font-extrabold leading-tight tracking-tight sm:text-4xl">{{ $t('loginPage.title') }}</h2>
          <p class="mt-5 max-w-md text-base leading-7 text-slate-300">{{ $t('loginPage.description') }}</p>

          <div class="mt-8 rounded-2xl border border-white/10 bg-white/[0.06] p-5 backdrop-blur-sm">
            <p class="text-xs font-bold uppercase tracking-[.14em] text-amber-300">{{ $t('loginPage.pathwayLabel') }}</p>
            <div class="mt-4 flex flex-wrap gap-2">
              <span class="rounded-full border border-white/10 bg-white/5 px-3 py-1.5 text-sm font-semibold text-slate-100">{{ $t('academics.general') }} · 9–10</span>
              <span class="rounded-full border border-white/10 bg-white/5 px-3 py-1.5 text-sm font-semibold text-slate-100">{{ $t('academics.natural') }}</span>
              <span class="rounded-full border border-white/10 bg-white/5 px-3 py-1.5 text-sm font-semibold text-slate-100">{{ $t('academics.social') }}</span>
            </div>
          </div>
        </div>

        <div class="relative z-10 flex items-start gap-3 border-t border-white/10 pt-5">
          <span class="mt-0.5 grid h-8 w-8 shrink-0 place-items-center rounded-lg bg-emerald-400/10 text-emerald-300" aria-hidden="true">
            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <path stroke-linecap="round" stroke-linejoin="round" d="M12 3 5 6v5c0 4.7 3 8.2 7 10 4-1.8 7-5.3 7-10V6l-7-3Z" />
              <path stroke-linecap="round" stroke-linejoin="round" d="m9 12 2 2 4-4" />
            </svg>
          </span>
          <div>
            <p class="text-sm font-semibold text-white">{{ $t('loginPage.securityTitle') }}</p>
            <p class="mt-1 text-xs leading-5 text-slate-400">{{ $t('loginPage.securityText') }}</p>
          </div>
        </div>
      </aside>

      <div class="flex items-center justify-center px-6 py-9 sm:px-10 sm:py-12 lg:px-12">
        <LoginPanel />
      </div>
    </div>
  </section>
</template>
