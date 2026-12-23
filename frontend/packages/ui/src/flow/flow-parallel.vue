<script lang="ts" setup>
// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { computed, onBeforeUpdate, watch } from 'vue';

import { useFlowStateContext } from './context';
import type { NodeData } from './types';
import { structuralKey } from './tree';
import {
  createDescendants,
  provideDescendants,
} from './use-descendants';
import { useFlowNode } from './use-flow-node';

defineOptions({ name: 'FlowParallel' });

const props = defineProps<{
  align?: 'end';
}>();

const descendants = createDescendants();
descendants.beginFrame();
provideDescendants(descendants);

onBeforeUpdate(() => {
  descendants.beginFrame();
});

const { reportDescendants } = useFlowStateContext();

const nodeProps = computed(
  (): NodeData => ({
    kind: 'parallel',
    children: descendants.descendants.value.map((d) => d.id),
    align: props.align,
  }),
);

const { id } = useFlowNode(nodeProps);

watch(
  [() => structuralKey(descendants.descendants.value), id],
  () => {
    reportDescendants(id.value, descendants.descendants.value);
  },
  { immediate: true },
);
</script>

<template>
  <div
    class="contents"
    :data-flow-id="id"
  >
    <slot />
  </div>
</template>
