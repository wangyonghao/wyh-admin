<script lang="ts" setup>
import { ref } from 'vue';

import { VbenSegmented } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenSegmentedPage' });

const tab = ref('day');

const code = exampleCode(`
import { VbenSegmented } from '@wyh/ui/composed';

<VbenSegmented
  v-model="tab"
  :tabs="[
    { label: '日', value: 'day' },
    { label: '周', value: 'week' },
    { label: '月', value: 'month' },
  ]"
/>
`);
</script>

<template>
  <DemoPage
    title="VbenSegmented"
    description="分段切换。当前值走 v-model。"
    import-path="import { VbenSegmented } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="日 / 周 / 月"
      :code="code"
    >
      <VbenSegmented
        v-model="tab"
        :tabs="[
          { label: '日', value: 'day' },
          { label: '周', value: 'week' },
          { label: '月', value: 'month' },
        ]"
      />
      <p class="text-muted-foreground text-xs">
        当前值：{{ tab }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
