<script setup lang="ts">
import type { DepartmentResult } from '#/api/system/department';

import { computed } from 'vue';

import { IconifyIcon } from '@vben/icons';

import { filterRawTree } from '#/components/ui/tree-select-value';
import { Button } from '#/ui/button';
import { Input } from '#/ui/input';
import { VbenTree } from '#/ui/tree';

const props = defineProps<{
  keyword: string;
  nodes: DepartmentResult[];
  selectedId?: string;
}>();

const emit = defineEmits<{
  create: [];
  'update:keyword': [value: string];
  select: [id: string];
}>();

interface TreeNode {
  children?: TreeNode[];
  id: string;
  key: string;
  label: string;
  name: string;
  totalMemberCount?: number;
  value: string;
}

function toTree(nodes: DepartmentResult[]): TreeNode[] {
  return nodes.map((node) => ({
    id: node.id,
    key: node.id,
    value: node.id,
    name: node.name,
    label: node.name,
    totalMemberCount: node.totalMemberCount,
    children: node.children?.length ? toTree(node.children) : undefined,
  }));
}

const treeData = computed(() =>
  filterRawTree(toTree(props.nodes), props.keyword, 'name', 'children'),
);

function treeHasKey(nodes: TreeNode[], key: string | undefined): boolean {
  if (!key) return false;
  return nodes.some(
    (node) => node.key === key || treeHasKey(node.children ?? [], key),
  );
}

const treeModel = computed(() =>
  treeHasKey(treeData.value, props.selectedId) ? props.selectedId : undefined,
);

function onSelect(value: unknown) {
  if (typeof value === 'string' || typeof value === 'number') {
    emit('select', String(value));
  }
}
</script>

<template>
  <div class="flex h-full flex-col bg-background p-4">
    <div class="relative mb-3">
      <IconifyIcon
        icon="lucide:search"
        class="pointer-events-none absolute top-1/2 left-2.5 size-4 -translate-y-1/2 text-muted-foreground"
      />
      <Input
        :model-value="keyword"
        class="pl-8"
        :class="keyword ? 'pr-8' : undefined"
        placeholder="搜索部门"
        @update:model-value="emit('update:keyword', String($event ?? ''))"
      />
      <button
        v-if="keyword"
        type="button"
        class="absolute top-1/2 right-2 -translate-y-1/2 text-sm leading-none text-muted-foreground"
        @click="emit('update:keyword', '')"
      >
        ×
      </button>
    </div>
    <div class="min-h-0 flex-1 overflow-auto">
      <VbenTree
        v-if="treeData.length"
        :tree-data="treeData"
        :model-value="treeModel"
        value-field="key"
        label-field="name"
        children-field="children"
        :default-expanded-level="99"
        :show-icon="false"
        @update:model-value="onSelect"
      >
        <template #node="item">
          <div class="flex min-w-0 flex-1 items-center gap-2">
            <span class="truncate">{{ item.value.name }}</span>
            <span class="ml-auto shrink-0 text-xs text-muted-foreground">
              {{ item.value.totalMemberCount ?? 0 }}
            </span>
          </div>
        </template>
      </VbenTree>
      <p
        v-else
        class="px-2 py-8 text-center text-sm text-muted-foreground"
      >
        暂无部门
      </p>
    </div>
    <Button
      v-access:code="['system:dept:create', 'system:department:create']"
      class="mt-3 w-full"
      type="button"
      variant="secondary"
      @click="emit('create')"
    >
      <IconifyIcon icon="lucide:plus" class="mr-1 size-4" />
      新增部门
    </Button>
  </div>
</template>
