<script lang="ts" setup>
import { ref } from 'vue';

import { VbenLogo } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenLogoPage' });

const collapsed = ref(false);
const logoSrc =
  'data:image/svg+xml,' +
  encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32"><rect width="32" height="32" rx="6" fill="#0077E6"/><text x="16" y="21" text-anchor="middle" fill="#fff" font-size="14" font-family="sans-serif">T</text></svg>',
  );

const code = exampleCode(`
import { VbenLogo } from '@wyh/ui/composed';

<VbenLogo
  text="Tide"
  :src="logoSrc"
  :collapsed="collapsed"
/>
`);
</script>

<template>
  <DemoPage
    title="VbenLogo"
    description="侧栏品牌。collapsed 时只留图标。"
    import-path="import { VbenLogo } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="展开 / 收起"
      :code="code"
    >
      <label class="flex items-center gap-2 text-sm">
        <input
          v-model="collapsed"
          type="checkbox"
        >
        收起文字
      </label>
      <div class="border-border h-12 rounded-md border">
        <VbenLogo
          text="Tide"
          :src="logoSrc"
          :collapsed="collapsed"
        />
      </div>
    </DemoSection>
  </DemoPage>
</template>
