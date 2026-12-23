<script lang="ts" setup>
import { VbenAvatar } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenAvatarPage' });

const code = exampleCode(`
import { VbenAvatar } from '@wyh/ui/composed';

<VbenAvatar alt="王一" src="" :size="32" />
<VbenAvatar alt="运维" src="" :size="40" dot />
<VbenAvatar alt="Admin" src="" :size="48" />
`);
</script>

<template>
  <DemoPage
    title="VbenAvatar"
    description="没有图片时用 alt 末两字做回退。可加状态点。"
    import-path="import { VbenAvatar } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="回退文字与尺寸"
      :code="code"
    >
      <div class="flex items-center gap-3">
        <VbenAvatar
          alt="王一"
          src=""
          :size="32"
        />
        <VbenAvatar
          alt="运维"
          src=""
          :size="40"
          dot
        />
        <VbenAvatar
          alt="Admin"
          src=""
          :size="48"
        />
      </div>
    </DemoSection>
  </DemoPage>
</template>
