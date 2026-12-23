// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import CheckboxGroup from './checkbox-group.vue';
import CheckboxItem from './checkbox-item.vue';
import CheckboxLegend from './checkbox-legend.vue';
import CheckboxRoot from './checkbox.vue';

const Checkbox = Object.assign(CheckboxRoot, {
  Group: CheckboxGroup,
  Item: CheckboxItem,
  Legend: CheckboxLegend,
});

export { Checkbox, CheckboxGroup, CheckboxItem, CheckboxLegend, CheckboxRoot };
export type {
  CheckboxCheckedState,
  CheckboxVariant,
  KumoCheckboxAppearance,
  KumoCheckboxVariant,
} from './types';
export {
  KUMO_CHECKBOX_DEFAULT_VARIANTS,
  KUMO_CHECKBOX_VARIANTS,
} from './types';
export { checkboxVariants } from './variants';
