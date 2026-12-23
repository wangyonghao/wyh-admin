<script lang="ts" setup>
// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { computed, onBeforeUnmount, onMounted, provide, ref, shallowRef, watch } from 'vue';

import { cn } from 'cn';

import FlowConnectors from './flow-connectors.vue';
import FlowList from './flow-list.vue';
import {
  computeDiagramRect,
  computeEdges,
  computePositions,
  type FlowAlign,
  type FlowOrientation,
  type FlowState,
} from './flow-layout';
import { flowStateKey } from './context';
import { descendantsToTree } from './tree';
import type { DescendantInfo } from './use-descendants';
import type {
  FlowNodeMeasureInput,
  FlowOverflow,
  FlowPadding,
  NodeData,
} from './types';

defineOptions({ name: 'Flow' });

const DEFAULT_PADDING = {
  y: 64,
  x: 16,
};

const MIN_SCROLLBAR_THUMB_SIZE = 10;

const props = withDefaults(
  defineProps<{
    orientation?: FlowOrientation;
    canvas?: boolean;
    align?: FlowAlign;
    padding?: FlowPadding;
    class?: HTMLAttributes['class'];
  }>(),
  {
    orientation: 'horizontal',
    canvas: true,
    align: 'start',
  },
);

const emit = defineEmits<{
  overflowChange: [overflow: FlowOverflow];
}>();

const wrapperRef = ref<HTMLDivElement | null>(null);
const contentRef = ref<HTMLDivElement | null>(null);

const padding = computed(() => ({
  x: props.padding?.x ?? DEFAULT_PADDING.x,
  y: props.padding?.y ?? DEFAULT_PADDING.y,
}));

const panX = ref(0);
const panY = ref(0);
const bounds = ref<{ x: number; y: number } | null>(null);
const dimensions = ref<{
  viewportWidth: number;
  viewportHeight: number;
  contentWidth: number;
  contentHeight: number;
} | null>(null);

const isPanning = ref(false);
const canPan = ref(false);
let lastPointerX = 0;
let lastPointerY = 0;

const nodes = shallowRef<FlowState['nodes']>({});
const rootDescendants = shallowRef<DescendantInfo<NodeData>[]>([]);
const childrenByParent = shallowRef(new Map<string, DescendantInfo<NodeData>[]>());

function reportNode(id: string, next: FlowNodeMeasureInput) {
  const existing = nodes.value[id];
  if (
    existing?.width === next.width &&
    existing?.height === next.height &&
    existing?.disabled === next.disabled &&
    existing?.startAnchorOffset === next.startAnchorOffset &&
    existing?.endAnchorOffset === next.endAnchorOffset
  ) {
    return;
  }
  nodes.value = { ...nodes.value, [id]: next };
}

function removeNode(id: string) {
  if (!(id in nodes.value)) return;
  const next = { ...nodes.value };
  delete next[id];
  nodes.value = next;
}

function reportDescendants(
  id: string | null,
  descendants: DescendantInfo<NodeData>[],
) {
  if (id === null) {
    if (JSON.stringify(rootDescendants.value) === JSON.stringify(descendants)) {
      return;
    }
    rootDescendants.value = descendants;
    return;
  }

  const existing = childrenByParent.value.get(id);
  if (JSON.stringify(existing) === JSON.stringify(descendants)) return;
  const next = new Map(childrenByParent.value);
  next.set(id, descendants);
  childrenByParent.value = next;
}

const tree = computed(() =>
  descendantsToTree(rootDescendants.value, childrenByParent.value),
);

const flowState = computed(
  (): FlowState => ({
    nodes: nodes.value,
    tree: tree.value,
    align: props.align,
    orientation: props.orientation,
  }),
);

const edges = computed(() => computeEdges(flowState.value));
const nodePositions = computed(() => computePositions(flowState.value));
const diagramRect = computed(() =>
  computeDiagramRect(nodePositions.value, flowState.value),
);

const orientation = computed(() => props.orientation);
const nodePositionsRef = shallowRef(nodePositions.value);
const edgesRef = shallowRef(edges.value);

watch(
  nodePositions,
  (value) => {
    nodePositionsRef.value = value;
  },
  { immediate: true },
);

watch(
  edges,
  (value) => {
    edgesRef.value = value;
  },
  { immediate: true },
);

provide(flowStateKey, {
  reportNode,
  removeNode,
  reportDescendants,
  orientation,
  nodePositions: nodePositionsRef,
  edges: edgesRef,
});

function isEventFromNode(target: EventTarget | null): boolean {
  return target instanceof Element && target.closest('[data-node-id]') !== null;
}

function clampPan() {
  if (!bounds.value) return;
  if (panX.value < bounds.value.x) panX.value = bounds.value.x;
  if (panY.value < bounds.value.y) panY.value = bounds.value.y;
  if (panX.value > 0) panX.value = 0;
  if (panY.value > 0) panY.value = 0;
}

function measureBounds() {
  if (!props.canvas) return;
  if (!wrapperRef.value || !contentRef.value) return;

  const wrapper = wrapperRef.value.getBoundingClientRect();
  const content = contentRef.value.getBoundingClientRect();

  const availableWidth = wrapper.width - padding.value.x * 2;
  const availableHeight = wrapper.height - padding.value.y * 2;

  bounds.value = {
    x: Math.min(0, availableWidth - content.width),
    y: Math.min(0, availableHeight - content.height),
  };

  dimensions.value = {
    viewportWidth: availableWidth,
    viewportHeight: availableHeight,
    contentWidth: content.width,
    contentHeight: content.height,
  };

  const isXOverflow = content.width > availableWidth;
  const isYOverflow = content.height > availableHeight;

  canPan.value = isXOverflow || isYOverflow;
  emit('overflowChange', { x: isXOverflow, y: isYOverflow });
  clampPan();
}

let resizeObserver: ResizeObserver | undefined;

function onWheel(event: WheelEvent) {
  if (!bounds.value) return;

  const canScrollX = bounds.value.x < 0;
  const canScrollY = bounds.value.y < 0;
  if (!canScrollX && !canScrollY) return;

  event.preventDefault();

  if (canScrollY) {
    panY.value = Math.max(
      bounds.value.y,
      Math.min(0, panY.value - event.deltaY),
    );
  }

  if (canScrollX) {
    panX.value = Math.max(
      bounds.value.x,
      Math.min(0, panX.value - event.deltaX),
    );
  }
}

function onPointerDown(event: PointerEvent) {
  if (!props.canvas || !canPan.value) return;
  if (isEventFromNode(event.target)) return;
  isPanning.value = true;
  lastPointerX = event.clientX;
  lastPointerY = event.clientY;
  wrapperRef.value?.setPointerCapture(event.pointerId);
  document.body.style.cursor = 'grabbing';
  document.body.style.userSelect = 'none';
}

function onPointerMove(event: PointerEvent) {
  if (!bounds.value || !isPanning.value) return;
  const deltaX = event.clientX - lastPointerX;
  const deltaY = event.clientY - lastPointerY;
  lastPointerX = event.clientX;
  lastPointerY = event.clientY;
  panX.value = Math.max(bounds.value.x, Math.min(0, panX.value + deltaX));
  panY.value = Math.max(bounds.value.y, Math.min(0, panY.value + deltaY));
}

function onPointerUp(event: PointerEvent) {
  if (!isPanning.value) return;
  isPanning.value = false;
  if (wrapperRef.value?.hasPointerCapture(event.pointerId)) {
    wrapperRef.value.releasePointerCapture(event.pointerId);
  }
  document.body.style.cursor = '';
  document.body.style.userSelect = '';
}

onMounted(() => {
  if (!props.canvas) return;
  measureBounds();
  resizeObserver = new ResizeObserver(measureBounds);
  if (wrapperRef.value) resizeObserver.observe(wrapperRef.value);
  if (contentRef.value) resizeObserver.observe(contentRef.value);
  wrapperRef.value?.addEventListener('wheel', onWheel, { passive: false });
});

watch(
  () => [diagramRect.value.width, diagramRect.value.height, padding.value.x, padding.value.y, props.canvas],
  () => {
    measureBounds();
  },
);

onBeforeUnmount(() => {
  resizeObserver?.disconnect();
  wrapperRef.value?.removeEventListener('wheel', onWheel);
  document.body.style.cursor = '';
  document.body.style.userSelect = '';
});

const canScrollX = computed(() => Boolean(bounds.value && bounds.value.x < 0));
const canScrollY = computed(() => Boolean(bounds.value && bounds.value.y < 0));

const scrollThumbWidth = computed(() => {
  const dims = dimensions.value;
  if (!dims || dims.contentWidth <= 0 || dims.viewportWidth <= 0) return 0;
  return Math.max(
    MIN_SCROLLBAR_THUMB_SIZE,
    (dims.viewportWidth / dims.contentWidth) * 100,
  );
});

const scrollThumbHeight = computed(() => {
  const dims = dimensions.value;
  if (!dims || dims.contentHeight <= 0 || dims.viewportHeight <= 0) return 0;
  return Math.max(
    MIN_SCROLLBAR_THUMB_SIZE,
    (dims.viewportHeight / dims.contentHeight) * 100,
  );
});

function thumbOffset(pan: number, bound: number, thumbSize: number) {
  if (bound === 0) return 0;
  return (pan / bound) * (100 - thumbSize);
}

const scrollLeft = computed(
  () => `${thumbOffset(panX.value, bounds.value?.x ?? 0, scrollThumbWidth.value)}%`,
);
const scrollTop = computed(
  () => `${thumbOffset(panY.value, bounds.value?.y ?? 0, scrollThumbHeight.value)}%`,
);

const wrapperStyle = computed(() => ({
  paddingTop: `${padding.value.y}px`,
  paddingBottom: `${padding.value.y}px`,
  paddingLeft: `${padding.value.x}px`,
  paddingRight: `${padding.value.x}px`,
  cursor:
    props.canvas && canPan.value && !isPanning.value ? 'grab' : undefined,
}));

const contentStyle = computed(() => ({
  transform: `translate(${panX.value}px, ${panY.value}px)`,
  width: diagramRect.value.width ? `${diagramRect.value.width}px` : undefined,
  height: diagramRect.value.height ? `${diagramRect.value.height}px` : undefined,
}));
</script>

<template>
  <div
    ref="wrapperRef"
    :class="cn('group isolate relative grow overflow-hidden', props.class)"
    :style="wrapperStyle"
    @pointerdown="onPointerDown"
    @pointermove="onPointerMove"
    @pointerup="onPointerUp"
    @pointercancel="onPointerUp"
  >
    <div
      ref="contentRef"
      data-testid="flow-contents"
      class="relative mx-auto"
      :style="contentStyle"
    >
      <FlowList>
        <slot />
      </FlowList>
      <div class="pointer-events-none absolute inset-0">
        <FlowConnectors
          :edges="edges"
          :node-positions="nodePositions"
          :nodes="flowState.nodes"
          :orientation="orientation"
        />
      </div>
    </div>

    <div
      v-if="canScrollY"
      class="bg-kumo-hairline/50 absolute top-1 right-1 bottom-1 w-1.5 rounded-full opacity-0 group-hover:opacity-100"
    >
      <div
        class="bg-kumo-fill absolute w-full rounded-full"
        :style="{
          height: `${scrollThumbHeight}%`,
          top: scrollTop,
        }"
      />
    </div>

    <div
      v-if="canScrollX"
      class="bg-kumo-hairline/50 absolute right-1 bottom-1 left-1 h-1.5 rounded-full opacity-0 group-hover:opacity-100"
    >
      <div
        class="bg-kumo-fill absolute h-full rounded-full"
        :style="{
          width: `${scrollThumbWidth}%`,
          left: scrollLeft,
        }"
      />
    </div>
  </div>
</template>
