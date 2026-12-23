<script lang="ts" setup>
// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { Edges, FlowOrientation, FlowState, NodePositions } from './flow-layout';

import { computed, useId } from 'vue';

import { buildConnectors, createRoundedPath } from './connectors';

defineOptions({ name: 'FlowConnectors' });

const props = defineProps<{
  edges: Edges;
  nodePositions: NodePositions;
  nodes: FlowState['nodes'];
  orientation: FlowOrientation;
}>();

const markerId = useId();

const connectors = computed(() => {
  const items = buildConnectors(
    props.edges,
    props.nodePositions,
    props.nodes,
    props.orientation,
  );
  return [...items].sort((a, b) => {
    if (a.disabled && !b.disabled) return -1;
    if (!a.disabled && b.disabled) return 1;
    return 0;
  });
});

function pathFor(connector: (typeof connectors.value)[number]) {
  return createRoundedPath(connector, {
    isBottom: connector.isBottom,
    single: connector.single,
    orientation: props.orientation,
  });
}

function pathId(connector: (typeof connectors.value)[number], index: number) {
  return connector.fromId && connector.toId
    ? `${connector.fromId}-${connector.toId}`
    : `path-${index}`;
}
</script>

<template>
  <svg
    width="100%"
    height="100%"
    overflow="visible"
    aria-hidden="true"
    class="text-kumo-placeholder overflow-visible"
  >
    <defs>
      <marker
        :id="markerId"
        markerWidth="8"
        markerHeight="8"
        refX="0"
        refY="4"
        orient="auto"
        markerUnits="userSpaceOnUse"
      >
        <path
          d="M 0,1.5 Q 0,0 1.5,0 Q 3.5,1 5.8,3.2 Q 6.5,4 5.8,4.8 Q 3.5,7 1.5,8 Q 0,8 0,6.5 Z"
          fill="currentColor"
          stroke="none"
        />
      </marker>
    </defs>
    <g
      v-for="(connector, index) in connectors"
      :key="pathId(connector, index)"
      :class="connector.disabled ? 'opacity-40' : undefined"
    >
      <path
        :d="pathFor(connector)"
        fill="none"
        stroke="currentColor"
        stroke-width="2"
        :marker-end="`url(#${markerId})`"
        :data-index="index"
        :data-testid="pathId(connector, index)"
      />
    </g>
  </svg>
</template>
