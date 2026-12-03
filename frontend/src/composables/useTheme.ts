import { ref, watch } from 'vue'

export type ColorTheme = 'light' | 'dark'

const storageKey = 'mechara-theme'
const storedTheme = localStorage.getItem(storageKey)
const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
const theme = ref<ColorTheme>(storedTheme === 'light' || storedTheme === 'dark'
  ? storedTheme
  : prefersDark ? 'dark' : 'light')

watch(theme, (value) => {
  document.documentElement.dataset.theme = value
  document.documentElement.style.colorScheme = value
  document.querySelector('meta[name="theme-color"]')?.setAttribute('content', value === 'dark' ? '#0b1220' : '#172638')
  localStorage.setItem(storageKey, value)
}, { immediate: true })

export function useTheme() {
  function toggleTheme(): void {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
  }

  return { theme, toggleTheme }
}
