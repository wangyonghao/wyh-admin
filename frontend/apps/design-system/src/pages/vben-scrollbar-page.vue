<script lang="ts" setup>
import { VbenScrollbar } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenScrollbarPage' });

const rows = Array.from({ length: 16 }, (_, index) => `第 ${index + 1} 行`);

const code = exampleCode(`
import { VbenScrollbar } from '@wyh/ui/composed';

<VbenScrollbar class="h-40" shadow>
  <ul>
    <li v-for="row in rows" :key="row">{{ row }}</li>
  </ul>
</VbenScrollbar>
`);
</script>

<template>
  <DemoPage
    title="VbenScrollbar"
    description="自定义滚动区域。可开阴影提示还有内容。"
    import-path="import { VbenScrollbar } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="固定高度"
      :code="code"
    >
      <VbenScrollbar
        class="border-border h-40 rounded-md border"
        shadow
      >
        <ul class="p-3 text-sm">
          <li
            v-for="row in rows"
            :key="row"
            class="border-border border-b py-2 last:border-b-0"
          >
            {{ row }}
          </li>
        </ul>
      </VbenScrollbar>
    </DemoSection>
  </DemoPage>
</template>
