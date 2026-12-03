<script setup lang="ts">
import { ref } from 'vue'
import StatusMessage from '../components/StatusMessage.vue'

const name = ref('')
const email = ref('')
const message = ref('')
const status = ref('')
const error = ref('')
const emailLink = ref('')
const schoolEmail = import.meta.env.VITE_SCHOOL_CONTACT_EMAIL ?? ''
const mapUrl = 'https://maps.app.goo.gl/4e8FnU8MzCMpdVt28'

function submit(): void {
  error.value = ''
  status.value = ''
  emailLink.value = ''
  if (!name.value.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value) || !message.value.trim()) {
    error.value = 'feedback.contactRequired'
    return
  }
  if (!schoolEmail) {
    status.value = 'contact.unconfigured'
    return
  }
  const subject = encodeURIComponent(`School inquiry from ${name.value.trim()}`)
  const body = encodeURIComponent(`${message.value.trim()}\n\nFrom: ${name.value.trim()}\nEmail: ${email.value.trim()}`)
  emailLink.value = `mailto:${encodeURIComponent(schoolEmail)}?subject=${subject}&body=${body}`
  status.value = 'contact.prepared'
}
</script>

<template>
  <div>
    <section class="public-hero relative overflow-hidden text-white">
      <div class="public-hero-pattern" aria-hidden="true"></div>
      <div class="relative mx-auto flex max-w-7xl flex-col items-start gap-7 px-5 py-14 sm:py-16 lg:flex-row lg:items-end lg:justify-between lg:py-20">
        <div class="relative z-10 max-w-3xl">
          <p class="mb-4 inline-flex items-center gap-2 rounded-full border border-amber-300/25 bg-amber-300/10 px-3 py-1.5 text-xs font-bold tracking-[.16em] text-amber-200">
            <span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>{{ $t('contactPage.eyebrow') }}
          </p>
          <h1 class="text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">{{ $t('contact.title') }}</h1>
          <p class="mt-5 max-w-2xl text-base leading-7 text-slate-200 sm:text-lg sm:leading-8">{{ $t('contactPage.intro') }}</p>
        </div>
        <div class="relative z-10 flex w-full flex-col gap-3 sm:w-auto sm:flex-row">
          <a class="button-primary gap-2" href="#inquiry">{{ $t('contact.send') }} <span aria-hidden="true">↓</span></a>
          <a class="public-hero-secondary gap-2" :href="mapUrl" target="_blank" rel="noopener noreferrer">{{ $t('contactPage.mapAction') }} <span aria-hidden="true">↗</span></a>
        </div>
      </div>
    </section>

    <section class="mx-auto grid max-w-7xl gap-6 px-5 py-10 sm:py-14 lg:grid-cols-[.8fr_1.2fr] lg:gap-8">
      <aside class="space-y-5">
        <div>
          <p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('contactPage.detailsTitle') }}</p>
          <h2 class="section-title mt-2">{{ $t('contact.location') }}</h2>
        </div>

        <article class="card">
          <span class="public-link-icon" aria-hidden="true">01</span>
          <h3 class="mt-4 text-lg font-bold text-forest-900">{{ $t('contactPage.visitTitle') }}</h3>
          <p class="mt-2 leading-7 text-slate-600">{{ $t('contact.location') }}</p>
          <a class="public-text-link mt-4" :href="mapUrl" target="_blank" rel="noopener noreferrer">{{ $t('contactPage.mapAction') }} <span aria-hidden="true">↗</span></a>
        </article>

        <article class="card">
          <span class="public-link-icon" aria-hidden="true">02</span>
          <h3 class="mt-4 text-lg font-bold text-forest-900">{{ $t('contactPage.hoursTitle') }}</h3>
          <p class="mt-2 leading-7 text-slate-600">{{ $t('contact.hoursText') }}</p>
        </article>

        <article class="card">
          <span class="public-link-icon" aria-hidden="true">03</span>
          <h3 class="mt-4 text-lg font-bold text-forest-900">{{ $t('contactPage.emailTitle') }}</h3>
          <a v-if="schoolEmail" class="mt-2 block break-all font-semibold text-forest-800 underline" :href="`mailto:${schoolEmail}`">{{ schoolEmail }}</a>
          <p v-else class="mt-2 text-sm leading-6 text-slate-600">{{ $t('contactPage.emailUnavailable') }}</p>
        </article>
      </aside>

      <form id="inquiry" class="card h-fit scroll-mt-24 space-y-5 sm:p-7" @submit.prevent="submit">
        <div>
          <p class="text-xs font-extrabold uppercase tracking-[.17em] text-amber-700">{{ $t('contactPage.eyebrow') }}</p>
          <h2 class="mt-2 text-2xl font-extrabold tracking-tight text-forest-900">{{ $t('contactPage.formTitle') }}</h2>
          <p class="mt-2 leading-7 text-slate-600">{{ $t('contactPage.formText') }}</p>
        </div>

        <StatusMessage :error="error.startsWith('feedback.') ? $t(error) : error" />
        <p v-if="status" role="status" aria-live="polite" class="rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-sm leading-6 text-amber-900">{{ $t(status) }}</p>
        <a v-if="emailLink" class="button-secondary w-full" :href="emailLink" target="_blank" rel="noopener noreferrer">{{ $t('contact.openEmail') }}</a>

        <div class="grid gap-4 sm:grid-cols-2">
          <label class="label">{{ $t('contact.name') }}<input v-model="name" class="field" :placeholder="$t('formHints.contactName')" autocomplete="name" required maxlength="100"></label>
          <label class="label">{{ $t('contact.email') }}<input v-model="email" class="field" type="email" :placeholder="$t('formHints.contactEmail')" autocomplete="email" required maxlength="254"></label>
        </div>
        <label class="label">{{ $t('contact.message') }}<textarea v-model="message" class="field min-h-40" :placeholder="$t('formHints.contactMessage')" required maxlength="2000"></textarea></label>
        <button class="button-primary w-full sm:w-auto" type="submit">{{ $t('contact.send') }}</button>
        <p class="border-t border-slate-100 pt-4 text-xs leading-5 text-slate-500">{{ $t('contactPage.deliveryNote') }}</p>
      </form>
    </section>
  </div>
</template>
