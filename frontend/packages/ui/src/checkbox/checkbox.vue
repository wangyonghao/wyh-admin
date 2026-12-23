<script lang="ts" setup>
// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { computed, ref, useAttrs, useId, useSlots, watchEffect } from 'vue';

import { cn } from 'cn';

import CheckboxControl from './checkbox-control.vue';
import CheckboxLabel from './checkbox-label.vue';
import type {
  CheckboxCheckedState,
  KumoCheckboxVariant,
} from './types';

defineOptions({
  name: 'Checkbox',
  inheritAttrs: false,
});

const props = withDefaults(
  defineProps<{
    checked?: CheckboxCheckedState | null;
    class?: HTMLAttributes['class'];
    controlFirst?: boolean;
    defaultChecked?: boolean;
    disabled?: boolean;
    id?: string;
    indeterminate?: boolean;
    label?: string;
    labelTooltip?: string;
    modelValue?: CheckboxCheckedState | null;
    name?: string;
    required?: boolean;
    variant?: KumoCheckboxVariant;
  }>(),
  {
    // Vue casts an absent Boolean prop to false; keep uncontrolled state distinct.
    checked: undefined,
    controlFirst: true,
    disabled: false,
    indeterminate: false,
    modelValue: undefined,
    required: undefined,
    variant: 'default',
  },
);

const emit = defineEmits<{
  'update:checked': [value: boolean];
  'update:modelValue': [value: CheckboxCheckedState];
}>();

const attrs = useAttrs();
const slots = useSlots();
const autoId = useId();

const local = ref<CheckboxCheckedState>(props.defaultChecked ?? false);
const inner = computed<CheckboxCheckedState | null | undefined>(() => {
  if (props.modelValue !== undefined && props.modelValue !== null) {
    return props.modelValue;
  }
  if (props.checked !== undefined && props.checked !== null) {
    return props.checked;
  }
  return local.value;
});

const resolvedId = computed(() => props.id ?? autoId);
const hasLabel = computed(() => Boolean(props.label) || Boolean(slots.default));
const ariaLabel = computed(() => {
  const value = attrs['aria-label'];
  return typeof value === 'string' ? value : undefined;
});
const ariaLabelledby = computed(() => {
  const value = attrs['aria-labelledby'];
  return typeof value === 'string' ? value : undefined;
});

watchEffect(() => {
  if (import.meta.env.PROD) {
    return;
  }
  if (!hasLabel.value && !ariaLabel.value && !ariaLabelledby.value) {
    console.warn(
      '[Checkbox]: Checkbox must have an accessible name. Provide either:\n' +
        "  - label prop: <Checkbox label='Accept terms' />\n" +
        "  - aria-label: <Checkbox aria-label='Select item' />\n" +
        '  - aria-labelledby for custom label association\n' +
        '  Note: When used inside Checkbox.Group, label is optional',
    );
  }
});

function onUpdate(value: CheckboxCheckedState) {
  if (props.modelValue === undefined && props.checked === undefined) {
    local.value = value;
  }
  emit('update:modelValue', value);
  emit('update:checked', value === true);
}
</script>

<template>
  <CheckboxControl
    v-if="!hasLabel"
    :id="resolvedId"
    :checked="inner"
    :indeterminate="indeterminate"
    :disabled="disabled"
    :name="name"
    :required="required"
    :variant="variant"
    :aria-label="ariaLabel"
    :aria-labelledby="ariaLabelledby"
    :class="props.class"
    @update:checked="onUpdate"
  />
  <div
    v-else
    class="inline-flex"
  >
    <label
      :for="resolvedId"
      :class="
        cn(
          '!m-0 inline-flex !min-h-0 items-start gap-2 !text-base',
          controlFirst ? 'flex-row' : 'flex-row-reverse justify-end',
          disabled ? 'cursor-not-allowed' : 'cursor-pointer',
        )
      "
    >
      <CheckboxControl
        :id="resolvedId"
        labeled
        :checked="inner"
        :indeterminate="indeterminate"
        :disabled="disabled"
        :name="name"
        :required="required"
        :variant="variant"
        :aria-label="ariaLabel"
        :aria-labelledby="ariaLabelledby"
        :class="props.class"
        @update:checked="onUpdate"
      />
      <CheckboxLabel
        :show-optional="required === false"
        :tooltip="labelTooltip"
      >
        <slot>{{ label }}</slot>
      </CheckboxLabel>
    </label>
  </div>
</template>
