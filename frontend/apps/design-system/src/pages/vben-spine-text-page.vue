<script lang="ts" setup>
import { VbenSpineText } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenSpineTextPage' });

const codes = {
  loop: exampleCode(`
import { VbenSpineText } from '@wyh/ui/composed';

<VbenSpineText class="text-2xl font-semibold">
  Tide Design System
</VbenSpineText>
`),
  once: exampleCode(`
<VbenSpineText
  class="text-xl font-medium"
  :animation-iteration-count="1"
>
  加载完成
</VbenSpineText>
`),
};
</script>

<template>
  <DemoPage
    title="VbenSpineText"
    description="文字高光扫过。默认插槽是要显示的文字。"
    import-path="import { VbenSpineText } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="循环扫光"
      :code="codes.loop"
    >
      <VbenSpineText class="text-2xl font-semibold">
        Tide Design System
      </VbenSpineText>
    </DemoSection>
    <DemoSection
      title="只播放一次"
      :code="codes.once"
    >
      <VbenSpineText
        class="text-xl font-medium"
        :animation-iteration-count="1"
      >
        加载完成
      </VbenSpineText>
    </DemoSection>
  </DemoPage>
</template>
