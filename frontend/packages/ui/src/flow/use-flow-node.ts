// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { MaybeRefOrGetter } from 'vue';

import {
  computed,
  onBeforeUnmount,
  onBeforeUpdate,
  onMounted,
  toValue,
  useId,
} from 'vue';

import type { NodeData } from './types';
import {
  useDescendantsContext,
  useOptionalDescendantsContext,
} from './use-descendants';

export function useFlowNode(
  props: MaybeRefOrGetter<NodeData>,
  customId?: MaybeRefOrGetter<string | undefined>,
) {
  const context = useDescendantsContext();
  const generatedId = useId();
  const id = computed(() => toValue(customId) || generatedId);

  context.claimRenderOrder(id.value);

  let unregister: (() => void) | undefined;

  onMounted(() => {
    const renderOrder = context.claimRenderOrder(id.value);
    unregister = context.register(id.value, renderOrder, toValue(props));
  });

  onBeforeUpdate(() => {
    const renderOrder = context.claimRenderOrder(id.value);
    context.update(id.value, renderOrder, toValue(props));
  });

  onBeforeUnmount(() => {
    unregister?.();
  });

  const index = computed(() =>
    context.descendants.value.findIndex((descendant) => descendant.id === id.value),
  );

  return { id, index };
}

export function useOptionalFlowNode(props: MaybeRefOrGetter<NodeData>) {
  const parentContext = useOptionalDescendantsContext();
  const id = useId();

  if (parentContext) {
    parentContext.claimRenderOrder(id);
  }

  let unregister: (() => void) | undefined;

  onMounted(() => {
    if (!parentContext) return;
    const renderOrder = parentContext.claimRenderOrder(id);
    unregister = parentContext.register(id, renderOrder, toValue(props));
  });

  onBeforeUpdate(() => {
    if (!parentContext) return;
    const renderOrder = parentContext.claimRenderOrder(id);
    parentContext.update(id, renderOrder, toValue(props));
  });

  onBeforeUnmount(() => {
    unregister?.();
  });

  const index = computed(() => {
    if (!parentContext) return -1;
    return parentContext.descendants.value.findIndex((d) => d.id === id);
  });

  return {
    id,
    index,
    registered: computed(() => parentContext !== null),
  };
}
