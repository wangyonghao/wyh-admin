// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { InjectionKey, ShallowRef } from 'vue';

import { inject, provide, shallowRef } from 'vue';

import type { NodeData } from './types';

export type DescendantInfo<T = NodeData> = {
  id: string;
  props: T;
  renderOrder: number;
};

export type DescendantsContext<T = NodeData> = {
  descendants: ShallowRef<DescendantInfo<T>[]>;
  register: (id: string, renderOrder: number, props: T) => () => void;
  update: (id: string, renderOrder: number, props: T) => void;
  claimRenderOrder: (id: string) => number;
  beginFrame: () => void;
};

export const descendantsKey: InjectionKey<DescendantsContext> =
  Symbol('wyh-flow-descendants');

function sameDescendants(
  left: DescendantInfo[],
  right: DescendantInfo[],
): boolean {
  return JSON.stringify(left) === JSON.stringify(right);
}

export function createDescendants(): DescendantsContext {
  const registered = new Map<string, DescendantInfo>();
  const descendants = shallowRef<DescendantInfo[]>([]);
  let renderOrderCounter = 0;
  const renderOrderMap = new Map<string, number>();

  function publish() {
    const sorted = Array.from(registered.values()).sort(
      (a, b) => a.renderOrder - b.renderOrder,
    );
    if (sameDescendants(descendants.value, sorted)) return;
    descendants.value = sorted;
  }

  function beginFrame() {
    renderOrderCounter = 0;
    renderOrderMap.clear();
  }

  function claimRenderOrder(id: string): number {
    if (!renderOrderMap.has(id)) {
      renderOrderMap.set(id, renderOrderCounter++);
    }
    return renderOrderMap.get(id) as number;
  }

  function register(id: string, renderOrder: number, props: NodeData) {
    registered.set(id, { id, props, renderOrder });
    publish();
    return () => {
      registered.delete(id);
      renderOrderMap.delete(id);
      publish();
    };
  }

  function update(id: string, renderOrder: number, props: NodeData) {
    if (!registered.has(id)) return;
    registered.set(id, { id, props, renderOrder });
    publish();
  }

  return {
    descendants,
    register,
    update,
    claimRenderOrder,
    beginFrame,
  };
}

export function provideDescendants(context: DescendantsContext) {
  provide(descendantsKey, context);
}

export function useDescendantsContext(): DescendantsContext {
  const context = inject(descendantsKey, null);
  if (!context) {
    throw new Error('Flow descendants must be used within Flow.List or Flow.Parallel');
  }
  return context;
}

export function useOptionalDescendantsContext(): DescendantsContext | null {
  return inject(descendantsKey, null);
}
