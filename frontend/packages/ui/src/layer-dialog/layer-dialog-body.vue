<script lang="ts" setup>
// Adapted from Cloudflare Kumo LayerDialog (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import { ref } from 'vue';

import { cn } from 'cn';
import {
  DialogDescription,
  ScrollAreaRoot,
  ScrollAreaScrollbar,
  ScrollAreaThumb,
  ScrollAreaViewport,
} from 'reka-ui';
import { X } from 'lucide-vue-next';
import { DialogClose } from 'reka-ui';

import { Button } from '../component/button';
import LayerCardPrimary from '../layer-card/layer-card-primary.vue';
import {
  useLayerDialogBodySlots,
  useLayerDialogDesktop,
  useLayerDialogDismissDisabled,
} from './context';
import { RenderVNode } from './render-vnode';
import { LAYER_DIALOG_BODY_NAME } from './types';

defineOptions({ name: LAYER_DIALOG_BODY_NAME });

const SCROLL_THRESHOLD = 8;
const CONDENSE_MIN_OVERFLOW = 16;

const slots = useLayerDialogBodySlots();
const isDesktop = useLayerDialogDesktop();
const dismissDisabled = useLayerDialogDismissDisabled();

const condensed = ref(false);
const descriptionClipRef = ref<HTMLElement | null>(null);

function handleScroll(event: Event) {
  const target = event.currentTarget;
  if (!(target instanceof HTMLElement)) {
    return;
  }
  const { scrollTop, scrollHeight, clientHeight } = target;
  const scrolled = scrollTop > SCROLL_THRESHOLD;

  if (!scrolled) {
    condensed.value = false;
    return;
  }
  if (condensed.value) {
    return;
  }

  const descriptionHeight = descriptionClipRef.value?.offsetHeight ?? 0;
  const overflowAfterCollapse =
    scrollHeight - clientHeight - descriptionHeight;
  if (overflowAfterCollapse > CONDENSE_MIN_OVERFLOW) {
    condensed.value = true;
  }
}
</script>

<template>
  <LayerCardPrimary class="min-h-0 flex-1 gap-0 p-0">
    <div
      class="bg-kumo-base z-10 flex shrink-0 items-start justify-between gap-4 rounded-t-lg px-4 py-4 sm:px-4.5"
    >
      <div class="flex min-w-0 flex-col">
        <RenderVNode :vnode="slots.title" />
        <div
          v-if="slots.description"
          :class="
            cn(
              'grid transition-[grid-template-rows,opacity] duration-200 ease-out motion-reduce:transition-none',
              condensed
                ? 'grid-rows-[0fr] opacity-0'
                : 'grid-rows-[1fr] opacity-100',
            )
          "
          :data-condensed="condensed || undefined"
        >
          <div
            ref="descriptionClipRef"
            class="min-h-0 overflow-hidden"
          >
            <div class="pt-1">
              <RenderVNode :vnode="slots.description" />
            </div>
          </div>
        </div>
      </div>
      <DialogClose
        v-if="slots.showCloseButton"
        as-child
        :disabled="dismissDisabled ?? false"
      >
        <Button
          variant="ghost"
          size="icon"
          :disabled="dismissDisabled ?? false"
          :aria-label="slots.closeLabel"
          :class="isDesktop ? '-mt-1.5 -mr-1.5 rounded-lg' : '-my-2 -mr-2'"
        >
          <X :size="isDesktop ? 15 : 18" />
        </Button>
      </DialogClose>
    </div>

    <ScrollAreaRoot class="relative flex min-h-0 flex-1 flex-col">
      <ScrollAreaViewport
        class="no-scrollbar min-h-0 flex-1 overflow-scroll overscroll-none [scrollbar-width:none] [&::-webkit-scrollbar]:hidden"
        @scroll="handleScroll"
      >
        <div
          :class="
            isDesktop ? 'px-4.5 pt-0.5 pb-4.5' : 'px-4 pt-0.5 pb-4'
          "
        >
          <slot v-if="slots.description" />
          <DialogDescription
            v-else
            as="div"
            class="contents"
          >
            <slot />
          </DialogDescription>
        </div>
      </ScrollAreaViewport>
      <ScrollAreaScrollbar
        orientation="vertical"
        class="my-1.5 mr-0.5 flex w-2 p-px opacity-0 transition-opacity data-[state=visible]:opacity-100"
      >
        <ScrollAreaThumb
          class="bg-kumo-contrast w-full rounded-full opacity-10 transition-opacity hover:opacity-20 active:opacity-30"
        />
      </ScrollAreaScrollbar>
    </ScrollAreaRoot>

    <div
      v-if="!isDesktop && slots.actions"
      class="border-kumo-hairline shrink-0 border-t p-4"
    >
      <RenderVNode :vnode="slots.actions" />
    </div>
  </LayerCardPrimary>
</template>
