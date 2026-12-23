<script lang="ts" setup>
import { ref } from 'vue';

import { VbenContextMenu } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenContextMenuPage' });

const last = ref('尚未操作');

const code = exampleCode(`
import { VbenContextMenu } from '@wyh/ui/composed';

<VbenContextMenu
  :menus="
    () => [
      { key: 'rename', text: '重命名', handler: () => (last = '重命名') },
      { key: 'copy', text: '复制', handler: () => (last = '复制') },
      { key: 'sep', text: '', separator: true },
      { key: 'remove', text: '删除', handler: () => (last = '删除') },
    ]
  "
>
  <div>在这里右键</div>
</VbenContextMenu>
`);
</script>

<template>
  <DemoPage
    title="VbenContextMenu"
    description="在区域内右键打开菜单。menus 是函数，可按 handlerData 生成项。"
    import-path="import { VbenContextMenu } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="右键区域"
      :code="code"
    >
      <VbenContextMenu
        :menus="
          () => [
            { key: 'rename', text: '重命名', handler: () => (last = '重命名') },
            { key: 'copy', text: '复制', handler: () => (last = '复制') },
            { key: 'sep', text: '', separator: true },
            { key: 'remove', text: '删除', handler: () => (last = '删除') },
          ]
        "
      >
        <div class="border-border text-muted-foreground flex h-32 items-center justify-center rounded-md border border-dashed text-sm">
          在这里右键
        </div>
      </VbenContextMenu>
      <p class="text-muted-foreground text-xs">
        最近操作：{{ last }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
