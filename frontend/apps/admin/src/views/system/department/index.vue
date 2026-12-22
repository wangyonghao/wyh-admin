<script setup lang="ts">
import type {
  DepartmentDeactivateBlockers,
  DepartmentResult,
} from '#/api/system/department';

import { computed, onMounted, ref } from 'vue';

import { ColPage } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { departmentApi } from '#/api/system/department';
import { Badge } from '#/ui/badge';
import { Button } from '#/ui/button';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '#/ui/tabs';
import {
  ConfirmAction,
  type ConfirmActionExpose,
} from '#/ui-patterns/confirm-action';
import { toast } from '#/ui-patterns/toast';

import DeactivateBlockers from './deactivate-blockers.vue';
import DepartmentMembers from './department-members.vue';
import DepartmentTreePanel from './department-tree-panel.vue';
import EditModal from './department-drawer.vue';

const keyword = ref('');
const nodes = ref<DepartmentResult[]>([]);
const selectedId = ref<string>();
const detail = ref<DepartmentResult>();
const loading = ref(false);
const blockers = ref<DepartmentDeactivateBlockers | null>(null);
const confirmAction = ref<ConfirmActionExpose | null>(null);
const editModalVisible = ref(false);
const editModalData = ref<DepartmentResult | undefined>(undefined);
const activeTab = ref('members');

const children = computed(() => {
  const node = findNode(nodes.value, selectedId.value);
  return node?.children ?? [];
});

function findNode(
  list: DepartmentResult[],
  id?: string,
): DepartmentResult | undefined {
  if (!id) return undefined;
  for (const node of list) {
    if (node.id === id) return node;
    const found = findNode(node.children ?? [], id);
    if (found) return found;
  }
  return undefined;
}

async function loadTree(preferId?: string) {
  loading.value = true;
  try {
    nodes.value = (await departmentApi.tree({})) ?? [];
    const nextId =
      preferId && findNode(nodes.value, preferId)
        ? preferId
        : selectedId.value && findNode(nodes.value, selectedId.value)
          ? selectedId.value
          : nodes.value[0]?.id;
    if (nextId) {
      await selectDepartment(nextId);
    } else {
      selectedId.value = undefined;
      detail.value = undefined;
      blockers.value = null;
    }
  } catch (error) {
    console.error(error);
    toast.error('加载部门失败');
  } finally {
    loading.value = false;
  }
}

async function selectDepartment(id: string) {
  selectedId.value = id;
  blockers.value = null;
  try {
    detail.value = await departmentApi.get(id);
  } catch (error) {
    console.error(error);
    detail.value = findNode(nodes.value, id);
  }
}

function handleAdd(parent?: DepartmentResult) {
  editModalData.value = parent
    ? ({ parentId: parent.id } as DepartmentResult)
    : undefined;
  editModalVisible.value = true;
}

function handleEdit() {
  if (!detail.value) return;
  editModalData.value = detail.value;
  editModalVisible.value = true;
}

function handleMove() {
  if (!detail.value) return;
  editModalData.value = detail.value;
  editModalVisible.value = true;
  activeTab.value = 'children';
}

async function handleDeactivate() {
  if (!detail.value) return;
  try {
    const check = await departmentApi.deactivateCheck(detail.value.id);
    if (!check.canDeactivate) {
      blockers.value = check;
      return;
    }
    const ok = await confirmAction.value?.ask({
      title: '停用部门',
      description: `确定停用「${detail.value.name}」？`,
      tone: 'destructive',
    });
    if (!ok) return;
    await departmentApi.deactivate(detail.value.id);
    toast.success('已停用');
    blockers.value = null;
    await loadTree(detail.value.id);
  } catch (error) {
    console.error(error);
    toast.error('停用失败');
  }
}

onMounted(() => {
  void loadTree();
});
</script>

<template>
  <ColPage
    auto-content-height
    :left-width="22"
    :left-min-width="16"
    :left-max-width="36"
    :right-width="78"
    resizable
    split-line
    split-handle
    content-class="p-0"
  >
    <ConfirmAction ref="confirmAction" />
    <template #left>
      <DepartmentTreePanel
        v-model:keyword="keyword"
        :nodes="nodes"
        :selected-id="selectedId"
        @create="handleAdd()"
        @select="selectDepartment"
      />
    </template>

    <div class="flex h-full min-h-0 flex-col bg-background p-4">
      <template v-if="detail">
        <header class="mb-4 flex flex-wrap items-start justify-between gap-3">
          <div class="min-w-0">
            <div class="flex items-center gap-2">
              <h1 class="truncate text-xl font-semibold">{{ detail.name }}</h1>
              <Badge
                appearance="dot"
                :variant="detail.status === 1 ? 'success' : 'secondary'"
              >
                {{ detail.status === 1 ? '启用' : '停用' }}
              </Badge>
            </div>
            <p class="mt-1 text-sm text-muted-foreground">
              {{ detail.path || detail.name }}
            </p>
            <div class="mt-2 flex flex-wrap gap-x-4 gap-y-1 text-sm text-muted-foreground">
              <span>编码 {{ detail.code || '—' }}</span>
              <span>
                {{ detail.directMemberCount ?? 0 }} 人直属，含下级共
                {{ detail.totalMemberCount ?? 0 }} 人
              </span>
            </div>
          </div>
          <div class="flex flex-wrap gap-2">
            <Button type="button" variant="secondary" @click="handleEdit">
              <IconifyIcon icon="lucide:pencil" class="mr-1 size-4" />
              编辑
            </Button>
            <Button type="button" variant="secondary" @click="handleMove">
              <IconifyIcon icon="lucide:folder-input" class="mr-1 size-4" />
              移动
            </Button>
            <Button
              v-if="detail.status === 1"
              type="button"
              variant="secondary"
              @click="handleDeactivate"
            >
              停用
            </Button>
          </div>
        </header>

        <DeactivateBlockers
          v-if="blockers && !blockers.canDeactivate"
          class="mb-4"
          :blockers="blockers"
          @adjust="activeTab = 'members'"
          @move="handleMove"
        />

        <Tabs v-model="activeTab" class="flex min-h-0 flex-1 flex-col">
          <TabsList class="w-fit">
            <TabsTrigger value="members">成员</TabsTrigger>
            <TabsTrigger value="children">
              下级部门
              <span
                v-if="(detail.childCount ?? children.length) > 0"
                class="ml-1 text-muted-foreground"
              >
                {{ detail.childCount ?? children.length }}
              </span>
            </TabsTrigger>
            <TabsTrigger value="logs">操作记录</TabsTrigger>
          </TabsList>

          <TabsContent value="members" class="mt-3 min-h-0 flex-1">
            <DepartmentMembers
              :department="detail"
              @changed="loadTree(detail.id)"
            />
          </TabsContent>

          <TabsContent value="children" class="mt-3 min-h-0 flex-1">
            <div class="mb-3 flex justify-end">
              <Button type="button" variant="secondary" @click="handleAdd(detail)">
                <IconifyIcon icon="lucide:plus" class="mr-1 size-4" />
                新增下级
              </Button>
            </div>
            <div class="overflow-auto rounded-md border border-border">
              <table class="w-full text-sm">
                <thead class="bg-muted/50 text-left text-muted-foreground">
                  <tr>
                    <th class="px-3 py-2 font-medium">名称</th>
                    <th class="px-3 py-2 font-medium">编码</th>
                    <th class="px-3 py-2 font-medium">人数</th>
                    <th class="px-3 py-2 font-medium">状态</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="child in children"
                    :key="child.id"
                    class="cursor-pointer border-t border-border hover:bg-accent/40"
                    @click="selectDepartment(child.id)"
                  >
                    <td class="px-3 py-2">{{ child.name }}</td>
                    <td class="px-3 py-2">{{ child.code || '—' }}</td>
                    <td class="px-3 py-2">
                      {{ child.totalMemberCount ?? 0 }}
                    </td>
                    <td class="px-3 py-2">
                      {{ child.status === 1 ? '启用' : '停用' }}
                    </td>
                  </tr>
                  <tr v-if="children.length === 0">
                    <td
                      class="px-3 py-10 text-center text-muted-foreground"
                      colspan="4"
                    >
                      暂无下级部门
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </TabsContent>

          <TabsContent value="logs" class="mt-3">
            <p class="py-10 text-center text-sm text-muted-foreground">
              操作记录暂未开通
            </p>
          </TabsContent>
        </Tabs>
      </template>

      <div
        v-else
        class="flex flex-1 items-center justify-center text-sm text-muted-foreground"
      >
        {{ loading ? '加载中…' : '选择左侧部门查看详情' }}
      </div>
    </div>

    <EditModal
      v-model:visible="editModalVisible"
      :data="editModalData"
      @success="loadTree(selectedId)"
    />
  </ColPage>
</template>
