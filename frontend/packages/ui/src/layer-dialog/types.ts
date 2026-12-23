// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { Ref, VNode } from 'vue';

export const KUMO_LAYER_DIALOG_VARIANTS = {
  size: {
    sm: {
      classes: 'sm:max-w-md',
      description: 'Compact desktop dialog width (448px)',
    },
    base: {
      classes: 'sm:max-w-xl',
      description: 'Default desktop dialog width (576px)',
    },
    lg: {
      classes: 'sm:max-w-2xl',
      description: 'Large desktop dialog width (672px)',
    },
    xl: {
      classes: 'sm:max-w-3xl',
      description: 'Extra large desktop dialog width (768px)',
    },
  },
  verticalAlign: {
    top: {
      classes: 'sm:items-start sm:pt-16 sm:pb-6',
      description: 'Align the desktop dialog near the top of the viewport',
    },
    center: {
      classes: 'sm:items-center sm:py-6',
      description: 'Center the desktop dialog vertically',
    },
  },
} as const;

export const KUMO_LAYER_DIALOG_DEFAULT_VARIANTS = {
  size: 'base',
  verticalAlign: 'center',
} as const;

export type KumoLayerDialogSize = keyof typeof KUMO_LAYER_DIALOG_VARIANTS.size;
export type KumoLayerDialogVerticalAlign =
  keyof typeof KUMO_LAYER_DIALOG_VARIANTS.verticalAlign;
export type KumoLayerDialogPrimaryVariant = 'primary' | 'destructive';

export interface LayerDialogActionsHandle {
  close: () => void;
}

export type LayerDialogActionsRef =
  | Ref<LayerDialogActionsHandle | null>
  | { current: LayerDialogActionsHandle | null };

export type LayerDialogFocusTarget =
  | boolean
  | HTMLElement
  | Ref<HTMLElement | null | undefined>
  | null
  | undefined;

export interface LayerDialogBodySlots {
  title: VNode | null;
  description: VNode | null;
  actions: VNode | null;
  showCloseButton: boolean;
  closeLabel: string;
}

export const LAYER_DIALOG_TITLE_NAME = 'LayerDialogTitle';
export const LAYER_DIALOG_DESCRIPTION_NAME = 'LayerDialogDescription';
export const LAYER_DIALOG_BODY_NAME = 'LayerDialogBody';
export const LAYER_DIALOG_ACTIONS_NAME = 'LayerDialogActions';
export const LAYER_DIALOG_ACTION_NAME = 'LayerDialogAction';
