// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { cn } from 'cn';

import {
  KUMO_CHECKBOX_DEFAULT_VARIANTS,
  KUMO_CHECKBOX_VARIANTS,
  type KumoCheckboxAppearance,
  type KumoCheckboxVariant,
} from './types';

export function checkboxVariants({
  appearance = KUMO_CHECKBOX_DEFAULT_VARIANTS.appearance,
  variant = KUMO_CHECKBOX_DEFAULT_VARIANTS.variant,
}: {
  appearance?: KumoCheckboxAppearance;
  variant?: KumoCheckboxVariant;
} = {}) {
  return cn(
    KUMO_CHECKBOX_VARIANTS.variant[variant]?.classes ??
      KUMO_CHECKBOX_VARIANTS.variant.default.classes,
    KUMO_CHECKBOX_VARIANTS.appearance[appearance]?.classes ??
      KUMO_CHECKBOX_VARIANTS.appearance.default.classes,
  );
}
