<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerCard (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { PrimitiveProps } from 'reka-ui';
import type { HTMLAttributes } from 'vue';

import { computed, useSlots } from 'vue';

import { Primitive } from 'reka-ui';
import { cn } from 'cn';

import { hasLayerCardSections } from './layer-card-sections';

defineOptions({ name: 'LayerCard' });

const LAYER_CARD_SURFACE_CLASSES =
  'overflow-hidden rounded-lg bg-kumo-base shadow-xs ring ring-kumo-line';
const LAYER_CARD_LAYERED_ROOT_CLASSES =
  'flex w-full flex-col overflow-hidden rounded-lg bg-kumo-elevated text-base ring ring-kumo-hairline';

const props = withDefaults(
  defineProps<
    PrimitiveProps & {
      class?: HTMLAttributes['class'];
    }
  >(),
  {
    as: 'div',
  },
);

const slots = useSlots();

const layered = computed(() => hasLayerCardSections(slots.default?.() ?? []));
</script>

<template>
  <Primitive
    data-slot="layer-card"
    :as="as"
    :as-child="asChild"
    :class="
      cn(
        layered ? LAYER_CARD_LAYERED_ROOT_CLASSES : LAYER_CARD_SURFACE_CLASSES,
        props.class,
      )
    "
  >
    <slot />
  </Primitive>
</template>
