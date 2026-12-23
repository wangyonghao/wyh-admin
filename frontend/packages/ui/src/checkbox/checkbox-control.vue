<script lang="ts" setup>
// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { computed } from 'vue';

import { Check, Minus } from 'lucide-vue-next';
import { CheckboxIndicator, CheckboxRoot } from 'reka-ui';
import { cn } from 'cn';

import type { CheckboxCheckedState, KumoCheckboxVariant } from './types';

defineOptions({
  name: 'CheckboxControl',
  inheritAttrs: false,
});

const props = withDefaults(
  defineProps<{
    ariaLabel?: string;
    ariaLabelledby?: string;
    checked?: CheckboxCheckedState | null;
    class?: HTMLAttributes['class'];
    disabled?: boolean;
    id?: string;
    indeterminate?: boolean;
    labeled?: boolean;
    name?: string;
    required?: boolean;
    value?: string;
    variant?: KumoCheckboxVariant;
  }>(),
  {
    disabled: false,
    indeterminate: false,
    labeled: false,
    variant: 'default',
  },
);

const emit = defineEmits<{
  'update:checked': [value: CheckboxCheckedState];
}>();

const model = computed<CheckboxCheckedState | null | undefined>(() => {
  if (props.indeterminate) {
    return 'indeterminate';
  }
  return props.checked;
});

const isChecked = computed(() => model.value === true);
const isIndeterminate = computed(() => model.value === 'indeterminate');

function onUpdate(value: boolean | 'indeterminate') {
  emit('update:checked', value === 'indeterminate' ? true : value);
}
</script>

<template>
  <CheckboxRoot
    data-kumo-component="Checkbox"
    :id="id"
    :model-value="model"
    :disabled="disabled"
    :name="name"
    :required="required"
    :value="value"
    :aria-label="ariaLabel"
    :aria-labelledby="ariaLabelledby"
    :data-checked="isChecked ? '' : undefined"
    :data-indeterminate="isIndeterminate ? '' : undefined"
    :class="
      cn(
        'relative flex h-4 w-4 shrink-0 items-center justify-center rounded-sm border-0 bg-kumo-base ring after:absolute after:-inset-x-3 after:-inset-y-2 focus:outline-hidden',
        labeled && 'mt-0.5',
        variant === 'error' ? 'ring-kumo-danger' : 'ring-kumo-hairline',
        !disabled &&
          'hover:ring-kumo-hairline focus:ring-2 focus:ring-kumo-focus focus-visible:ring-2 focus-visible:ring-kumo-brand',
        'data-[state=checked]:bg-kumo-contrast data-[state=checked]:ring-kumo-contrast data-[state=indeterminate]:bg-kumo-contrast data-[state=indeterminate]:ring-kumo-contrast',
        disabled && 'cursor-not-allowed opacity-50',
        props.class,
      )
    "
    @update:model-value="onUpdate"
  >
    <CheckboxIndicator
      force-mount
      class="flex items-center justify-center text-kumo-inverse data-[state=unchecked]:invisible"
    >
      <Minus
        v-if="isIndeterminate"
        class="size-3"
        :stroke-width="3"
      />
      <Check
        v-else
        class="size-3"
        :stroke-width="3"
      />
    </CheckboxIndicator>
  </CheckboxRoot>
</template>
