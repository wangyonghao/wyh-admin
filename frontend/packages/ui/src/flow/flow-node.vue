<script lang="ts" setup>
// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { PrimitiveProps } from 'reka-ui';
import type { HTMLAttributes } from 'vue';

import { computed, onBeforeUnmount, onMounted, provide, ref, watch } from 'vue';

import { Primitive } from 'reka-ui';
import { cn } from 'cn';

import {
  flowNodeAnchorKey,
  resolveElement,
  useFlowStateContext,
} from './context';
import type { AnchorType, NodeData } from './types';
import { useFlowNode } from './use-flow-node';

defineOptions({ name: 'FlowNode' });

const props = withDefaults(
  defineProps<
    PrimitiveProps & {
      id?: string;
      disabled?: boolean;
      class?: HTMLAttributes['class'];
    }
  >(),
  {
    as: 'li',
    disabled: false,
  },
);

const nodeProps = computed(
  (): NodeData => ({
    kind: 'node',
    disabled: props.disabled,
  }),
);

const { id, index } = useFlowNode(nodeProps, () => props.id);
const { reportNode, removeNode, nodePositions } = useFlowStateContext();

const root = ref<unknown>(null);
const startAnchorOffset = ref<number | undefined>();
const endAnchorOffset = ref<number | undefined>();

function reportSize() {
  const el = resolveElement(root.value);
  if (!el) return;
  const { width, height } = el.getBoundingClientRect();
  reportNode(id.value, {
    width,
    height,
    disabled: props.disabled,
    startAnchorOffset: startAnchorOffset.value,
    endAnchorOffset: endAnchorOffset.value,
  });
}

let resizeObserver: ResizeObserver | undefined;

onMounted(() => {
  const el = resolveElement(root.value);
  if (!el) return;
  resizeObserver = new ResizeObserver(reportSize);
  resizeObserver.observe(el);
  reportSize();
});

watch(
  () => [props.disabled, id.value] as const,
  () => {
    reportSize();
  },
);

onBeforeUnmount(() => {
  resizeObserver?.disconnect();
  removeNode(id.value);
});

function registerAnchor(type: AnchorType, el: HTMLElement | null) {
  const writeOffsets = (offset: number | undefined) => {
    if (type === 'start' || type === 'both') startAnchorOffset.value = offset;
    if (type === 'end' || type === 'both') endAnchorOffset.value = offset;
  };

  if (!el) {
    writeOffsets(undefined);
    reportSize();
    return;
  }

  const measure = () => {
    const nodeEl = resolveElement(root.value);
    if (!nodeEl) return;
    const anchorRect = el.getBoundingClientRect();
    const nodeRect = nodeEl.getBoundingClientRect();
    const marginTop = Number.parseFloat(getComputedStyle(nodeEl).marginTop) || 0;
    writeOffsets(
      anchorRect.top - nodeRect.top + marginTop + anchorRect.height / 2,
    );
    reportSize();
  };

  measure();
  const observer = new ResizeObserver(measure);
  observer.observe(el);
  return () => observer.disconnect();
}

provide(flowNodeAnchorKey, { registerAnchor });

const position = computed(() => nodePositions.value[id.value]);

const positionStyle = computed(() => {
  if (position.value) {
    return {
      position: 'absolute' as const,
      top: `${position.value.y}px`,
      left: `${position.value.x}px`,
    };
  }
  return {
    position: 'absolute' as const,
    opacity: 0,
  };
});
</script>

<template>
  <Primitive
    ref="root"
    :as="as"
    :as-child="asChild"
    :data-node-index="index"
    :data-node-id="id"
    :data-testid="id"
    :aria-hidden="position ? undefined : true"
    :class="
      asChild
        ? props.class
        : cn(
            'bg-kumo-base text-kumo-default ring-kumo-line absolute cursor-default rounded-md px-3 py-2 text-sm shadow-sm ring-1',
            disabled && 'opacity-50',
            props.class,
          )
    "
    :style="{
      ...positionStyle,
      cursor: 'default',
    }"
  >
    <slot />
  </Primitive>
</template>
