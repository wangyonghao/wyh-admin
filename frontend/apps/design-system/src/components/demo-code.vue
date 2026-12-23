<script lang="ts" setup>
import { ref } from 'vue';

import { Button } from '@wyh/ui/button';

defineOptions({ name: 'DemoCode' });

defineProps<{
  code: string;
}>();

const open = ref(false);
</script>

<template>
  <div class="flex flex-col gap-2">
    <Button
      type="button"
      variant="ghost"
      size="sm"
      class="text-muted-foreground h-8 self-start px-0"
      @click="open = !open"
    >
      {{ open ? '隐藏示例代码' : '查看示例代码' }}
    </Button>
    <pre
      v-if="open"
      class="bg-muted overflow-x-auto rounded-md p-3 text-xs leading-5"
    ><code>{{ code }}</code></pre>
  </div>
</template>
