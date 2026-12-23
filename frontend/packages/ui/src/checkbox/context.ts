// Adapted from Cloudflare Kumo Checkbox (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { InjectionKey } from 'vue';

import type { CheckboxGroupContextValue } from './types';

export const checkboxGroupContextKey: InjectionKey<CheckboxGroupContextValue> =
  Symbol('wyh-checkbox-group');
