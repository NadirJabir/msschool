<script setup lang="ts">
import { setLocale, type Locale } from '../i18n'
import { i18n } from '../i18n'

const labels: Record<Locale, string> = { en: 'English', om: 'Afaan Oromoo', am: 'አማርኛ' }
function change(event: Event): void {
  setLocale((event.target as HTMLSelectElement).value as Locale)
}
</script>

<template>
  <label class="sr-only" for="language">{{ $t('nav.language') }}</label>
  <select id="language" class="language-select max-w-[84px] sm:max-w-none" :value="i18n.global.locale.value" @change="change">
    <option v-for="(label, code) in labels" :key="code" :value="code">{{ label }}</option>
  </select>
</template>
