<script lang="ts" setup>
import { ref } from 'vue';

import { VbenInputCaptcha } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenInputCaptchaPage' });

const code = ref('');
const captcha = ref(makeCaptcha('A7K2'));

function makeCaptcha(text: string) {
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="115" height="36"><rect width="100%" height="100%" fill="#e8eef5"/><text x="18" y="24" font-size="18" fill="#1f2937" font-family="sans-serif">${text}</text></svg>`;
  return `data:image/svg+xml,${encodeURIComponent(svg)}`;
}

function refresh() {
  const next = Math.random().toString(36).slice(2, 6).toUpperCase();
  captcha.value = makeCaptcha(next);
}

const snippet = exampleCode(`
import { VbenInputCaptcha } from '@wyh/ui/composed';

<VbenInputCaptcha
  v-model="code"
  :captcha="captcha"
  @captcha-click="refresh"
/>
`);
</script>

<template>
  <DemoPage
    title="VbenInputCaptcha"
    description="图形验证码输入。点击图片会抛出 captchaClick，演示页本地换一张图。"
    import-path="import { VbenInputCaptcha } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="本地图形码"
      :code="snippet"
    >
      <VbenInputCaptcha
        v-model="code"
        class="max-w-sm"
        :captcha="captcha"
        @captcha-click="refresh"
      />
      <p class="text-muted-foreground text-xs">
        当前输入：{{ code || '（空）' }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
