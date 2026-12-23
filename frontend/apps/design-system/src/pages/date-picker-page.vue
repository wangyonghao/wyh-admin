<script lang="ts" setup>
import { ref } from 'vue';

import { DatePicker } from '@wyh/ui/date-picker';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'DatePickerPage' });

const dateValue = ref<null | number | string>(null);
const dateTimeValue = ref<null | number | string>(null);
const rangeValue = ref<null | [number, number] | [string, string]>(null);
const dateTimeRangeValue = ref<null | [number, number] | [string, string]>(null);
const formatted = ref<null | string>(null);

function show(value: unknown) {
  if (value == null || value === '') return '（空）';
  return JSON.stringify(value);
}

const codes = {
  date: exampleCode(`
import { ref } from 'vue';
import { DatePicker } from '@wyh/ui/date-picker';

const dateValue = ref(null);
`),
  dateTemplate: exampleCode(`
<DatePicker
  v-model:value="dateValue"
  clearable
  placeholder="选择日期"
/>
`),
  datetime: exampleCode(`
<DatePicker
  v-model:value="dateTimeValue"
  type="datetime"
  clearable
  placeholder="选择日期时间"
/>
`),
  range: exampleCode(`
<DatePicker
  v-model:value="rangeValue"
  type="daterange"
  clearable
  placeholder="选择日期范围"
/>
`),
  datetimeRange: exampleCode(`
<DatePicker
  v-model:value="dateTimeRangeValue"
  type="datetimerange"
  clearable
  placeholder="选择日期时间范围"
/>
`),
  formatted: exampleCode(`
<DatePicker
  v-model:value="formatted"
  value-format="yyyy-MM-dd"
  clearable
  placeholder="yyyy-MM-dd"
/>
`),
};
</script>

<template>
  <DemoPage
    title="DatePicker"
    description="项目自有日期控件。没有 valueFormat 时回写时间戳；范围未选完或清除后是 null。"
    import-path="import { DatePicker } from '@wyh/ui/date-picker';"
  >
    <DemoSection
      title="日期"
      :code="`${codes.date}\n\n${codes.dateTemplate}`"
    >
      <DatePicker
        v-model:value="dateValue"
        class="max-w-xs"
        clearable
        placeholder="选择日期"
      />
      <p class="text-muted-foreground text-xs">
        当前值：{{ show(dateValue) }}
      </p>
    </DemoSection>

    <DemoSection
      title="日期时间"
      :code="codes.datetime"
    >
      <DatePicker
        v-model:value="dateTimeValue"
        class="max-w-xs"
        type="datetime"
        clearable
        placeholder="选择日期时间"
      />
      <p class="text-muted-foreground text-xs">
        当前值：{{ show(dateTimeValue) }}
      </p>
    </DemoSection>

    <DemoSection
      title="日期范围"
      :code="codes.range"
    >
      <DatePicker
        v-model:value="rangeValue"
        class="max-w-sm"
        type="daterange"
        clearable
        placeholder="选择日期范围"
      />
      <p class="text-muted-foreground text-xs">
        当前值：{{ show(rangeValue) }}
      </p>
    </DemoSection>

    <DemoSection
      title="日期时间范围"
      :code="codes.datetimeRange"
    >
      <DatePicker
        v-model:value="dateTimeRangeValue"
        class="max-w-md"
        type="datetimerange"
        clearable
        placeholder="选择日期时间范围"
      />
      <p class="text-muted-foreground text-xs">
        当前值：{{ show(dateTimeRangeValue) }}
      </p>
    </DemoSection>

    <DemoSection
      title="格式化字符串"
      :code="codes.formatted"
    >
      <DatePicker
        v-model:value="formatted"
        class="max-w-xs"
        value-format="yyyy-MM-dd"
        clearable
        placeholder="yyyy-MM-dd"
      />
      <p class="text-muted-foreground text-xs">
        当前值：{{ show(formatted) }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
