<script lang="ts" setup>
import { VbenBackTop } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenBackTopPage' });

const code = exampleCode(`
import { VbenBackTop } from '@wyh/ui/composed';

<VbenBackTop />
`);
</script>

<template>
  <DemoPage
    title="VbenBackTop"
    description="滚动超过阈值后出现回到顶部按钮。本页故意加长，方便滚下去。"
    import-path="import { VbenBackTop } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="页面滚动"
      :code="code"
    >
      <p class="text-muted-foreground text-sm">
        向下滚动超过 200px 后，右下角会出现按钮。
      </p>
      <div class="text-muted-foreground flex h-[80vh] items-end text-sm">
        已经到底。点右下角回到顶部。
      </div>
    </DemoSection>
    <VbenBackTop />
  </DemoPage>
</template>
