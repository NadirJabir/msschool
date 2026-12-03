import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useAcademicStore = defineStore('academic', () => {
  const activeAcademicYear = ref(sessionStorage.getItem('mechara-academic-year') ?? '')
  const grade = ref<number | null>(null)
  const stream = ref<string | null>(null)
  const noticeCategory = ref('')
  const noticeSearch = ref('')
  const page = ref(0)

  function setAcademicYear(id: string): void {
    activeAcademicYear.value = id
    sessionStorage.setItem('mechara-academic-year', id)
  }

  return { activeAcademicYear, grade, stream, noticeCategory, noticeSearch, page, setAcademicYear }
})
