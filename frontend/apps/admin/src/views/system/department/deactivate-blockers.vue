<script setup lang="ts">
import type { DepartmentDeactivateBlockers } from '#/api/system/department';

import { IconifyIcon } from '@vben/icons';

import { Button } from '#/ui/button';

defineProps<{
  blockers: DepartmentDeactivateBlockers;
}>();

const emit = defineEmits<{
  adjust: [];
  move: [];
}>();
</script>

<template>
  <div class="rounded-lg border border-border bg-muted/40 p-4">
    <div class="flex items-start gap-3">
      <IconifyIcon icon="lucide:lock" class="mt-0.5 size-5 text-muted-foreground" />
      <div class="grid flex-1 gap-3">
        <div>
          <h3 class="text-base font-semibold">
            暂时无法停用「{{ blockers.departmentName }}」
          </h3>
          <p class="mt-1 text-sm text-muted-foreground">
            先处理完下面事项，再回来停用
          </p>
        </div>
        <div
          v-if="blockers.directMemberCount > 0"
          class="flex flex-wrap items-center justify-between gap-2 rounded-md border border-border bg-background px-3 py-2"
        >
          <span class="text-sm">
            {{ blockers.directMemberCount }} 名直属成员（含兼职）
          </span>
          <Button type="button" size="sm" variant="secondary" @click="emit('adjust')">
            去调整部门
          </Button>
        </div>
        <div
          v-if="blockers.childCount > 0"
          class="flex flex-wrap items-center justify-between gap-2 rounded-md border border-border bg-background px-3 py-2"
        >
          <span class="text-sm">{{ blockers.childCount }} 个下级部门</span>
          <Button type="button" size="sm" variant="secondary" @click="emit('move')">
            去移动
          </Button>
        </div>
      </div>
    </div>
  </div>
</template>
