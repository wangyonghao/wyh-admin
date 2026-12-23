<script lang="ts" setup>
// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { computed, onBeforeUpdate, watch } from 'vue';

import { cn } from 'cn';

import { useFlowStateContext } from './context';
import type { NodeData } from './types';
import { structuralKey } from './tree';
import {
  createDescendants,
  provideDescendants,
} from './use-descendants';
import { useOptionalFlowNode } from './use-flow-node';

defineOptions({ name: 'FlowList' });

const descendants = createDescendants();
descendants.beginFrame();
provideDescendants(descendants);

onBeforeUpdate(() => {
  descendants.beginFrame();
});

const { reportDescendants, orientation } = useFlowStateContext();

const nodeProps = computed(
  (): NodeData => ({
    kind: 'list',
    children: descendants.descendants.value.map((d) => d.id),
    disabled: false,
  }),
);

const registration = useOptionalFlowNode(nodeProps);

watch(
  [
    () => structuralKey(descendants.descendants.value),
    () => registration.id,
    () => registration.registered.value,
  ],
  () => {
    reportDescendants(
      registration.registered.value ? registration.id : null,
      descendants.descendants.value,
    );
  },
  { immediate: true },
);
</script>

<template>
  <ul
    :data-flow-id="registration.registered.value ? registration.id : undefined"
    :class="
      cn('ml-0 list-none', orientation === 'vertical' && 'flex flex-col')
    "
  >
    <slot />
  </ul>
</template>
