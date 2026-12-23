// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

export const KUMO_CHECKBOX_VARIANTS = {
  variant: {
    default: {
      classes:
        '[&:focus-within>span]:ring-kumo-focus [&:hover>span]:ring-kumo-hairline',
      description: 'Default checkbox appearance',
    },
    error: {
      classes: '[&>span]:ring-kumo-danger',
      description: 'Error state for validation failures',
    },
  },
  appearance: {
    default: {
      classes: '',
      description: 'Standard inline checkbox item',
    },
    card: {
      classes:
        'rounded-lg border border-kumo-hairline bg-kumo-base p-3 hover:not-has-[[data-checked]]:bg-kumo-elevated has-[[data-checked]]:border-kumo-interact has-[[data-checked]]:bg-kumo-tint',
      description:
        'Choice card appearance with border, padding, and highlighted selection state',
    },
  },
} as const;

export const KUMO_CHECKBOX_DEFAULT_VARIANTS = {
  variant: 'default',
  appearance: 'default',
} as const;

export type KumoCheckboxVariant = keyof typeof KUMO_CHECKBOX_VARIANTS.variant;
export type KumoCheckboxAppearance =
  keyof typeof KUMO_CHECKBOX_VARIANTS.appearance;
export type CheckboxVariant = KumoCheckboxVariant;

export type CheckboxCheckedState = boolean | 'indeterminate';

export interface CheckboxGroupContextValue {
  appearance: KumoCheckboxAppearance;
  controlFirst: boolean | undefined;
  orientation: 'horizontal' | 'vertical' | null;
}
