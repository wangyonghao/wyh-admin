<script lang="ts" setup>
import DemoCode from './demo-code.vue';

defineOptions({ name: 'DemoSection' });

defineProps<{
  code?: string;
  title: string;
}>();
</script>

<template>
  <section class="border-border bg-card flex flex-col gap-3 rounded-lg border p-4">
    <h2 class="text-sm font-medium">
      {{ title }}
    </h2>
    <slot />
    <DemoCode
      v-if="code"
      :code="code"
    />
  </section>
</template>
