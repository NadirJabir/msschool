<script setup lang="ts">
import { computed, ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import ManagementCreateForm from '../components/ManagementCreateForm.vue'
import ManagementConsole from '../components/ManagementConsole.vue'
import type { ManagementResource } from '../api/types'

const props = defineProps<{ resource: ManagementResource }>()
const auth = useAuthStore()
const refreshKey = ref(0)
const labels: Record<ManagementResource, string> = {
  'academic-years': 'academicYear',
  sections: 'sections',
  students: 'students',
  parents: 'parents',
  users: 'users',
  'parent-links': 'parentLinks',
  teachers: 'teachers',
  subjects: 'subjects',
  'teaching-assignments': 'assignments',
  assessments: 'assessments',
  'attendance-records': 'attendanceRecords',
  scores: 'scores',
  notices: 'notices',
  'blog-posts': 'blog',
  'audit-logs': 'audit',
}
const titleKey = computed(() => props.resource === 'blog-posts'
  ? 'blog.management'
  : `crud.resources.${labels[props.resource]}`)
</script>

<template>
  <section class="w-full px-5 py-10 lg:px-8">
    <p class="text-sm font-bold uppercase tracking-widest text-clay-700">{{ $t('workspace.management') }}</p>
    <h1 class="section-title mt-2">{{ $t(titleKey) }}</h1>
    <ManagementCreateForm class="mt-6" :resource="resource" @created="refreshKey++" />
    <ManagementConsole :key="refreshKey" class="mt-6" :super-admin="auth.role === 'SUPER_ADMIN'" :resource="resource" />
  </section>
</template>
