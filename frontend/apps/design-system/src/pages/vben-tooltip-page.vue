<script lang="ts" setup>
import { Button } from '@wyh/ui/button';
import { VbenHelpTooltip, VbenTooltip } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenTooltipPage' });

const codes = {
  tooltip: exampleCode(`
import { VbenTooltip } from '@wyh/ui/composed';

<VbenTooltip side="top">
  <template #trigger>
    <Button type="button" variant="outline">悬停查看</Button>
  </template>
  这是一条提示
</VbenTooltip>
`),
  help: exampleCode(`
<VbenHelpTooltip>
  帮助提示只解释字段，不提交表单。
</VbenHelpTooltip>
`),
};
</script>

<template>
  <DemoPage
    title="VbenTooltip"
    description="文字提示和帮助问号。触发器用 trigger 插槽。"
    import-path="import { VbenTooltip, VbenHelpTooltip } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="VbenTooltip"
      :code="codes.tooltip"
    >
      <VbenTooltip side="top">
        <template #trigger>
          <Button
            type="button"
            variant="outline"
          >
            悬停查看
          </Button>
        </template>
        这是一条提示
      </VbenTooltip>
    </DemoSection>
    <DemoSection
      title="VbenHelpTooltip"
      :code="codes.help"
    >
      <div class="flex items-center gap-2 text-sm">
        字段说明
        <VbenHelpTooltip>
          帮助提示只解释字段，不提交表单。
        </VbenHelpTooltip>
      </div>
    </DemoSection>
  </DemoPage>
</template>
