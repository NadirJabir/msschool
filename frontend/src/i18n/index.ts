import { createI18n } from 'vue-i18n'
import en from './en.json'
import om from './om.json'
import am from './am.json'

export type Locale = 'en' | 'om' | 'am'
export const supportedLocales: Locale[] = ['en', 'om', 'am']
const savedLocale = localStorage.getItem('mechara-locale')
const envLocale = import.meta.env.VITE_DEFAULT_LOCALE
const initialLocale: Locale = supportedLocales.includes(savedLocale as Locale)
  ? savedLocale as Locale
  : supportedLocales.includes(envLocale as Locale) ? envLocale as Locale : 'en'

export const i18n = createI18n({
  legacy: false,
  locale: initialLocale,
  fallbackLocale: 'en',
  messages: { en, om, am },
})

export function setLocale(locale: Locale): void {
  i18n.global.locale.value = locale
  localStorage.setItem('mechara-locale', locale)
  document.documentElement.lang = locale
}
