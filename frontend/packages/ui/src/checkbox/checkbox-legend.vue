<script lang="ts" setup>
// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { cn } from 'cn';

defineOptions({ name: 'CheckboxLegend' });

defineProps<{
  class?: HTMLAttributes['class'];
}>();
</script>

<template>
  <legend :class="cn('text-base font-medium text-kumo-default', $props.class)">
    <slot />
  </legend>
</template>
