<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { DialogDescription } from 'reka-ui';

import { LAYER_DIALOG_DESCRIPTION_NAME } from './types';

defineOptions({ name: LAYER_DIALOG_DESCRIPTION_NAME });
</script>

<template>
  <DialogDescription
    data-slot="layer-dialog-description"
    class="text-kumo-subtle text-sm"
  >
    <slot />
  </DialogDescription>
</template>
