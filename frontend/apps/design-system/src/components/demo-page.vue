<script lang="ts" setup>
defineOptions({ name: 'DemoPage' });

defineProps<{
  description: string;
  importPath: string;
  title: string;
}>();
</script>

<template>
  <article class="flex flex-col gap-6">
    <header class="flex flex-col gap-2">
      <h1 class="text-2xl font-semibold">
        {{ title }}
      </h1>
      <p class="text-muted-foreground text-sm leading-6">
        {{ description }}
      </p>
      <pre class="bg-muted overflow-x-auto rounded-md p-3 text-xs"><code>{{ importPath }}</code></pre>
    </header>
    <slot />
  </article>
</template>
