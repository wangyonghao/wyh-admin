<script lang="ts" setup>
import { ref } from 'vue';

import { VbenTree } from '@wyh/ui/tree';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'TreePage' });

const treeData = [
  {
    key: 'ops',
    name: '运营',
    children: [
      { key: 'ops-a', name: '值班一组' },
      { key: 'ops-b', name: '值班二组', disabled: true },
    ],
  },
  {
    key: 'eng',
    name: '研发',
    children: [
      { key: 'eng-fe', name: '前端' },
      { key: 'eng-be', name: '后端' },
    ],
  },
];

const selected = ref<number | string | undefined>('eng-fe');
const checked = ref<Array<number | string>>(['ops-a']);

function show(value: unknown) {
  if (value == null || value === '') return '（空）';
  return JSON.stringify(value);
}

function onSelect(value: unknown) {
  selected.value = typeof value === 'string' || typeof value === 'number' ? value : undefined;
}

const codes = {
  single: exampleCode(`
import { ref } from 'vue';
import { VbenTree } from '@wyh/ui/tree';

const selected = ref('eng-fe');
const treeData = [/* key / name / children */];
`),
  singleTemplate: exampleCode(`
<VbenTree
  :tree-data="treeData"
  v-model="selected"
  value-field="key"
  label-field="name"
  :default-expanded-level="99"
  allow-clear
  :show-icon="false"
/>
`),
  multiple: exampleCode(`
<VbenTree
  v-model="checked"
  :tree-data="treeData"
  value-field="key"
  label-field="name"
  multiple
  show-expand-all
  :default-expanded-level="99"
  :show-icon="false"
>
  <template #node="item">
    <span>{{ item.value.name }}</span>
  </template>
</VbenTree>
`),
};
</script>

<template>
  <DemoPage
    title="VbenTree"
    description="项目自有树。单选可 allowClear；多选带复选框。禁用节点不能选。"
    import-path="import { VbenTree } from '@wyh/ui/tree';"
  >
    <DemoSection
      title="单选"
      :code="`${codes.single}\n\n${codes.singleTemplate}`"
    >
      <div class="bg-background max-w-sm rounded-md border p-2">
        <VbenTree
          :tree-data="treeData"
          :model-value="selected"
          value-field="key"
          label-field="name"
          :default-expanded-level="99"
          allow-clear
          :show-icon="false"
          @update:model-value="onSelect"
        />
      </div>
      <p class="text-muted-foreground text-xs">
        当前值：{{ show(selected) }}
      </p>
    </DemoSection>

    <DemoSection
      title="多选"
      :code="codes.multiple"
    >
      <div class="bg-background max-w-sm rounded-md border p-2">
        <VbenTree
          v-model="checked"
          :tree-data="treeData"
          value-field="key"
          label-field="name"
          multiple
          show-expand-all
          :default-expanded-level="99"
          :show-icon="false"
        >
          <template #node="item">
            <span>{{ item.value.name }}</span>
          </template>
        </VbenTree>
      </div>
      <p class="text-muted-foreground text-xs">
        当前值：{{ show(checked) }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
