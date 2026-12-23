<script lang="ts" setup>
// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { computed, inject } from 'vue';

import { cn } from 'cn';

import CheckboxControl from './checkbox-control.vue';
import { checkboxGroupContextKey } from './context';
import type {
  CheckboxCheckedState,
  KumoCheckboxAppearance,
  KumoCheckboxVariant,
} from './types';

defineOptions({ name: 'CheckboxItem' });

const props = withDefaults(
  defineProps<{
    appearance?: KumoCheckboxAppearance;
    checked?: CheckboxCheckedState | null;
    class?: HTMLAttributes['class'];
    description?: string;
    disabled?: boolean;
    indeterminate?: boolean;
    label: string;
    modelValue?: CheckboxCheckedState | null;
    name?: string;
    value?: string;
    variant?: KumoCheckboxVariant;
  }>(),
  {
    disabled: false,
    indeterminate: false,
    variant: 'default',
  },
);

const emit = defineEmits<{
  'update:checked': [value: boolean];
  'update:modelValue': [value: CheckboxCheckedState];
}>();

const group = inject(checkboxGroupContextKey, {
  appearance: 'default',
  controlFirst: undefined,
  orientation: null,
});

const appearance = computed(() => props.appearance ?? group.appearance);
const isCard = computed(() => appearance.value === 'card');
const controlFirst = computed(() => group.controlFirst ?? !isCard.value);
const isJoined = computed(
  () =>
    isCard.value &&
    group.appearance === 'card' &&
    group.orientation !== null,
);

const inner = computed(() => {
  if (props.modelValue !== undefined) {
    return props.modelValue;
  }
  return props.checked;
});

function onUpdate(value: CheckboxCheckedState) {
  emit('update:modelValue', value);
  emit('update:checked', value === true);
}
</script>

<template>
  <label
    v-if="isCard"
    data-kumo-component="Checkbox"
    data-kumo-part="item-label"
    :class="
      cn(
        'group relative m-0 flex items-start gap-3 bg-kumo-base p-3 has-[[data-checked]]:bg-kumo-tint',
        isJoined
          ? 'border-kumo-line bg-clip-padding border-b last:border-b-0'
          : 'rounded-lg border border-kumo-hairline has-[[data-checked]]:border-kumo-interact',
        isJoined &&
          group.orientation === 'horizontal' &&
          'odd:border-r [&:last-child:nth-child(odd)]:border-r-0 [&:nth-last-child(2):nth-child(odd)]:border-b-0',
        controlFirst && 'flex-row-reverse',
        variant === 'error' &&
          cn(
            'has-[[data-checked]]:bg-kumo-base',
            !isJoined &&
              'border-kumo-danger has-[[data-checked]]:border-kumo-danger',
          ),
        disabled
          ? 'cursor-not-allowed opacity-50'
          : cn(
              'cursor-pointer has-[[data-disabled]]:cursor-not-allowed has-[[data-disabled]]:opacity-50',
              variant !== 'error' &&
                'hover:not-has-[[data-disabled]]:not-has-[[data-checked]]:bg-kumo-elevated',
            ),
        props.class,
      )
    "
  >
    <div class="flex min-w-0 flex-1 flex-col gap-0.5">
      <span class="text-base font-medium text-kumo-default">
        {{ label }}
      </span>
      <span
        v-if="description"
        class="text-sm leading-snug text-pretty text-kumo-subtle"
      >
        {{ description }}
      </span>
    </div>
    <CheckboxControl
      data-kumo-part="item"
      labeled
      :checked="inner"
      :indeterminate="indeterminate"
      :disabled="disabled"
      :name="name"
      :value="value"
      :variant="variant"
      :class="
        cn(
          'relative mt-0.5',
          variant === 'error' ? 'ring-kumo-danger' : 'ring-kumo-line',
          !disabled && variant !== 'error' && 'group-hover:ring-kumo-hairline',
        )
      "
      @update:checked="onUpdate"
    />
  </label>
  <label
    v-else
    data-kumo-component="Checkbox"
    data-kumo-part="item-label"
    :class="
      cn(
        'relative m-0 inline-flex items-start gap-2',
        !controlFirst && 'flex-row-reverse justify-end',
        disabled ? 'cursor-not-allowed opacity-50' : 'cursor-pointer',
        props.class,
      )
    "
  >
    <CheckboxControl
      data-kumo-part="item"
      labeled
      :checked="inner"
      :indeterminate="indeterminate"
      :disabled="disabled"
      :name="name"
      :value="value"
      :variant="variant"
      @update:checked="onUpdate"
    />
    <span class="text-base text-kumo-default">{{ label }}</span>
  </label>
</template>
