/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  darkMode: 'class',
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', 'Roboto', 'system-ui', '-apple-system', 'BlinkMacSystemFont', 'Segoe UI', 'sans-serif'],
        display: ['"Roboto Condensed"', 'Inter', 'Roboto', 'sans-serif'],
      },
      colors: {
        obsidian: {
          950: '#07050f',
          900: '#090712',
          850: '#0e0a1c',
          800: '#120e24',
          750: '#17122c',
        },
        aurora: {
          300: '#d8b4fe',
          400: '#c084fc',
          500: '#a855f7',
          600: '#7c3aed',
          700: '#5b2e91',
        },
      },
      boxShadow: {
        'aurora-glow': '0 0 24px -4px rgba(139, 92, 246, 0.55)',
        'glass-card': '0 16px 40px -12px rgba(4, 2, 12, 0.85), inset 0 1px 0 rgba(255, 255, 255, 0.1)',
        'rail-active': '0 8px 24px -6px rgba(91, 46, 145, 0.65), inset 0 1px 0 rgba(255, 255, 255, 0.14)',
      },
    },
  },
  plugins: [],
};
