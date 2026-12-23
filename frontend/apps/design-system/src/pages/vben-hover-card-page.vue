<script lang="ts" setup>
import { VbenAvatar, VbenHoverCard } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenHoverCardPage' });

const code = exampleCode(`
import { VbenHoverCard } from '@wyh/ui/composed';

<VbenHoverCard>
  <template #trigger>
    <span>王一</span>
  </template>
  <p class="text-sm">运营值班。这里只展示资料，不跳转。</p>
</VbenHoverCard>
`);
</script>

<template>
  <DemoPage
    title="VbenHoverCard"
    description="悬停卡片。trigger 插槽放触发内容。"
    import-path="import { VbenHoverCard } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="悬停查看"
      :code="code"
    >
      <VbenHoverCard>
        <template #trigger>
          <span class="inline-flex items-center gap-2 text-sm">
            <VbenAvatar
              alt="王一"
              src=""
              :size="32"
            />
            王一
          </span>
        </template>
        <p class="text-sm">
          运营值班。这里只展示资料，不跳转。
        </p>
      </VbenHoverCard>
    </DemoSection>
  </DemoPage>
</template>
