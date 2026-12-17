import { fileURLToPath, URL } from 'node:url';
import { defineConfig, type Plugin } from 'vite';
import vue from '@vitejs/plugin-vue';

const devStyles = (): Plugin => ({
  name: 'dev-styles',
  apply: 'serve',
  transformIndexHtml: () => [
    'https://cdn.jsdelivr.net/npm/bootstrap@4.6.1/dist/css/bootstrap.min.css',
    'https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.1.2/css/all.min.css',
  ].map((href) => ({
    tag: 'link',
    attrs: { href, rel: 'stylesheet' },
    injectTo: 'head',
  })),
});

export default defineConfig({
  base: './',
  plugins: [vue(), devStyles()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  build: {
    outDir: '../../../../target/classes/META-INF/resources/contact-request-manager',
    emptyOutDir: true,
  },
});
