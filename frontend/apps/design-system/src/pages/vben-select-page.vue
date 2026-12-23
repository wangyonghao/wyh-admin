<script lang="ts" setup>
import { ref } from 'vue';

import { VbenSelect } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenSelectPage' });

const role = ref('editor');

const code = exampleCode(`
import { VbenSelect } from '@wyh/ui/composed';

<VbenSelect
  v-model="role"
  allow-clear
  placeholder="选择角色"
  :options="[
    { label: '查看', value: 'viewer' },
    { label: '编辑', value: 'editor' },
    { label: '管理', value: 'admin' },
  ]"
/>
`);
</script>

<template>
  <DemoPage
    title="VbenSelect"
    description="带选项数组的选择器。allowClear 可清空。"
    import-path="import { VbenSelect } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="可清除"
      :code="code"
    >
      <VbenSelect
        v-model="role"
        class="w-56"
        allow-clear
        placeholder="选择角色"
        :options="[
          { label: '查看', value: 'viewer' },
          { label: '编辑', value: 'editor' },
          { label: '管理', value: 'admin' },
        ]"
      />
      <p class="text-muted-foreground text-xs">
        当前值：{{ role || '（空）' }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
