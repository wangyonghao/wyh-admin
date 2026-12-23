<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { DialogTitle } from 'reka-ui';

import { LAYER_DIALOG_TITLE_NAME } from './types';

defineOptions({ name: LAYER_DIALOG_TITLE_NAME });
</script>

<template>
  <DialogTitle
    data-slot="layer-dialog-title"
    class="text-kumo-default text-lg font-medium text-pretty"
  >
    <slot />
  </DialogTitle>
</template>
