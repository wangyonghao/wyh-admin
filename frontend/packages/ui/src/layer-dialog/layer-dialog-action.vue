<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { computed, useSlots } from 'vue';

import { ChevronDown } from 'lucide-vue-next';

import { Button } from '../component/button';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuTrigger,
} from '../component/dropdown-menu';
import { flattenVNodes } from './slots';
import type { KumoLayerDialogPrimaryVariant } from './types';
import { LAYER_DIALOG_ACTION_NAME } from './types';

defineOptions({ name: LAYER_DIALOG_ACTION_NAME, inheritAttrs: false });

const props = withDefaults(
  defineProps<{
    disabled?: boolean;
    loading?: boolean;
    menuLabel?: string;
    variant?: KumoLayerDialogPrimaryVariant;
  }>(),
  {
    disabled: false,
    loading: false,
    menuLabel: 'More actions',
    variant: 'primary',
  },
);

const slots = useSlots();

const buttonVariant = computed(() =>
  props.variant === 'destructive' ? 'destructive' : 'default',
);

const menuNodes = computed(() => flattenVNodes(slots.menu?.() ?? []));
const hasMenu = computed(() => menuNodes.value.length > 0);
const menuDisabled = computed(() => {
  if (!props.disabled) {
    return false;
  }
  return menuNodes.value.every((node) => {
    const disabled = (node.props as { disabled?: unknown } | null)?.disabled;
    return disabled === true || disabled === '';
  });
});
</script>

<template>
  <div
    v-if="hasMenu"
    class="inline-flex"
    role="group"
    :aria-label="menuLabel"
  >
    <Button
      v-bind="$attrs"
      :disabled="disabled"
      :loading="loading"
      :variant="buttonVariant"
      class="rounded-r-none"
    >
      <slot />
    </Button>
    <DropdownMenu>
      <DropdownMenuTrigger as-child>
        <Button
          :aria-label="menuLabel"
          :disabled="menuDisabled"
          :variant="buttonVariant"
          size="icon"
          class="rounded-l-none"
        >
          <ChevronDown class="size-4" />
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent class="z-popup">
        <slot name="menu" />
      </DropdownMenuContent>
    </DropdownMenu>
  </div>
  <Button
    v-else
    v-bind="$attrs"
    :disabled="disabled"
    :loading="loading"
    :variant="buttonVariant"
  >
    <slot />
  </Button>
</template>
