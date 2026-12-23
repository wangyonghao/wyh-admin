<script lang="ts" setup>
import { ref } from 'vue';

import { Switch, type SwitchScalar } from '@wyh/ui/switch';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'SwitchPage' });

const enabled = ref(true);
const bit = ref<SwitchScalar>(1);
const locked = ref(false);

const codes = {
  bool: exampleCode(`
import { ref } from 'vue';
import { Switch } from '@wyh/ui/switch';

const enabled = ref(true);
`),
  boolTemplate: exampleCode(`
<Switch v-model="enabled" />
`),
  bit: exampleCode(`
<Switch
  v-model="bit"
  :checked-value="1"
  :unchecked-value="0"
/>
`),
  disabled: exampleCode(`
<Switch
  v-model="locked"
  disabled
/>
`),
};
</script>

<template>
  <DemoPage
    title="Switch"
    description="默认布尔开关。checked-value / unchecked-value 用来接 1/0 这类字段，比较是严格相等。"
    import-path="import { Switch } from '@wyh/ui/switch';"
  >
    <DemoSection
      title="布尔"
      :code="`${codes.bool}\n\n${codes.boolTemplate}`"
    >
      <label class="flex items-center gap-2 text-sm">
        <Switch v-model="enabled" />
        {{ enabled ? '开' : '关' }}
      </label>
    </DemoSection>

    <DemoSection
      title="1 / 0"
      :code="codes.bit"
    >
      <label class="flex items-center gap-2 text-sm">
        <Switch
          v-model="bit"
          :checked-value="1"
          :unchecked-value="0"
        />
        当前值：{{ bit }}
      </label>
    </DemoSection>

    <DemoSection
      title="禁用"
      :code="codes.disabled"
    >
      <label class="flex items-center gap-2 text-sm">
        <Switch
          v-model="locked"
          disabled
        />
        禁用且关闭
      </label>
    </DemoSection>
  </DemoPage>
</template>
