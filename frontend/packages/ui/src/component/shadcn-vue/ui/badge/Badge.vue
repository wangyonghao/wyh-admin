<script setup lang="ts">
// Adapted from vue-vben-admin @vben-core/shadcn-ui (MIT).
// Copyright (c) 2024-present, Vben.

import type { PrimitiveProps } from 'reka-ui';
import type { HTMLAttributes } from 'vue';

import type { BadgeAppearance, BadgeVariants } from './badge';

import { computed } from 'vue';

import { Primitive } from 'reka-ui';

import { cn } from '../../../../lib/cn';

import { badgeDotClass, badgeVariants } from './badge';

interface Props extends PrimitiveProps {
  appearance?: BadgeAppearance;
  class?: HTMLAttributes['class'];
  variant?: BadgeVariants['variant'];
}

const props = withDefaults(defineProps<Props>(), {
  as: 'span',
  appearance: 'filled',
});

const dotClass = computed(() =>
  props.appearance === 'dot' ? badgeDotClass(props.variant ?? 'default') : null,
);
</script>

<template>
  <Primitive
    :as="as"
    :as-child="asChild"
    :class="
      cn(
        badgeVariants({
          appearance,
          variant: appearance === 'dot' ? null : variant,
        }),
        props.class,
      )
    "
  >
    <slot v-if="asChild"></slot>
    <template v-else>
      <span
        v-if="dotClass"
        aria-hidden="true"
        class="size-1.5 shrink-0 rounded-full"
        :class="dotClass"
      ></span>
      <slot></slot>
    </template>
  </Primitive>
</template>
