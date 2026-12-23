// Adapted from Cloudflare Kumo LayerCard (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import {
  Comment,
  Fragment,
  Text,
  type VNode,
  type VNodeTypes,
} from 'vue';

export const LAYER_CARD_PRIMARY_NAME = 'LayerCardPrimary';
export const LAYER_CARD_SECONDARY_NAME = 'LayerCardSecondary';

function vnodeName(type: VNodeTypes): string | undefined {
  if (typeof type === 'object' && type !== null && 'name' in type) {
    const name = (type as { name?: unknown }).name;
    return typeof name === 'string' ? name : undefined;
  }
  return undefined;
}

function isLayerCardSection(type: VNodeTypes): boolean {
  const name = vnodeName(type);
  return name === LAYER_CARD_PRIMARY_NAME || name === LAYER_CARD_SECONDARY_NAME;
}

function flattenVNodes(nodes: unknown): VNode[] {
  if (nodes == null || typeof nodes === 'boolean') {
    return [];
  }
  if (Array.isArray(nodes)) {
    return nodes.flatMap((node) => flattenVNodes(node));
  }
  return [nodes as VNode];
}

export function hasLayerCardSections(nodes: unknown): boolean {
  return flattenVNodes(nodes).some((vnode) => {
    if (!vnode || vnode.type === Comment || vnode.type === Text) {
      return false;
    }
    if (isLayerCardSection(vnode.type)) {
      return true;
    }
    if (vnode.type === Fragment) {
      return hasLayerCardSections(vnode.children);
    }
    return false;
  });
}
