<script lang="ts" setup>
import { VbenCollapsible } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenCollapsiblePage' });

const code = exampleCode(`
import { VbenCollapsible } from '@wyh/ui/composed';

<VbenCollapsible show-trigger>
  <template #label>
    <span class="text-sm font-medium">筛选条件</span>
  </template>
  <template #collapsibleContent>
    <p class="text-muted-foreground pt-2 text-sm">这里放可收起的内容。</p>
  </template>
</VbenCollapsible>
`);
</script>

<template>
  <DemoPage
    title="VbenCollapsible"
    description="可折叠区块。label 一直可见，collapsibleContent 随开关收起。"
    import-path="import { VbenCollapsible } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="默认展开"
      :code="code"
    >
      <VbenCollapsible show-trigger>
        <template #label>
          <span class="text-sm font-medium">筛选条件</span>
        </template>
        <template #collapsibleContent>
          <p class="text-muted-foreground pt-2 text-sm">
            这里放可收起的内容。演示页不接业务筛选。
          </p>
        </template>
      </VbenCollapsible>
    </DemoSection>
  </DemoPage>
</template>
