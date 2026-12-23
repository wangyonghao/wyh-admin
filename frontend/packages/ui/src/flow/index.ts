// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import FlowAnchor from './flow-anchor.vue';
import FlowList from './flow-list.vue';
import FlowNode from './flow-node.vue';
import FlowParallel from './flow-parallel.vue';
import FlowRoot from './flow.vue';

const Flow = Object.assign(FlowRoot, {
  Node: FlowNode,
  Parallel: FlowParallel,
  List: FlowList,
  Anchor: FlowAnchor,
});

export { Flow, FlowAnchor, FlowList, FlowNode, FlowParallel, FlowRoot };
export type {
  FlowAlign,
  FlowOrientation,
  FlowOverflow,
  FlowPadding,
  FlowRootProps,
} from './types';
export {
  computeDiagramRect,
  computeEdges,
  computePositions,
} from './flow-layout';
export { createRoundedPath } from './connectors';
