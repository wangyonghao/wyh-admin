<script lang="ts" setup>
import { Button } from '@wyh/ui/button';
import { VbenPopover } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenPopoverPage' });

const code = exampleCode(`
import { VbenPopover } from '@wyh/ui/composed';

<VbenPopover>
  <template #trigger>
    <Button type="button" variant="outline">打开浮层</Button>
  </template>
  <p class="text-sm">浮层内容停在这一页。</p>
</VbenPopover>
`);
</script>

<template>
  <DemoPage
    title="VbenPopover"
    description="点击触发的浮层。trigger 插槽放触发器，默认插槽放内容。"
    import-path="import { VbenPopover } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="点击打开"
      :code="code"
    >
      <VbenPopover>
        <template #trigger>
          <Button
            type="button"
            variant="outline"
          >
            打开浮层
          </Button>
        </template>
        <p class="text-sm">
          浮层内容停在这一页。
        </p>
      </VbenPopover>
    </DemoSection>
  </DemoPage>
</template>
