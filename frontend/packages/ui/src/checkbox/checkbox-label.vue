<script lang="ts" setup>
// Adapted from Cloudflare Kumo Label (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { HTMLAttributes } from 'vue';

import { Info } from 'lucide-vue-next';
import { cn } from 'cn';

import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '../component/tooltip';

defineOptions({ name: 'CheckboxLabel' });

withDefaults(
  defineProps<{
    class?: HTMLAttributes['class'];
    optionalLabel?: string;
    showOptional?: boolean;
    tooltip?: string;
    tooltipAriaLabel?: string;
  }>(),
  {
    optionalLabel: '（可选）',
    showOptional: false,
    tooltipAriaLabel: '更多信息',
  },
);
</script>

<template>
  <span :class="cn('inline-flex items-center gap-1', $props.class)">
    <slot />
    <span
      v-if="showOptional"
      class="font-normal text-kumo-subtle"
    >
      {{ optionalLabel }}
    </span>
    <TooltipProvider
      v-if="tooltip"
      :delay-duration="200"
    >
      <Tooltip>
        <TooltipTrigger as-child>
          <button
            type="button"
            class="text-kumo-subtle hover:text-kumo-default inline-flex size-5 items-center justify-center rounded-sm"
            :aria-label="tooltipAriaLabel"
            @click.prevent
          >
            <Info class="size-4" />
          </button>
        </TooltipTrigger>
        <TooltipContent side="top">
          {{ tooltip }}
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  </span>
</template>
