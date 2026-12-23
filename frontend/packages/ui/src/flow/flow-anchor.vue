<script lang="ts" setup>
// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { PrimitiveProps } from 'reka-ui';

import { computed, inject, onBeforeUnmount, onMounted, ref, watch } from 'vue';

import { Primitive } from 'reka-ui';

import { flowNodeAnchorKey, resolveElement } from './context';

defineOptions({ name: 'FlowAnchor' });

const props = withDefaults(
  defineProps<
    PrimitiveProps & {
      type?: 'start' | 'end';
    }
  >(),
  {
    as: 'div',
  },
);

const injected = inject(flowNodeAnchorKey, null);
if (!injected) {
  throw new Error('Flow.Anchor must be used within Flow.Node');
}
const context = injected;

const root = ref<unknown>(null);
const anchorType = computed(() => props.type ?? 'both');

let cleanup: (() => void) | undefined;

function bindAnchor() {
  cleanup?.();
  cleanup = undefined;
  const el = resolveElement(root.value);
  if (!el) return;
  cleanup = context.registerAnchor(anchorType.value, el);
}

onMounted(() => {
  bindAnchor();
});

watch([root, anchorType], () => {
  bindAnchor();
});

onBeforeUnmount(() => {
  cleanup?.();
  context.registerAnchor(anchorType.value, null);
});
</script>

<template>
  <Primitive
    ref="root"
    :as="as"
    :as-child="asChild"
  >
    <slot />
  </Primitive>
</template>
