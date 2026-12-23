<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerCard (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { cn } from 'cn';

import { LAYER_CARD_SECONDARY_NAME } from './layer-card-sections';

defineOptions({ name: LAYER_CARD_SECONDARY_NAME });

const props = defineProps<{
  class?: HTMLAttributes['class'];
}>();
</script>

<template>
  <div
    data-slot="layer-card-secondary"
    :class="
      cn(
        '-my-2 flex shrink-0 items-center gap-2 bg-kumo-elevated p-4 text-base font-medium text-kumo-subtle',
        props.class,
      )
    "
  >
    <slot />
  </div>
</template>
