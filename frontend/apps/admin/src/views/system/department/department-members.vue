<script setup lang="ts">
import type { DepartmentMember, DepartmentResult } from '#/api/system/department';

import { onMounted, ref, watch } from 'vue';

import { IconifyIcon } from '@vben/icons';

import { departmentApi } from '#/api/system/department';
import { Badge } from '#/ui/badge';
import { Button } from '#/ui/button';
import { Checkbox } from '#/ui/checkbox';
import {
  ConfirmAction,
  type ConfirmActionExpose,
} from '#/ui-patterns/confirm-action';
import { ToolbarActions } from '#/ui-patterns/toolbar-actions';
import { toast } from '#/ui-patterns/toast';

import AddMembersModal from './add-members-modal.vue';

const props = defineProps<{
  department?: DepartmentResult;
}>();

const emit = defineEmits<{
  changed: [];
}>();

const includeChildren = ref(false);
const loading = ref(false);
const members = ref<DepartmentMember[]>([]);
const confirmAction = ref<ConfirmActionExpose | null>(null);
const addModal = ref<{ open: () => void } | null>(null);

async function load() {
  if (!props.department?.id) {
    members.value = [];
    return;
  }
  loading.value = true;
  try {
    members.value = await departmentApi.members(
      props.department.id,
      includeChildren.value,
    );
  } catch (error) {
    console.error(error);
    toast.error('加载成员失败');
  } finally {
    loading.value = false;
  }
}

async function removeMember(row: DepartmentMember) {
  if (!props.department?.id) return;
  const ok = await confirmAction.value?.ask({
    title: '移除成员',
    description: `确定将「${row.displayName || row.email}」移出该部门？`,
    tone: 'destructive',
  });
  if (!ok) return;
  try {
    await departmentApi.removeMembers(props.department.id, [row.userId]);
    toast.success('已移除');
    await load();
    emit('changed');
  } catch (error) {
    console.error(error);
    toast.error('移除失败');
  }
}

watch(
  () => [props.department?.id, includeChildren.value] as const,
  () => {
    void load();
  },
);

onMounted(() => {
  void load();
});

defineExpose({ reload: load });
</script>

<template>
  <div class="flex min-h-0 flex-1 flex-col gap-3">
    <ConfirmAction ref="confirmAction" />
    <div class="flex flex-wrap items-center gap-2">
      <ToolbarActions>
        <Button type="button" @click="addModal?.open()">
          <IconifyIcon icon="lucide:user-plus" class="mr-1 size-4" />
          添加成员
        </Button>
        <Button type="button" variant="secondary" disabled>
          调整部门
        </Button>
        <Button type="button" variant="secondary" disabled>
          导入
        </Button>
        <Button type="button" variant="secondary" disabled>
          导出
        </Button>
      </ToolbarActions>
      <label class="ml-auto flex items-center gap-2 text-sm">
        <Checkbox
          :model-value="includeChildren"
          @update:model-value="includeChildren = Boolean($event)"
        />
        含下级
      </label>
    </div>

    <div class="min-h-0 flex-1 overflow-auto rounded-md border border-border">
      <table class="w-full text-sm">
        <thead class="bg-muted/50 text-left text-muted-foreground">
          <tr>
            <th class="px-3 py-2 font-medium">姓名</th>
            <th class="px-3 py-2 font-medium">邮箱</th>
            <th class="px-3 py-2 font-medium">所在部门</th>
            <th class="px-3 py-2 font-medium">归属</th>
            <th class="px-3 py-2 font-medium">状态</th>
            <th class="px-3 py-2 font-medium">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="row in members"
            :key="row.userId"
            class="border-t border-border"
          >
            <td class="px-3 py-2">{{ row.displayName || '—' }}</td>
            <td class="px-3 py-2">{{ row.email || '—' }}</td>
            <td class="px-3 py-2">{{ row.departmentName || '—' }}</td>
            <td class="px-3 py-2">
              {{ row.primary ? '主部门' : '兼职' }}
            </td>
            <td class="px-3 py-2">
              <Badge
                appearance="dot"
                :variant="row.status === 'JOINED' ? 'success' : 'warning'"
              >
                {{ row.status === 'JOINED' ? '已加入' : '待注册' }}
              </Badge>
            </td>
            <td class="px-3 py-2">
              <button
                class="text-primary hover:underline"
                type="button"
                @click="removeMember(row)"
              >
                移除
              </button>
            </td>
          </tr>
          <tr v-if="!loading && members.length === 0">
            <td
              class="px-3 py-10 text-center text-muted-foreground"
              colspan="6"
            >
              暂无成员
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <AddMembersModal
      ref="addModal"
      :department-id="department?.id"
      :department-name="department?.name"
      @success="
        () => {
          load();
          emit('changed');
        }
      "
    />
  </div>
</template>
