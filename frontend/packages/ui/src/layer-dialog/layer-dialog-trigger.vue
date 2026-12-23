<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { DialogTriggerProps } from 'reka-ui';

import { DialogTrigger } from 'reka-ui';

defineOptions({ name: 'LayerDialogTrigger' });

const props = withDefaults(defineProps<DialogTriggerProps>(), {
  asChild: true,
});
</script>

<template>
  <DialogTrigger
    data-slot="layer-dialog-trigger"
    :as-child="props.asChild"
  >
    <slot />
  </DialogTrigger>
</template>
