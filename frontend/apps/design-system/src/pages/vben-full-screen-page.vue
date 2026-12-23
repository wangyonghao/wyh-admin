<script lang="ts" setup>
import { VbenFullScreen } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenFullScreenPage' });

const code = exampleCode(`
import { VbenFullScreen } from '@wyh/ui/composed';

<VbenFullScreen />
`);
</script>

<template>
  <DemoPage
    title="VbenFullScreen"
    description="切换浏览器全屏。演示页只放按钮，不改布局壳。"
    import-path="import { VbenFullScreen } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="切换全屏"
      :code="code"
    >
      <VbenFullScreen />
    </DemoSection>
  </DemoPage>
</template>
