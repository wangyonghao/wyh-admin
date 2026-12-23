<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { computed, useSlots } from 'vue';

import { cn } from 'cn';
import { DialogClose } from 'reka-ui';

import { Button } from '../component/button';
import {
  useLayerDialogAlert,
  useLayerDialogDesktop,
  useLayerDialogDismissDisabled,
} from './context';
import { RenderVNode } from './render-vnode';
import { collectLayerDialogAction } from './slots';
import { LAYER_DIALOG_ACTIONS_NAME } from './types';

defineOptions({ name: LAYER_DIALOG_ACTIONS_NAME });

const props = defineProps<{
  dismissLabel?: string;
}>();

const slots = useSlots();
const isAlert = useLayerDialogAlert();
const isDesktop = useLayerDialogDesktop();
const dismissDisabled = useLayerDialogDismissDisabled();

const action = computed(() => collectLayerDialogAction(slots.default?.() ?? []));
const label = computed(
  () => props.dismissLabel ?? (isAlert?.value ? 'Cancel' : 'Close'),
);
</script>

<template>
  <div
    data-slot="layer-dialog-actions"
    :class="
      cn(
        'flex w-full items-center justify-between gap-2',
        isDesktop && 'shrink-0 pt-1.75',
      )
    "
  >
    <DialogClose
      as-child
      :disabled="dismissDisabled ?? false"
    >
      <Button
        :disabled="dismissDisabled ?? false"
        :variant="isDesktop ? 'ghost' : 'secondary'"
        class="hover:bg-kumo-fill/50"
      >
        {{ label }}
      </Button>
    </DialogClose>
    <RenderVNode :vnode="action" />
  </div>
</template>
