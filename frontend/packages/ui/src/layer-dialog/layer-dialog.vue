<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { computed, provide, ref, watch } from 'vue';

import { useMediaQuery } from '@vueuse/core';
import { DialogRoot } from 'reka-ui';

import {
  layerDialogAlertKey,
  layerDialogCloseKey,
  layerDialogDesktopKey,
  layerDialogDismissDisabledKey,
} from './context';
import type { LayerDialogActionsRef } from './types';

defineOptions({ name: 'LayerDialogRoot' });

const props = withDefaults(
  defineProps<{
    actionsRef?: LayerDialogActionsRef;
    alert?: boolean;
    defaultOpen?: boolean;
    dismissDisabled?: boolean;
    modal?: boolean;
    open?: boolean;
  }>(),
  {
    alert: false,
    defaultOpen: false,
    dismissDisabled: false,
    modal: true,
    // Vue casts an absent Boolean prop to false; keep uncontrolled dialogs distinct.
    open: undefined,
  },
);

const emit = defineEmits<{
  'update:open': [open: boolean];
}>();

const isDesktop = useMediaQuery('(min-width: 640px)');
const alert = computed(() => props.alert);
const dismissDisabled = computed(() => props.dismissDisabled);
const uncontrolledOpen = ref(props.defaultOpen);
const currentOpen = computed(() =>
  props.open === undefined ? uncontrolledOpen.value : props.open,
);

function assignActionsRef(handle: { close: () => void } | null) {
  const target = props.actionsRef;
  if (!target) {
    return;
  }
  if ('current' in target) {
    target.current = handle;
    return;
  }
  target.value = handle;
}

function setOpen(next: boolean, programmatic = false) {
  if (!next && props.dismissDisabled && !programmatic) {
    return;
  }
  if (props.open === undefined) {
    uncontrolledOpen.value = next;
  }
  emit('update:open', next);
}

function close() {
  setOpen(false, true);
}

provide(layerDialogAlertKey, alert);
provide(layerDialogDismissDisabledKey, dismissDisabled);
provide(layerDialogDesktopKey, isDesktop);
provide(layerDialogCloseKey, close);

watch(
  () => props.actionsRef,
  () => assignActionsRef({ close }),
  { immediate: true },
);
</script>

<template>
  <DialogRoot
    data-slot="layer-dialog"
    :open="currentOpen"
    :modal="alert ? true : modal"
    @update:open="setOpen"
  >
    <slot />
  </DialogRoot>
</template>
