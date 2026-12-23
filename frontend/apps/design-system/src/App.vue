<script lang="ts" setup>
import { computed, ref } from 'vue';

import { Button } from '@wyh/ui/button';
import { Toaster } from '@wyh/ui/sonner';

import { catalog } from './catalog';
import { pages } from './pages/registry';
import { useHashRoute } from './use-hash-route';

defineOptions({ name: 'DesignSystemApp' });

const dark = ref(false);
const path = useHashRoute();
const current = computed(() => pages[path.value] ?? pages['/']);

function toggleTheme() {
  dark.value = !dark.value;
  document.documentElement.classList.toggle('dark', dark.value);
}
</script>

<template>
  <div class="bg-background text-foreground min-h-full">
    <header class="border-border bg-card sticky top-0 z-20 border-b">
      <div class="flex items-center justify-between gap-4 px-6 py-4">
        <div>
          <p class="text-muted-foreground text-xs tracking-wide uppercase">
            @wyh/ui · @wyh/ui-patterns
          </p>
          <h1 class="text-xl font-semibold">
            Tide Design System
          </h1>
        </div>
        <Button
          type="button"
          variant="outline"
          @click="toggleTheme"
        >
          {{ dark ? '浅色' : '深色' }}
        </Button>
      </div>
    </header>
    <div class="mx-auto flex max-w-6xl flex-col gap-6 px-4 py-6 lg:flex-row lg:items-start">
      <nav class="border-border bg-card w-full shrink-0 rounded-lg border p-3 lg:sticky lg:top-24 lg:w-56">
        <div
          v-for="group in catalog"
          :key="group.title"
          class="mb-4 last:mb-0"
        >
          <p class="text-muted-foreground mb-2 px-2 text-xs font-medium tracking-wide uppercase">
            {{ group.title }}
          </p>
          <ul class="flex flex-col gap-0.5">
            <li
              v-for="item in group.items"
              :key="item.path"
            >
              <a
                :href="`#${item.path}`"
                class="block rounded-md px-2 py-1.5 text-sm"
                :class="
                  path === item.path
                    ? 'bg-accent text-accent-foreground font-medium'
                    : 'text-muted-foreground hover:bg-accent hover:text-accent-foreground'
                "
              >
                {{ item.title }}
              </a>
            </li>
          </ul>
        </div>
      </nav>
      <main class="min-w-0 flex-1">
        <component :is="current" />
      </main>
    </div>
    <Toaster
      :theme="dark ? 'dark' : 'light'"
      position="top-center"
    />
  </div>
</template>
