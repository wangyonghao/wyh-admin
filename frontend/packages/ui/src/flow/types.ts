// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { FlowAlign, FlowOrientation } from './flow-layout';

export type { FlowAlign, FlowOrientation, FlowState, TreeNode } from './flow-layout';

export type NodeData =
  | { kind: 'node'; disabled?: boolean }
  | { kind: 'parallel'; disabled?: boolean; children: string[]; align?: 'end' }
  | { kind: 'list'; disabled?: boolean; children: string[] };

export type FlowNodeMeasureInput = {
  width: number;
  height: number;
  disabled?: boolean;
  startAnchorOffset?: number;
  endAnchorOffset?: number;
};

export type FlowOverflow = { x: boolean; y: boolean };

export type FlowPadding = { x?: number; y?: number };

export type FlowRootProps = {
  orientation?: FlowOrientation;
  canvas?: boolean;
  align?: FlowAlign;
  padding?: FlowPadding;
  class?: string;
};

export type AnchorType = 'start' | 'end' | 'both';
