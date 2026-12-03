import forms from '@tailwindcss/forms'

/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,ts}'],
  theme: {
    extend: {
      colors: {
        forest: { 50: '#f3f5f8', 100: '#e5e9ef', 200: '#cbd3df', 300: '#aab6c7', 400: '#7d8ba0', 500: '#5a6a80', 600: '#43536a', 700: '#2e3e55', 800: '#213149', 900: '#172638' },
        clay: { 100: '#fff5cc', 600: '#d9a900', 700: '#b88900' },
      },
      fontFamily: { sans: ['Inter', 'ui-sans-serif', 'system-ui', 'sans-serif'] },
      boxShadow: { card: '0 8px 26px -20px rgb(23 38 56 / 24%)' },
    },
  },
  plugins: [forms],
}
