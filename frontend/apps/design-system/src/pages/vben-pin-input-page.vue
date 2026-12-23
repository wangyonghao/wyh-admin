<script lang="ts" setup>
import { ref } from 'vue';

import { VbenPinInput } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenPinInputPage' });

const pin = ref('');
const sent = ref('尚未发送');

async function sendCode() {
  sent.value = '已发送（演示，无请求）';
}

function createText(countdown: number) {
  return countdown > 0 ? `${countdown}s` : '发送验证码';
}

const code = exampleCode(`
import { VbenPinInput } from '@wyh/ui/composed';

<VbenPinInput
  v-model="pin"
  :handle-send-code="sendCode"
  :create-text="createText"
  :max-time="5"
/>
`);
</script>

<template>
  <DemoPage
    title="VbenPinInput"
    description="分格验证码。发送按钮走 handleSendCode，演示页不请求后台。"
    import-path="import { VbenPinInput } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="六位验证码"
      :code="code"
    >
      <VbenPinInput
        v-model="pin"
        class="max-w-md"
        :handle-send-code="sendCode"
        :create-text="createText"
        :max-time="5"
      />
      <p class="text-muted-foreground text-xs">
        当前值：{{ pin || '（空）' }} · {{ sent }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
