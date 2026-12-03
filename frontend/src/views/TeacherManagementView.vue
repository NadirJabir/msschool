<script setup lang="ts">
import { ref } from 'vue'
import { registrarApi } from '../api/registrarApi'
import { useAuthStore } from '../stores/auth'
import ManagementConsole from '../components/ManagementConsole.vue'
import StatusMessage from '../components/StatusMessage.vue'

const auth = useAuthStore()
const busy = ref(false)
const error = ref('')
const saved = ref(false)
const teacher = ref({ username: '', initialPassword: '', employeeNumber: '', firstName: '', lastName: '' })

async function createTeacher(): Promise<void> {
  error.value = ''
  saved.value = false
  if (teacher.value.initialPassword.length < 12) {
    error.value = 'feedback.passwordLength'
    return
  }
  busy.value = true
  try {
    await registrarApi.createTeacher(teacher.value)
    saved.value = true
    teacher.value = { username: '', initialPassword: '', employeeNumber: '', firstName: '', lastName: '' }
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : 'common.error'
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <section class="w-full px-5 py-10 lg:px-8">
    <p class="text-sm font-bold uppercase tracking-widest text-clay-700">{{ $t('workspace.management') }}</p>
    <h1 class="section-title mt-2">{{ $t('crud.resources.teachers') }}</h1>
    <p class="mt-3 text-slate-600">{{ $t('workspace.teachersDescription') }}</p>
    <form class="card mt-6 space-y-4" @submit.prevent="createTeacher">
      <h2 class="text-lg font-bold text-forest-900">{{ $t('portal.teacher') }}</h2>
      <StatusMessage :error="error.startsWith('feedback.') || error.startsWith('common.') ? $t(error) : error" :success="saved ? $t('common.success') : ''" />
      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <label class="label">{{ $t('portal.username') }}<input v-model="teacher.username" class="field" :placeholder="$t('formHints.username')" autocomplete="username" maxlength="80" required></label>
        <label class="label">{{ $t('portal.password') }}<input v-model="teacher.initialPassword" class="field" type="password" :placeholder="$t('formHints.initialPassword')" minlength="12" maxlength="72" autocomplete="new-password" required></label>
        <label class="label">{{ $t('portal.employeeNumber') }}<input v-model="teacher.employeeNumber" class="field" :placeholder="$t('formHints.employeeNumber')" maxlength="40" required></label>
        <label class="label">{{ $t('portal.firstName') }}<input v-model="teacher.firstName" class="field" :placeholder="$t('formHints.firstName')" autocomplete="given-name" maxlength="100" required></label>
        <label class="label">{{ $t('portal.lastName') }}<input v-model="teacher.lastName" class="field" :placeholder="$t('formHints.lastName')" autocomplete="family-name" maxlength="100" required></label>
      </div>
      <button class="button-primary" :disabled="busy">{{ busy ? $t('common.saving') : $t('portal.teacher') }}</button>
    </form>
    <ManagementConsole class="mt-6" :super-admin="auth.role === 'SUPER_ADMIN'" resource="teachers" />
  </section>
</template>
