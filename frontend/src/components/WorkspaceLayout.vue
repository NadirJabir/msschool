<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'

interface WorkspaceLink {
  to: string
  label: string
}

interface WorkspaceGroup {
  label: string
  links: WorkspaceLink[]
}

const auth = useAuthStore()
const route = useRoute()
const mobileOpen = ref(false)
const dashboardLink: WorkspaceLink = { to: '/workspace', label: 'workspace.dashboard' }
const groups = computed<WorkspaceGroup[]>(() => {
  if (auth.role === 'SUPER_ADMIN' || auth.role === 'REGISTRAR') {
    const groups: WorkspaceGroup[] = [
      { label: 'workspace.groups.overview', links: [dashboardLink] },
      {
        label: 'workspace.groups.people',
        links: [
          { to: '/workspace/students', label: 'crud.resources.students' },
          { to: '/workspace/teachers', label: 'crud.resources.teachers' },
          { to: '/workspace/parents', label: 'crud.resources.parents' },
          { to: '/workspace/parent-links', label: 'crud.resources.parentLinks' },
        ],
      },
      {
        label: 'workspace.groups.academics',
        links: [
          { to: '/workspace/academic-years', label: 'crud.resources.academicYear' },
          { to: '/workspace/sections', label: 'crud.resources.sections' },
          { to: '/workspace/subjects', label: 'crud.resources.subjects' },
          { to: '/workspace/assignments', label: 'crud.resources.assignments' },
        ],
      },
      {
        label: 'workspace.groups.operations',
        links: [
          { to: '/workspace/assessments', label: 'crud.resources.assessments' },
          { to: '/workspace/attendance', label: 'crud.resources.attendanceRecords' },
          { to: '/workspace/scores', label: 'crud.resources.scores' },
          { to: '/workspace/notices', label: 'crud.resources.notices' },
          { to: '/workspace/blog-posts', label: 'blog.management' },
        ],
      },
    ]
    if (auth.role === 'SUPER_ADMIN') {
      groups.push({
        label: 'workspace.groups.administration',
        links: [
          { to: '/workspace/users', label: 'crud.resources.users' },
          { to: '/workspace/audit', label: 'crud.resources.audit' },
        ],
      })
    }
    return groups
  }
  if (auth.role === 'TEACHER') {
    return [
      { label: 'workspace.groups.overview', links: [dashboardLink] },
      { label: 'workspace.groups.academics', links: [{ to: '/workspace/teacher', label: 'portal.teacher' }] },
    ]
  }
  if (auth.role === 'STUDENT') {
    return [
      { label: 'workspace.groups.overview', links: [dashboardLink] },
      { label: 'workspace.groups.academics', links: [{ to: '/workspace/student', label: 'portal.report' }] },
    ]
  }
  if (auth.role === 'PARENT') {
    return [
      { label: 'workspace.groups.overview', links: [dashboardLink] },
      { label: 'workspace.groups.academics', links: [{ to: '/workspace/parent', label: 'portal.report' }] },
    ]
  }
  return [{ label: 'workspace.groups.overview', links: [dashboardLink] }]
})

watch(() => route.fullPath, () => { mobileOpen.value = false })
</script>

<template>
  <div class="flex min-h-[calc(100vh-8.5rem)] w-full flex-1">
    <aside class="workspace-sidebar sticky top-16 hidden h-[calc(100vh-4rem)] w-[284px] shrink-0 flex-col overflow-y-auto px-4 py-6 lg:flex">
      <div class="mb-7 rounded-lg border border-white/10 bg-white/[0.04] px-3 py-4">
        <p class="text-[11px] font-bold uppercase tracking-[0.18em] text-slate-400">{{ $t('workspace.navigation') }}</p>
        <p class="mt-2 text-sm font-semibold text-white">{{ $t('school') }}</p>
        <span class="workspace-role-badge mt-3">
          {{ auth.role ? $t(`portal.${auth.role === 'SUPER_ADMIN' ? 'admin' : auth.role.toLowerCase()}`) : $t('workspace.dashboard') }}
        </span>
      </div>
      <nav class="space-y-6" :aria-label="$t('workspace.navigation')">
        <section v-for="group in groups" :key="group.label">
          <h2 class="mb-2 px-3 text-[10px] font-bold uppercase tracking-[0.16em] text-slate-500">{{ $t(group.label) }}</h2>
          <div class="space-y-1">
            <RouterLink
              v-for="link in group.links"
              :key="link.to"
              :to="link.to"
              class="workspace-nav-link group"
              exact-active-class="workspace-nav-link-active"
            >
              <span class="workspace-nav-indicator" aria-hidden="true"></span>
              <span>{{ $t(link.label) }}</span>
            </RouterLink>
          </div>
        </section>
      </nav>
      <div class="mt-auto px-3 pt-8 text-[11px] leading-5 text-slate-500">{{ $t('workspace.sidebarNote') }}</div>
    </aside>

    <div class="min-w-0 flex-1">
      <div class="relative border-b border-slate-200/80 bg-white px-4 py-3 lg:hidden">
        <button class="flex w-full items-center justify-between rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-left text-sm font-semibold text-forest-900" type="button" :aria-expanded="mobileOpen" @click="mobileOpen = !mobileOpen">
          <span>{{ $t('workspace.navigation') }}</span>
          <span class="text-lg leading-none">{{ mobileOpen ? '−' : '+' }}</span>
        </button>
        <nav v-if="mobileOpen" class="absolute inset-x-3 top-full z-30 mt-2 max-h-[70vh] overflow-y-auto rounded-2xl border border-slate-200 bg-white p-3 shadow-xl" :aria-label="$t('workspace.navigation')">
          <section v-for="group in groups" :key="group.label" class="mb-4 last:mb-0">
            <h2 class="px-3 py-2 text-[10px] font-bold uppercase tracking-[0.16em] text-slate-400">{{ $t(group.label) }}</h2>
            <RouterLink
              v-for="link in group.links"
              :key="link.to"
              :to="link.to"
              class="block rounded-lg px-3 py-2.5 text-sm font-medium text-slate-600 transition hover:bg-amber-50 hover:text-forest-900"
              exact-active-class="!bg-amber-400 !font-bold !text-slate-950"
            >{{ $t(link.label) }}</RouterLink>
          </section>
        </nav>
      </div>
      <RouterView />
    </div>
  </div>
</template>
