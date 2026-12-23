<script lang="ts" setup>
// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { computed, provide, reactive } from 'vue';

import { CheckboxGroupRoot } from 'reka-ui';
import { cn } from 'cn';

import CheckboxLegend from './checkbox-legend.vue';
import { checkboxGroupContextKey } from './context';
import type { KumoCheckboxAppearance } from './types';

defineOptions({ name: 'CheckboxGroup' });

const props = withDefaults(
  defineProps<{
    appearance?: KumoCheckboxAppearance;
    class?: HTMLAttributes['class'];
    controlFirst?: boolean;
    defaultValue?: string[];
    description?: string;
    disabled?: boolean;
    error?: string;
    legend?: string;
    modelValue?: string[];
    orientation?: 'horizontal' | 'vertical';
    value?: string[];
  }>(),
  {
    appearance: 'default',
    // Vue casts an absent Boolean prop to false; items fall back to appearance defaults.
    controlFirst: undefined,
    disabled: false,
    orientation: 'vertical',
  },
);

const emit = defineEmits<{
  'update:modelValue': [value: string[]];
  'update:value': [value: string[]];
}>();

const current = computed(() => props.modelValue ?? props.value);

provide(
  checkboxGroupContextKey,
  reactive({
    get appearance() {
      return props.appearance;
    },
    get controlFirst() {
      return props.controlFirst;
    },
    get orientation() {
      return props.orientation;
    },
  }),
);

function onUpdate(value: string[]) {
  emit('update:modelValue', value);
  emit('update:value', value);
}
</script>

<template>
  <CheckboxGroupRoot
    :model-value="current"
    :default-value="defaultValue"
    :disabled="disabled"
    :orientation="orientation"
    @update:model-value="onUpdate"
  >
    <fieldset
      :class="
        cn(
          'flex flex-col p-0',
          appearance === 'card' ? 'gap-2' : 'gap-4',
          props.class,
        )
      "
    >
      <CheckboxLegend v-if="legend">
        {{ legend }}
      </CheckboxLegend>
      <slot name="legend" />
      <div
        data-kumo-component="Checkbox"
        data-kumo-part="items"
        :class="
          cn(
            orientation === 'vertical'
              ? appearance === 'card'
                ? 'ring-kumo-line flex flex-col overflow-hidden rounded-lg ring'
                : 'flex flex-col gap-2'
              : appearance === 'card'
                ? 'ring-kumo-line bg-kumo-base grid grid-cols-2 overflow-hidden rounded-lg ring'
                : 'flex flex-row flex-wrap gap-2',
          )
        "
      >
        <slot />
      </div>
      <p
        v-if="error"
        class="text-sm text-kumo-danger"
      >
        {{ error }}
      </p>
      <p
        v-else-if="description"
        class="text-sm leading-snug text-pretty text-kumo-subtle"
      >
        {{ description }}
      </p>
    </fieldset>
  </CheckboxGroupRoot>
</template>
