<script setup lang="ts">
import type {
  DepartmentMemberAddItem,
  DepartmentMemberResolveItem,
} from '#/api/system/department';

import { computed, ref } from 'vue';

import { useVbenModal } from '#/components/popup/modal';
import { departmentApi } from '#/api/system/department';
import { Badge } from '#/ui/badge';
import { Button } from '#/ui/button';
import { Textarea } from '#/ui/textarea';
import { toast } from '#/ui-patterns/toast';

const props = defineProps<{
  departmentId?: string;
  departmentName?: string;
}>();

const emit = defineEmits<{
  success: [];
}>();

const rawEmails = ref('');
const lastParsedText = ref('');
const resolved = ref<DepartmentMemberResolveItem[]>([]);
const choices = ref<Record<string, boolean>>({});
const resolving = ref(false);
const submitting = ref(false);

const title = computed(
  () => `添加成员到「${props.departmentName || '部门'}」`,
);

function parseEmails(text: string): string[] {
  return text
    .split(/[\s,;，；\n]+/)
    .map((item) => item.trim().toLowerCase())
    .filter(Boolean);
}

const emailCount = computed(() => parseEmails(rawEmails.value).length);

const isParsed = computed(
  () => lastParsedText.value !== '' && lastParsedText.value === rawEmails.value,
);

async function resolve(): Promise<boolean> {
  if (!props.departmentId) return false;
  const emails = parseEmails(rawEmails.value);
  if (emails.length === 0) {
    resolved.value = [];
    choices.value = {};
    lastParsedText.value = '';
    return false;
  }
  resolving.value = true;
  try {
    const rows = await departmentApi.resolveMembers(props.departmentId, emails);
    resolved.value = rows;
    const next: Record<string, boolean> = {};
    for (const row of rows) {
      next[row.email] = !(row.primaryDepartmentName && row.status === 'REGISTERED');
    }
    choices.value = next;
    lastParsedText.value = rawEmails.value;
    return true;
  } catch (error) {
    console.error(error);
    toast.error('解析邮箱失败');
    lastParsedText.value = '';
    return false;
  } finally {
    resolving.value = false;
  }
}

const actionable = computed(() =>
  resolved.value.filter(
    (row) => row.status === 'REGISTERED' || row.status === 'UNREGISTERED',
  ),
);

const addCount = computed(
  () => actionable.value.filter((row) => row.status === 'REGISTERED').length,
);
const inviteCount = computed(
  () => actionable.value.filter((row) => row.status === 'UNREGISTERED').length,
);

const confirmLabel = computed(() => {
  if (!isParsed.value) return '添加';
  if (addCount.value && inviteCount.value) {
    return `添加 ${addCount.value} 人，邀请 ${inviteCount.value}`;
  }
  if (inviteCount.value) return `邀请 ${inviteCount.value}`;
  if (addCount.value) return `添加 ${addCount.value} 人`;
  return '添加';
});

const [Modal, modalApi] = useVbenModal({
  class: 'w-[560px]',
  async onConfirm() {
    if (!props.departmentId || emailCount.value === 0 || submitting.value || resolving.value) {
      return;
    }
    if (!isParsed.value) {
      modalApi.lock();
      const ok = await resolve();
      modalApi.unlock();
      if (!ok) return;
      if (actionable.value.length === 0) {
        toast.error('没有可添加的成员');
      }
      return;
    }
    if (actionable.value.length === 0) {
      toast.error('没有可添加的成员');
      return;
    }
    submitting.value = true;
    modalApi.lock();
    try {
      const items: DepartmentMemberAddItem[] = actionable.value.map((row) => ({
        email: row.email,
        primary: choices.value[row.email] !== false,
      }));
      const result = await departmentApi.addMembers(props.departmentId, items);
      const parts = [];
      if (result.added) parts.push(`已添加 ${result.added} 人`);
      if (result.invited) {
        parts.push(`未注册 ${result.invited} 人暂未发出邀请（待开通）`);
      }
      toast.success(parts.join('，') || '已提交');
      emit('success');
      modalApi.close();
    } catch (error) {
      console.error(error);
      toast.error('添加失败');
      modalApi.unlock();
    } finally {
      submitting.value = false;
    }
  },
  onOpenChange(isOpen) {
    if (!isOpen) {
      rawEmails.value = '';
      lastParsedText.value = '';
      resolved.value = [];
      choices.value = {};
    }
  },
});

defineExpose({
  open() {
    modalApi.open();
  },
});
</script>

<template>
  <Modal
    :title="title"
    :confirm-text="confirmLabel"
    :confirm-disabled="emailCount === 0 || submitting || resolving"
  >
    <div class="grid gap-3">
      <Textarea
        v-model="rawEmails"
        :rows="4"
        placeholder="wang@example.com&#10;zhao@example.com"
      />
      <p class="text-xs text-muted-foreground">可粘贴多个邮箱，用逗号或换行分隔；点击「添加」后解析</p>
      <div v-if="resolving" class="text-sm text-muted-foreground">解析中…</div>
      <ul v-else-if="isParsed && resolved.length > 0" class="grid gap-3">
        <li
          v-for="row in resolved"
          :key="row.email"
          class="rounded-md border border-border px-3 py-2 text-sm"
        >
          <div class="flex items-center gap-2">
            <span class="font-medium">{{ row.email }}</span>
            <Badge
              v-if="row.status === 'REGISTERED'"
              appearance="dot"
              variant="success"
            >
              已注册
            </Badge>
            <Badge
              v-else-if="row.status === 'UNREGISTERED'"
              appearance="dot"
              variant="warning"
            >
              未注册
            </Badge>
            <Badge
              v-else-if="row.status === 'ALREADY_MEMBER'"
              appearance="dot"
              variant="secondary"
            >
              已是成员
            </Badge>
            <Badge
              v-else
              appearance="dot"
              variant="destructive"
            >
              无效
            </Badge>
          </div>
          <div
            v-if="row.status === 'REGISTERED' && !row.primaryDepartmentName"
            class="mt-2"
          >
            <Button
              type="button"
              size="sm"
              variant="ghost"
              class="h-7 px-2"
              @click="choices[row.email] = true"
            >
              设为主部门
            </Button>
          </div>
          <div
            v-else-if="row.status === 'REGISTERED' && row.primaryDepartmentName"
            class="mt-2 space-y-1 text-muted-foreground"
          >
            <p>主部门：{{ row.primaryDepartmentName }}</p>
            <label class="flex items-center gap-2">
              <select
                class="h-8 rounded-md border border-input bg-background px-2 text-foreground"
                :value="choices[row.email] === false ? 'part' : 'primary'"
                @change="
                  choices[row.email] =
                    ($event.target as HTMLSelectElement).value === 'primary'
                "
              >
                <option value="part">添加为兼职</option>
                <option value="primary">设为主部门</option>
              </select>
            </label>
          </div>
          <p
            v-else-if="row.status === 'UNREGISTERED'"
            class="mt-1 text-muted-foreground"
          >
            发送邀请，注册后加入
          </p>
        </li>
      </ul>
    </div>
  </Modal>
</template>
