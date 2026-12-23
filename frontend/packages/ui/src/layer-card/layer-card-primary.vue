<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerCard (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { cn } from 'cn';

import { LAYER_CARD_PRIMARY_NAME } from './layer-card-sections';

defineOptions({ name: LAYER_CARD_PRIMARY_NAME });

const props = defineProps<{
  class?: HTMLAttributes['class'];
}>();
</script>

<template>
  <div
    data-slot="layer-card-primary"
    :class="
      cn(
        'relative flex shrink-0 flex-col gap-2 overflow-hidden rounded-lg bg-kumo-base p-4 pr-3 text-inherit no-underline ring ring-kumo-fill',
        props.class,
      )
    "
  >
    <slot />
  </div>
</template>
