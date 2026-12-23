// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { ComputedRef, InjectionKey, ShallowRef } from 'vue';

import { inject } from 'vue';

import type { Edges, FlowOrientation, NodePositions } from './flow-layout';
import type { DescendantInfo } from './use-descendants';
import type { FlowNodeMeasureInput, NodeData } from './types';

export type FlowStateContextValue = {
  reportNode: (id: string, props: FlowNodeMeasureInput) => void;
  removeNode: (id: string) => void;
  reportDescendants: (
    id: string | null,
    descendants: DescendantInfo<NodeData>[],
  ) => void;
  orientation: ComputedRef<FlowOrientation>;
  nodePositions: ShallowRef<NodePositions>;
  edges: ShallowRef<Edges>;
};

export const flowStateKey: InjectionKey<FlowStateContextValue> =
  Symbol('wyh-flow-state');

export function useFlowStateContext(): FlowStateContextValue {
  const context = inject(flowStateKey, null);
  if (!context) {
    throw new Error('Flow subcomponents must be used within Flow');
  }
  return context;
}

export type FlowNodeAnchorContextValue = {
  registerAnchor: (
    type: 'start' | 'end' | 'both',
    el: HTMLElement | null,
  ) => (() => void) | undefined;
};

export const flowNodeAnchorKey: InjectionKey<FlowNodeAnchorContextValue> =
  Symbol('wyh-flow-node-anchor');

export function resolveElement(
  value: unknown,
): HTMLElement | null {
  if (!value) return null;
  if (value instanceof HTMLElement) return value;
  if (typeof value === 'object' && '$el' in value) {
    const el = (value as { $el?: unknown }).$el;
    return el instanceof HTMLElement ? el : null;
  }
  return null;
}
