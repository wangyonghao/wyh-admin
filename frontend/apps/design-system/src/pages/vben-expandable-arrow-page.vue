<script lang="ts" setup>
import { ref } from 'vue';

import { VbenExpandableArrow } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenExpandableArrowPage' });

const collapsed = ref(false);

const code = exampleCode(`
import { VbenExpandableArrow } from '@wyh/ui/composed';

<VbenExpandableArrow v-model="collapsed">
  {{ collapsed ? '展开筛选' : '收起筛选' }}
</VbenExpandableArrow>
`);
</script>

<template>
  <DemoPage
    title="VbenExpandableArrow"
    description="展开收起箭头。v-model 表示是否处于收起态。"
    import-path="import { VbenExpandableArrow } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="点击切换"
      :code="code"
    >
      <VbenExpandableArrow v-model="collapsed">
        {{ collapsed ? '展开筛选' : '收起筛选' }}
      </VbenExpandableArrow>
      <p
        v-if="!collapsed"
        class="text-muted-foreground text-sm"
      >
        筛选区域是展开的。
      </p>
    </DemoSection>
  </DemoPage>
</template>
