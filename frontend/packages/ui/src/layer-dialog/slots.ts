// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { Comment, Fragment, Text, type VNode, type VNodeTypes } from 'vue';

import {
  LAYER_DIALOG_ACTION_NAME,
  LAYER_DIALOG_ACTIONS_NAME,
  LAYER_DIALOG_BODY_NAME,
  LAYER_DIALOG_DESCRIPTION_NAME,
  LAYER_DIALOG_TITLE_NAME,
} from './types';

function vnodeName(type: VNodeTypes): string | undefined {
  if (typeof type === 'object' && type !== null && 'name' in type) {
    const name = (type as { name?: unknown }).name;
    return typeof name === 'string' ? name : undefined;
  }
  return undefined;
}

export function flattenVNodes(nodes: unknown): VNode[] {
  if (nodes == null || typeof nodes === 'boolean') {
    return [];
  }
  if (Array.isArray(nodes)) {
    return nodes.flatMap((node) => flattenVNodes(node));
  }
  const vnode = nodes as VNode;
  if (vnode.type === Comment) {
    return [];
  }
  if (vnode.type === Text && String(vnode.children ?? '').trim() === '') {
    return [];
  }
  if (vnode.type === Fragment) {
    return flattenVNodes(vnode.children);
  }
  return [vnode];
}

function collectNamed(children: VNode[], name: string) {
  const matches = children.filter((child) => vnodeName(child.type) === name);
  return { element: matches[0] ?? null, count: matches.length };
}

export function collectLayerDialogContentSlots(nodes: unknown, alert: boolean) {
  const children = flattenVNodes(nodes);
  const title = collectNamed(children, LAYER_DIALOG_TITLE_NAME);
  const description = collectNamed(children, LAYER_DIALOG_DESCRIPTION_NAME);
  const body = collectNamed(children, LAYER_DIALOG_BODY_NAME);
  const actions = collectNamed(children, LAYER_DIALOG_ACTIONS_NAME);
  const allowed = new Set([
    LAYER_DIALOG_TITLE_NAME,
    LAYER_DIALOG_DESCRIPTION_NAME,
    LAYER_DIALOG_BODY_NAME,
    LAYER_DIALOG_ACTIONS_NAME,
  ]);
  const hasInvalidChildren = children.some((child) => {
    const name = vnodeName(child.type);
    return !name || !allowed.has(name);
  });

  if (
    hasInvalidChildren ||
    title.count !== 1 ||
    body.count !== 1 ||
    description.count > 1 ||
    actions.count > 1 ||
    (alert && actions.count !== 1)
  ) {
    throw new Error(
      alert
        ? 'LayerDialog.Alert requires exactly one direct LayerDialog.Title, LayerDialog.Body, and LayerDialog.Actions, with an optional direct LayerDialog.Description.'
        : 'LayerDialog.Content requires exactly one direct LayerDialog.Title and LayerDialog.Body, with an optional direct LayerDialog.Description and LayerDialog.Actions.',
    );
  }

  return { title, description, body, actions };
}

export function collectLayerDialogAction(nodes: unknown) {
  const children = flattenVNodes(nodes);
  const actions = children.filter(
    (child) => vnodeName(child.type) === LAYER_DIALOG_ACTION_NAME,
  );
  if (actions.length !== 1 || children.length !== actions.length) {
    throw new Error(
      'LayerDialog.Actions requires exactly one direct LayerDialog.Action.',
    );
  }
  return actions[0]!;
}

export function resolveLayerDialogVariant<T extends string>(
  variants: Record<T, { classes: string }>,
  value: string | undefined,
  fallback: T,
) {
  if (value && value in variants) {
    return variants[value as T];
  }
  if (value && value !== fallback) {
    console.warn(
      `[LayerDialog] Unknown variant "${value}", falling back to "${fallback}".`,
    );
  }
  return variants[fallback];
}
