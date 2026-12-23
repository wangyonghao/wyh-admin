<script lang="ts" setup>
import { ref } from 'vue';

import {
  VbenButton,
  VbenButtonGroup,
  VbenCheckButtonGroup,
  VbenIcon,
  VbenIconButton,
} from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'VbenButtonPage' });

const picked = ref<string>('edit');
const many = ref<string[]>(['read']);

const codes = {
  button: exampleCode(`
import { VbenButton } from '@wyh/ui/composed';

<VbenButton>默认</VbenButton>
<VbenButton variant="outline">描边</VbenButton>
<VbenButton loading>提交中</VbenButton>
<VbenButton disabled>禁用</VbenButton>
`),
  icon: exampleCode(`
<VbenIconButton tooltip="设置">
  <VbenIcon icon="lucide:settings" class="size-4" />
</VbenIconButton>
`),
  group: exampleCode(`
<VbenButtonGroup>
  <VbenButton variant="outline">上一项</VbenButton>
  <VbenButton variant="outline">下一项</VbenButton>
</VbenButtonGroup>
`),
  check: exampleCode(`
<VbenCheckButtonGroup
  v-model="picked"
  :options="[
    { label: '查看', value: 'read' },
    { label: '编辑', value: 'edit' },
    { label: '管理', value: 'admin' },
  ]"
/>
<VbenCheckButtonGroup
  v-model="many"
  multiple
  :options="[
    { label: '查看', value: 'read' },
    { label: '编辑', value: 'edit' },
    { label: '管理', value: 'admin' },
  ]"
/>
`),
};
</script>

<template>
  <DemoPage
    title="VbenButton"
    description="组合按钮。含加载态、图标按钮、按钮组和可选按钮组。"
    import-path="import { VbenButton, VbenIconButton, VbenButtonGroup, VbenCheckButtonGroup } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="VbenButton"
      :code="codes.button"
    >
      <div class="flex flex-wrap items-center gap-2">
        <VbenButton>默认</VbenButton>
        <VbenButton variant="outline">
          描边
        </VbenButton>
        <VbenButton loading>
          提交中
        </VbenButton>
        <VbenButton disabled>
          禁用
        </VbenButton>
      </div>
    </DemoSection>

    <DemoSection
      title="VbenIconButton"
      :code="codes.icon"
    >
      <VbenIconButton tooltip="设置">
        <VbenIcon
          icon="lucide:settings"
          class="size-4"
        />
      </VbenIconButton>
    </DemoSection>

    <DemoSection
      title="VbenButtonGroup"
      :code="codes.group"
    >
      <VbenButtonGroup>
        <VbenButton variant="outline">
          上一项
        </VbenButton>
        <VbenButton variant="outline">
          下一项
        </VbenButton>
      </VbenButtonGroup>
    </DemoSection>

    <DemoSection
      title="VbenCheckButtonGroup"
      :code="codes.check"
    >
      <VbenCheckButtonGroup
        v-model="picked"
        :options="[
          { label: '查看', value: 'read' },
          { label: '编辑', value: 'edit' },
          { label: '管理', value: 'admin' },
        ]"
      />
      <p class="text-muted-foreground text-xs">
        单选：{{ picked }}
      </p>
      <VbenCheckButtonGroup
        v-model="many"
        multiple
        :options="[
          { label: '查看', value: 'read' },
          { label: '编辑', value: 'edit' },
          { label: '管理', value: 'admin' },
        ]"
      />
      <p class="text-muted-foreground text-xs">
        多选：{{ many.join('、') || '（空）' }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
