<script lang="ts" setup>
import { ref } from 'vue';

import { Button } from '@wyh/ui/button';
import { VbenDropdownMenu, VbenDropdownRadioMenu } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenDropdownMenuPage' });

const last = ref('尚未选择');
const density = ref('default');

const codes = {
  menu: exampleCode(`
import { VbenDropdownMenu } from '@wyh/ui/composed';

<VbenDropdownMenu
  :menus="[
    { label: '编辑', value: 'edit', handler: () => (last = '编辑') },
    { label: '复制', value: 'copy', handler: () => (last = '复制') },
    { label: '删除', value: 'delete', separator: true, handler: () => (last = '删除') },
  ]"
>
  <Button type="button" variant="outline">打开菜单</Button>
</VbenDropdownMenu>
`),
  radio: exampleCode(`
<VbenDropdownRadioMenu
  v-model="density"
  :menus="[
    { label: '紧凑', value: 'compact' },
    { label: '默认', value: 'default' },
    { label: '宽松', value: 'loose' },
  ]"
>
  <Button type="button" variant="outline">密度：{{ density }}</Button>
</VbenDropdownRadioMenu>
`),
};
</script>

<template>
  <DemoPage
    title="VbenDropdownMenu"
    description="菜单项走 handler。单选菜单用 VbenDropdownRadioMenu。"
    import-path="import { VbenDropdownMenu, VbenDropdownRadioMenu } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="操作菜单"
      :code="codes.menu"
    >
      <VbenDropdownMenu
        :menus="[
          { label: '编辑', value: 'edit', handler: () => (last = '编辑') },
          { label: '复制', value: 'copy', handler: () => (last = '复制') },
          { label: '删除', value: 'delete', separator: true, handler: () => (last = '删除') },
        ]"
      >
        <Button
          type="button"
          variant="outline"
        >
          打开菜单
        </Button>
      </VbenDropdownMenu>
      <p class="text-muted-foreground text-xs">
        最近操作：{{ last }}
      </p>
    </DemoSection>
    <DemoSection
      title="单选菜单"
      :code="codes.radio"
    >
      <VbenDropdownRadioMenu
        v-model="density"
        :menus="[
          { label: '紧凑', value: 'compact' },
          { label: '默认', value: 'default' },
          { label: '宽松', value: 'loose' },
        ]"
      >
        <Button
          type="button"
          variant="outline"
        >
          密度：{{ density }}
        </Button>
      </VbenDropdownRadioMenu>
    </DemoSection>
  </DemoPage>
</template>
