// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { ComputedRef, InjectionKey, Ref } from 'vue';

import { inject } from 'vue';

import type { LayerDialogBodySlots } from './types';

export const layerDialogAlertKey: InjectionKey<ComputedRef<boolean>> =
  Symbol('wyh-layer-dialog-alert');
export const layerDialogDismissDisabledKey: InjectionKey<ComputedRef<boolean>> =
  Symbol('wyh-layer-dialog-dismiss-disabled');
export const layerDialogDesktopKey: InjectionKey<Ref<boolean>> = Symbol(
  'wyh-layer-dialog-desktop',
);
export const layerDialogPortalKey: InjectionKey<
  Ref<HTMLElement | string | undefined>
> = Symbol('wyh-layer-dialog-portal');
export const layerDialogBodySlotsKey: InjectionKey<
  ComputedRef<LayerDialogBodySlots>
> = Symbol('wyh-layer-dialog-body-slots');
export const layerDialogCloseKey: InjectionKey<() => void> = Symbol(
  'wyh-layer-dialog-close',
);

export function useLayerDialogAlert() {
  return inject(layerDialogAlertKey, null);
}

export function useLayerDialogDismissDisabled() {
  return inject(layerDialogDismissDisabledKey, null);
}

export function useLayerDialogDesktop() {
  return inject(layerDialogDesktopKey, null);
}

export function useLayerDialogPortal() {
  return inject(layerDialogPortalKey, null);
}

export function useLayerDialogBodySlots() {
  const slots = inject(layerDialogBodySlotsKey, null);
  if (!slots) {
    throw new Error('LayerDialog.Body must be used inside LayerDialog.Content.');
  }
  return slots;
}
