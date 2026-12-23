<script lang="ts" setup>
import { ref } from 'vue';

import { VbenInputPassword } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenInputPasswordPage' });

const password = ref('');
const strong = ref('Tide#2026');

const codes = {
  basic: exampleCode(`
import { VbenInputPassword } from '@wyh/ui/composed';

<VbenInputPassword
  v-model="password"
  placeholder="输入密码"
/>
`),
  strength: exampleCode(`
<VbenInputPassword
  v-model="strong"
  password-strength
  placeholder="输入密码"
/>
`),
};
</script>

<template>
  <DemoPage
    title="VbenInputPassword"
    description="密码框。可切换可见，也可显示强度条。"
    import-path="import { VbenInputPassword } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="基础"
      :code="codes.basic"
    >
      <VbenInputPassword
        v-model="password"
        class="max-w-xs"
        placeholder="输入密码"
      />
    </DemoSection>
    <DemoSection
      title="强度"
      :code="codes.strength"
    >
      <VbenInputPassword
        v-model="strong"
        class="max-w-xs"
        password-strength
        placeholder="输入密码"
      />
    </DemoSection>
  </DemoPage>
</template>
