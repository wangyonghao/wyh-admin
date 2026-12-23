<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import LayerDialogRoot from './layer-dialog.vue';
import type { LayerDialogActionsRef } from './types';

defineOptions({ name: 'LayerDialogAlert', inheritAttrs: false });

withDefaults(
  defineProps<{
    actionsRef?: LayerDialogActionsRef;
    defaultOpen?: boolean;
    dismissDisabled?: boolean;
    modal?: boolean;
    open?: boolean;
  }>(),
  {
    // Vue casts an absent Boolean prop to false; keep uncontrolled dialogs distinct.
    open: undefined,
  },
);

defineEmits<{
  'update:open': [open: boolean];
}>();
</script>

<template>
  <LayerDialogRoot
    alert
    :actions-ref="actionsRef"
    :default-open="defaultOpen"
    :dismiss-disabled="dismissDisabled"
    :modal="modal"
    :open="open"
    @update:open="$emit('update:open', $event)"
  >
    <slot />
  </LayerDialogRoot>
</template>
