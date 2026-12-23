import { onMounted, onUnmounted, ref } from 'vue';

import { catalogPaths } from './catalog';

function readHashPath(): string {
  const raw = window.location.hash.replace(/^#/, '');
  const path = raw.startsWith('/') ? raw : '/';
  return catalogPaths.has(path) ? path : '/';
}

export function useHashRoute() {
  const path = ref(readHashPath());

  function sync() {
    path.value = readHashPath();
  }

  onMounted(() => {
    if (!window.location.hash) {
      window.location.hash = '#/';
    }
    sync();
    window.addEventListener('hashchange', sync);
  });

  onUnmounted(() => {
    window.removeEventListener('hashchange', sync);
  });

  return path;
}
