<script lang="ts" setup>
import { ref } from 'vue';

import { Button } from '@wyh/ui/button';
import { VbenLoading, VbenSpinner } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenSpinnerPage' });

const spinning = ref(true);
const loading = ref(true);

const codes = {
  spinner: exampleCode(`
import { VbenSpinner } from '@wyh/ui/composed';

<div class="relative h-32">
  <p>内容区域</p>
  <VbenSpinner :spinning="spinning" />
</div>
`),
  loading: exampleCode(`
<div class="relative h-32">
  <p>内容区域</p>
  <VbenLoading :spinning="loading" text="加载中" />
</div>
`),
};
</script>

<template>
  <DemoPage
    title="VbenSpinner"
    description="区域加载遮罩。父级需要相对定位。"
    import-path="import { VbenSpinner, VbenLoading } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="VbenSpinner"
      :code="codes.spinner"
    >
      <Button
        type="button"
        variant="outline"
        @click="spinning = !spinning"
      >
        {{ spinning ? '停止' : '开始' }}
      </Button>
      <div class="border-border relative h-32 rounded-md border">
        <p class="text-muted-foreground p-4 text-sm">
          内容区域
        </p>
        <VbenSpinner :spinning="spinning" />
      </div>
    </DemoSection>
    <DemoSection
      title="VbenLoading"
      :code="codes.loading"
    >
      <Button
        type="button"
        variant="outline"
        @click="loading = !loading"
      >
        {{ loading ? '停止' : '开始' }}
      </Button>
      <div class="border-border relative h-32 rounded-md border">
        <p class="text-muted-foreground p-4 text-sm">
          内容区域
        </p>
        <VbenLoading
          :spinning="loading"
          text="加载中"
        />
      </div>
    </DemoSection>
  </DemoPage>
</template>
