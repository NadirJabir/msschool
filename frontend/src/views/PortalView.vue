<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import StatusMessage from '../components/StatusMessage.vue'

const auth = useAuthStore()
const router = useRouter()
const hasRoleRequired = () => Boolean(router.currentRoute.value.query.roleRequired)
</script>

<template>
  <section class="w-full px-5 py-14">
    <h1 class="section-title">{{ $t('portal.workspace') }}</h1>
    <article class="card mt-8">
      <p class="font-semibold text-forest-900">{{ auth.username }}</p>
      <StatusMessage v-if="hasRoleRequired()" :error="$t('portal.roleDenied')" />
      <p class="mt-3 leading-7 text-slate-600">{{ $t('portal.workspaceUnavailable') }}</p>
      <button class="button-secondary mt-4" type="button" @click="auth.logout(); router.replace('/')">{{ $t('nav.logout') }}</button>
    </article>
  </section>
</template>
