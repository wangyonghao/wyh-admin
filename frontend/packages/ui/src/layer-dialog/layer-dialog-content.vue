<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { computed, inject, provide, ref, useSlots } from 'vue';

import { cn } from 'cn';
import {
  DialogContent,
  DialogOverlay,
  DialogPortal,
} from 'reka-ui';

import LayerCardRoot from '../layer-card/layer-card.vue';
import {
  layerDialogBodySlotsKey,
  layerDialogCloseKey,
  layerDialogPortalKey,
  useLayerDialogAlert,
  useLayerDialogDesktop,
  useLayerDialogDismissDisabled,
} from './context';
import { RenderVNode } from './render-vnode';
import {
  collectLayerDialogContentSlots,
  resolveLayerDialogVariant,
} from './slots';
import type {
  KumoLayerDialogSize,
  KumoLayerDialogVerticalAlign,
  LayerDialogFocusTarget,
} from './types';
import {
  KUMO_LAYER_DIALOG_DEFAULT_VARIANTS,
  KUMO_LAYER_DIALOG_VARIANTS,
} from './types';

defineOptions({ name: 'LayerDialogContent' });

const props = withDefaults(
  defineProps<{
    closeLabel?: string;
    container?: HTMLElement | string;
    finalFocus?: LayerDialogFocusTarget;
    initialFocus?: LayerDialogFocusTarget;
    size?: KumoLayerDialogSize | (string & {});
    verticalAlign?: KumoLayerDialogVerticalAlign | (string & {});
  }>(),
  {
    closeLabel: 'Close',
    size: KUMO_LAYER_DIALOG_DEFAULT_VARIANTS.size,
    verticalAlign: KUMO_LAYER_DIALOG_DEFAULT_VARIANTS.verticalAlign,
  },
);

const slots = useSlots();
const isAlert = useLayerDialogAlert();
const dismissDisabled = useLayerDialogDismissDisabled();
const isDesktop = useLayerDialogDesktop();
const closeDialog = inject(layerDialogCloseKey, null);
const portalContainer = ref<HTMLElement | string | undefined>(props.container);

provide(layerDialogPortalKey, portalContainer);

const collected = computed(() =>
  collectLayerDialogContentSlots(slots.default?.() ?? [], isAlert?.value ?? false),
);

const bodySlots = computed(() => ({
  title: collected.value.title.element,
  description: collected.value.description.element,
  actions: collected.value.actions.element,
  showCloseButton: collected.value.actions.count === 0,
  closeLabel: props.closeLabel,
}));

provide(layerDialogBodySlotsKey, bodySlots);

const sizeConfig = computed(() =>
  resolveLayerDialogVariant(
    KUMO_LAYER_DIALOG_VARIANTS.size,
    props.size,
    KUMO_LAYER_DIALOG_DEFAULT_VARIANTS.size,
  ),
);
const verticalAlignConfig = computed(() =>
  resolveLayerDialogVariant(
    KUMO_LAYER_DIALOG_VARIANTS.verticalAlign,
    props.verticalAlign,
    KUMO_LAYER_DIALOG_DEFAULT_VARIANTS.verticalAlign,
  ),
);

const swipeOffset = ref(0);
const swiping = ref(false);
let swipeStartY = 0;

function resolveFocusTarget(target: LayerDialogFocusTarget) {
  if (!target || target === true) {
    return null;
  }
  if (target instanceof HTMLElement) {
    return target;
  }
  if (typeof target === 'object' && 'value' in target) {
    return target.value ?? null;
  }
  return null;
}

function onOpenAutoFocus(event: Event) {
  event.preventDefault();
  if (props.initialFocus === false) {
    return;
  }
  const explicit = resolveFocusTarget(props.initialFocus);
  if (explicit) {
    explicit.focus();
    return;
  }
  const popup = event.currentTarget;
  if (popup instanceof HTMLElement) {
    popup.focus();
  }
}

function onCloseAutoFocus(event: Event) {
  const explicit = resolveFocusTarget(props.finalFocus);
  if (!explicit) {
    return;
  }
  event.preventDefault();
  explicit.focus();
}

function blockOutside(event: Event) {
  if (isAlert?.value || dismissDisabled?.value) {
    event.preventDefault();
  }
}

function onEscapeKeyDown(event: KeyboardEvent) {
  if (dismissDisabled?.value) {
    event.preventDefault();
  }
}

function canSwipe() {
  return !isDesktop?.value && !isAlert?.value && !dismissDisabled?.value;
}

function onPointerDown(event: PointerEvent) {
  if (!canSwipe()) {
    return;
  }
  swipeStartY = event.clientY;
  swiping.value = true;
}

function onPointerMove(event: PointerEvent) {
  if (!swiping.value) {
    return;
  }
  swipeOffset.value = Math.max(0, event.clientY - swipeStartY);
}

function onPointerUp() {
  if (!swiping.value) {
    return;
  }
  const shouldClose = swipeOffset.value > 80;
  swiping.value = false;
  swipeOffset.value = 0;
  if (shouldClose) {
    closeDialog?.();
  }
}
</script>

<template>
  <DialogPortal :to="container">
    <DialogOverlay
      data-layer-dialog-backdrop
      class="z-popup bg-kumo-recessed fixed inset-0 opacity-80 transition-opacity duration-[450ms] ease-[cubic-bezier(0.32,0.72,0,1)] data-[state=closed]:opacity-0 data-[state=closed]:duration-[400ms] data-[state=open]:opacity-80 motion-reduce:transition-none sm:duration-200"
    />
    <div
      :class="
        cn(
          'z-popup pointer-events-none fixed inset-0 flex items-end justify-center sm:px-4',
          verticalAlignConfig.classes,
        )
      "
    >
      <DialogContent
        :role="isAlert ? 'alertdialog' : 'dialog'"
        tabindex="-1"
        :class="
          cn(
            'pointer-events-auto fixed inset-x-0 bottom-0 flex max-h-[85dvh] min-h-0 w-full max-w-none transform-gpu overflow-visible outline-none transition-[transform,opacity] duration-[450ms] ease-[cubic-bezier(0.32,0.72,0,1)] data-[state=closed]:translate-y-full motion-reduce:transition-none sm:static sm:max-h-full sm:translate-y-0 sm:duration-200 sm:data-[state=closed]:translate-y-2 sm:data-[state=closed]:opacity-0',
            sizeConfig.classes,
          )
        "
        :style="
          swipeOffset
            ? { transform: `translate3d(0, ${swipeOffset}px, 0)` }
            : undefined
        "
        @open-auto-focus="onOpenAutoFocus"
        @close-auto-focus="onCloseAutoFocus"
        @pointer-down-outside="blockOutside"
        @interact-outside="blockOutside"
        @escape-key-down="onEscapeKeyDown"
        @pointerdown="onPointerDown"
        @pointermove="onPointerMove"
        @pointerup="onPointerUp"
        @pointercancel="onPointerUp"
      >
        <LayerCardRoot
          class="flex max-h-[85dvh] min-h-0 w-full flex-col overflow-hidden rounded-none bg-kumo-elevated p-1.5 shadow-[0_20px_25px_-5px_rgb(0_0_0/0.03),0_8px_10px_-6px_rgb(0_0_0/0.03)] max-sm:border-t max-sm:border-kumo-hairline max-sm:pb-[calc(0.375rem+env(safe-area-inset-bottom,0px))] max-sm:shadow-xs max-sm:ring-0 sm:max-h-full sm:rounded-xl"
        >
          <div
            v-if="!isDesktop && !isAlert"
            aria-hidden="true"
            class="flex shrink-0 justify-center pt-1.5 pb-3"
          >
            <div class="bg-kumo-fill h-1 w-10 rounded-full" />
          </div>
          <div class="flex min-h-0 flex-col overflow-visible">
            <RenderVNode :vnode="collected.body.element" />
            <RenderVNode
              v-if="isDesktop && collected.actions.element"
              :vnode="collected.actions.element"
            />
          </div>
        </LayerCardRoot>
      </DialogContent>
    </div>
  </DialogPortal>
</template>
