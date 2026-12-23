<script lang="ts" setup>
import { catalog } from '../catalog';
import NotesDemo from '../sections/notes-demo.vue';

defineOptions({ name: 'OverviewPage' });

const customGroups = catalog.filter((group) => group.title !== '开始');
</script>

<template>
  <div class="flex flex-col gap-6">
    <NotesDemo />
    <section
      v-for="group in customGroups"
      :key="group.title"
      class="border-border bg-card rounded-lg border p-4"
    >
      <h2 class="mb-3 text-sm font-medium">
        {{ group.title }}
      </h2>
      <ul class="grid gap-2 sm:grid-cols-2">
        <li
          v-for="item in group.items"
          :key="item.path"
        >
          <a
            :href="`#${item.path}`"
            class="text-primary text-sm hover:underline"
          >
            {{ item.title }}
          </a>
        </li>
      </ul>
    </section>
  </div>
</template>
