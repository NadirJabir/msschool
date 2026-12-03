import { createApp } from 'vue'
import { createPinia } from 'pinia'
import AppShell from './components/AppShell.vue'
import { i18n, setLocale } from './i18n'
import router from './router'
import './style.css'

setLocale(i18n.global.locale.value as 'en' | 'om' | 'am')
const preloadRetryKey = 'mechara-vite-preload-retry'
window.addEventListener('vite:preloadError', (event) => {
  if (sessionStorage.getItem(preloadRetryKey)) return
  event.preventDefault()
  sessionStorage.setItem(preloadRetryKey, '1')
  window.location.reload()
})
router.afterEach(() => sessionStorage.removeItem(preloadRetryKey))
createApp(AppShell).use(createPinia()).use(router).use(i18n).mount('#app')
