<script lang="ts" setup>
import { ref } from 'vue';

import { VbenBreadcrumbView } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenBreadcrumbPage' });

const last = ref('尚未点击');
const breadcrumbs = [
  { title: '系统', path: '/system' },
  { title: '用户', path: '/system/user' },
  { title: '详情', path: '/system/user/1' },
];

const codes = {
  normal: exampleCode(`
import { VbenBreadcrumbView } from '@wyh/ui/composed';

<VbenBreadcrumbView
  :breadcrumbs="breadcrumbs"
  style-type="normal"
  @select="onSelect"
/>
`),
  background: exampleCode(`
<VbenBreadcrumbView
  :breadcrumbs="breadcrumbs"
  style-type="background"
  @select="onSelect"
/>
`),
};
</script>

<template>
  <DemoPage
    title="VbenBreadcrumb"
    description="普通样式和背景样式。点击项会抛出 select，演示页只记录路径。"
    import-path="import { VbenBreadcrumbView } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="normal"
      :code="codes.normal"
    >
      <VbenBreadcrumbView
        :breadcrumbs="breadcrumbs"
        style-type="normal"
        @select="last = $event"
      />
    </DemoSection>
    <DemoSection
      title="background"
      :code="codes.background"
    >
      <VbenBreadcrumbView
        :breadcrumbs="breadcrumbs"
        style-type="background"
        @select="last = $event"
      />
    </DemoSection>
    <p class="text-muted-foreground text-xs">
      最近选择：{{ last }}
    </p>
  </DemoPage>
</template>
