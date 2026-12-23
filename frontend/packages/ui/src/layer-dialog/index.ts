// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import LayerDialogAction from './layer-dialog-action.vue';
import LayerDialogActionsRoot from './layer-dialog-actions.vue';
import LayerDialogAlert from './layer-dialog-alert.vue';
import LayerDialogBody from './layer-dialog-body.vue';
import LayerDialogContent from './layer-dialog-content.vue';
import LayerDialogDescription from './layer-dialog-description.vue';
import LayerDialogRoot from './layer-dialog.vue';
import LayerDialogSeparator from './layer-dialog-separator.vue';
import LayerDialogTitle from './layer-dialog-title.vue';
import LayerDialogTrigger from './layer-dialog-trigger.vue';

const LayerDialogActions = Object.assign(LayerDialogActionsRoot, {
  Primary: LayerDialogAction,
});

const LayerDialog = Object.assign(LayerDialogRoot, {
  Root: LayerDialogRoot,
  Alert: LayerDialogAlert,
  Trigger: LayerDialogTrigger,
  Content: LayerDialogContent,
  Title: LayerDialogTitle,
  Description: LayerDialogDescription,
  Body: LayerDialogBody,
  Separator: LayerDialogSeparator,
  Action: LayerDialogAction,
  Actions: LayerDialogActions,
});

export {
  LayerDialog,
  LayerDialogAction,
  LayerDialogActions,
  LayerDialogAlert,
  LayerDialogBody,
  LayerDialogContent,
  LayerDialogDescription,
  LayerDialogRoot,
  LayerDialogSeparator,
  LayerDialogTitle,
  LayerDialogTrigger,
};
export type {
  KumoLayerDialogPrimaryVariant,
  KumoLayerDialogSize,
  KumoLayerDialogVerticalAlign,
  LayerDialogActionsHandle,
  LayerDialogActionsRef,
  LayerDialogFocusTarget,
} from './types';
export {
  KUMO_LAYER_DIALOG_DEFAULT_VARIANTS,
  KUMO_LAYER_DIALOG_VARIANTS,
} from './types';
