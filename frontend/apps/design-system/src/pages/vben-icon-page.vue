<script lang="ts" setup>
import { VbenIcon } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenIconPage' });

const code = exampleCode(`
import { VbenIcon } from '@wyh/ui/composed';

<VbenIcon icon="lucide:house" />
<VbenIcon icon="lucide:settings" />
<VbenIcon icon="lucide:bell" />
`);
</script>

<template>
  <DemoPage
    title="VbenIcon"
    description="按字符串、远程地址或组件渲染图标。字符串走 Iconify。"
    import-path="import { VbenIcon } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="Iconify 名称"
      :code="code"
    >
      <div class="flex items-center gap-4 text-2xl">
        <VbenIcon icon="lucide:house" />
        <VbenIcon icon="lucide:settings" />
        <VbenIcon icon="lucide:bell" />
      </div>
    </DemoSection>
  </DemoPage>
</template>
