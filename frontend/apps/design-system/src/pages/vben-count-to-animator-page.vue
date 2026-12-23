<script lang="ts" setup>
import { ref } from 'vue';

import { Button } from '@wyh/ui/button';
import { VbenCountToAnimator } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenCountToAnimatorPage' });

const endVal = ref(1280);

const codes = {
  count: exampleCode(`
import { VbenCountToAnimator } from '@wyh/ui/composed';

<VbenCountToAnimator
  :duration="1200"
  :end-val="endVal"
  :start-val="0"
  separator=","
/>
`),
  prefix: exampleCode(`
<VbenCountToAnimator
  prefix="¥"
  :decimals="2"
  :duration="1200"
  :end-val="98.5"
/>
`),
};
</script>

<template>
  <DemoPage
    title="VbenCountToAnimator"
    description="数字滚动。改 endVal 会重新过渡。"
    import-path="import { VbenCountToAnimator } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="从 0 滚到目标"
      :code="codes.count"
    >
      <p class="text-3xl font-semibold">
        <VbenCountToAnimator
          :duration="1200"
          :end-val="endVal"
          :start-val="0"
          separator=","
        />
      </p>
      <Button
        type="button"
        variant="outline"
        @click="endVal = endVal === 1280 ? 4096 : 1280"
      >
        切换目标
      </Button>
    </DemoSection>
    <DemoSection
      title="前缀与小数"
      :code="codes.prefix"
    >
      <p class="text-2xl font-semibold">
        <VbenCountToAnimator
          prefix="¥"
          :decimals="2"
          :duration="1200"
          :end-val="98.5"
        />
      </p>
    </DemoSection>
  </DemoPage>
</template>
