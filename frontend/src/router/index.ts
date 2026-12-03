import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import type { Role } from '../api/types'
import type { ManagementResource } from '../api/types'
import { hasStoredTokens } from '../api/client'

const adminRoles: Role[] = ['SUPER_ADMIN', 'REGISTRAR']
const superAdminRoles: Role[] = ['SUPER_ADMIN']

function managementRoute(path: string, name: string, resource: ManagementResource, roles = adminRoles): RouteRecordRaw {
  return {
    path,
    name,
    component: () => import('../views/ManagementResourceView.vue'),
    props: { resource },
    meta: { roles },
  }
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: () => import('../views/HomeView.vue'), meta: { guestOnly: true } },
    { path: '/about', name: 'about', component: () => import('../views/AboutView.vue'), meta: { guestOnly: true } },
    { path: '/academics', name: 'academics', component: () => import('../views/AcademicsView.vue'), meta: { guestOnly: true } },
    { path: '/notices', name: 'notices', component: () => import('../views/NoticesView.vue'), meta: { guestOnly: true } },
    { path: '/blog', name: 'blog', component: () => import('../views/BlogView.vue') },
    { path: '/blog/:slug', name: 'blog-post', component: () => import('../views/BlogPostView.vue') },
    { path: '/contact', name: 'contact', component: () => import('../views/ContactView.vue'), meta: { guestOnly: true } },
    { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { guestOnly: true } },
    {
      path: '/workspace',
      component: () => import('../components/WorkspaceLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', name: 'workspace-home', component: () => import('../views/DashboardView.vue') },
        { path: 'student', name: 'student', component: () => import('../views/StudentView.vue'), meta: { roles: ['STUDENT'] as Role[] } },
        { path: 'parent', name: 'parent', component: () => import('../views/StudentView.vue'), meta: { roles: ['PARENT'] as Role[] } },
        { path: 'teacher', name: 'teacher', component: () => import('../views/TeacherView.vue'), meta: { roles: ['TEACHER'] as Role[] } },
        { path: 'students', name: 'student-management', component: () => import('../views/StudentManagementView.vue'), meta: { roles: adminRoles } },
        { path: 'teachers', name: 'teacher-management', component: () => import('../views/TeacherManagementView.vue'), meta: { roles: adminRoles } },
        managementRoute('academic-years', 'academic-year-management', 'academic-years'),
        managementRoute('sections', 'section-management', 'sections'),
        managementRoute('parents', 'parent-management', 'parents'),
        managementRoute('parent-links', 'parent-link-management', 'parent-links'),
        managementRoute('subjects', 'subject-management', 'subjects'),
        managementRoute('assignments', 'assignment-management', 'teaching-assignments'),
        managementRoute('assessments', 'assessment-management', 'assessments'),
        managementRoute('attendance', 'attendance-management', 'attendance-records'),
        managementRoute('scores', 'score-management', 'scores'),
        managementRoute('notices', 'notice-management', 'notices'),
        managementRoute('blog-posts', 'blog-management', 'blog-posts'),
        managementRoute('users', 'user-management', 'users', superAdminRoles),
        managementRoute('audit', 'audit-management', 'audit-logs', superAdminRoles),
        { path: 'create', redirect: { name: 'workspace-home' }, meta: { roles: adminRoles } },
        { path: 'admin', redirect: { name: 'workspace-home' }, meta: { roles: superAdminRoles } },
        { path: 'registrar', redirect: { name: 'workspace-home' }, meta: { roles: ['REGISTRAR'] as Role[] } },
        { path: 'unavailable', name: 'workspace-unavailable', component: () => import('../views/PortalView.vue') },
      ],
    },
    { path: '/portal', redirect: '/workspace' },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

const preloadRetryKey = 'mechara-vite-preload-retry'
router.onError((error, to) => {
  const isChunkLoadFailure = /failed to fetch dynamically imported module|error loading dynamically imported module|importing a module script failed|loading chunk \d+ failed/i.test(error.message)
  if (isChunkLoadFailure && !sessionStorage.getItem(preloadRetryKey)) {
    sessionStorage.setItem(preloadRetryKey, '1')
    window.location.replace(to.fullPath)
  }
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.authenticated) return { name: 'login', query: { redirect: to.fullPath } }
  if (auth.authenticated && !auth.identityLoaded) {
    const restored = await auth.loadIdentity()
    if (!restored) {
      if (hasStoredTokens()) return { name: 'home', query: { sessionRestore: 'failed' } }
      auth.logout()
      return { name: 'login', query: { expired: '1' } }
    }
  }
  if (to.meta.guestOnly && auth.authenticated) return { name: 'workspace-home' }
  const requiredRoles = to.meta.roles as Role[] | undefined
  if (requiredRoles && !auth.hasRole(requiredRoles)) return { name: 'workspace-home', query: { roleRequired: '1' } }
})

export default router
