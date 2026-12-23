<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { cn } from 'cn';

defineOptions({ name: 'LayerDialogSeparator' });

const props = defineProps<{
  class?: HTMLAttributes['class'];
}>();
</script>

<template>
  <hr
    data-slot="layer-dialog-separator"
    :class="
      cn('-mx-4 my-4 h-px border-0 bg-kumo-hairline sm:-mx-4.5', props.class)
    "
  />
</template>
