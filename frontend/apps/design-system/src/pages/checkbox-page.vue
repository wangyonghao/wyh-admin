<script lang="ts" setup>
import { ref } from 'vue';

import { Checkbox } from '@wyh/ui/composed';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'CheckboxPage' });

const terms = ref(false);
const agreed = ref(true);
const selectAll = ref(false);
const remember = ref(false);
const preferences = ref<string[]>(['email']);
const products = ref<string[]>(['gateway']);
const hiddenLegend = ref<string[]>(['email']);
const customLegend = ref<string[]>(['email']);

const codes = {
  basic: exampleCode(`
import { Checkbox } from '@wyh/ui/composed';

<Checkbox
  v-model="terms"
  label="Accept terms and conditions"
/>
`),
  checked: exampleCode(`
<Checkbox v-model="agreed" label="I agree" />
`),
  indeterminate: exampleCode(`
<Checkbox
  v-model="selectAll"
  label="Select all"
  indeterminate
/>
`),
  labelFirst: exampleCode(`
<Checkbox
  v-model="remember"
  label="Remember me"
  :control-first="false"
/>
`),
  disabled: exampleCode(`
<Checkbox label="Disabled option" disabled />
`),
  error: exampleCode(`
<Checkbox label="Invalid option" variant="error" />
`),
  group: exampleCode(`
<Checkbox.Group
  v-model="preferences"
  legend="Email preferences"
  description="Choose how you'd like to receive updates"
>
  <Checkbox.Item value="email" label="Email notifications" />
  <Checkbox.Item value="sms" label="SMS notifications" />
  <Checkbox.Item value="push" label="Push notifications" />
</Checkbox.Group>
`),
  groupError: exampleCode(`
<Checkbox.Group
  legend="Required preferences"
  error="Please select at least one notification method"
  :model-value="[]"
>
  <Checkbox.Item value="email" label="Email" variant="error" />
  <Checkbox.Item value="sms" label="SMS" variant="error" />
</Checkbox.Group>
`),
  card: exampleCode(`
<Checkbox.Group
  v-model="products"
  legend="Where should this profile scan?"
  appearance="card"
>
  <Checkbox.Item
    value="gateway"
    label="Web traffic"
    description="Uploads and downloads through Gateway HTTP policies."
  />
  <Checkbox.Item
    value="ai"
    label="AI prompts"
    description="Prompts sent to AI apps, and the responses they return."
  />
</Checkbox.Group>
`),
  cardHorizontal: exampleCode(`
<Checkbox.Group
  v-model="products"
  legend="Where should this profile scan?"
  appearance="card"
  orientation="horizontal"
>
  <Checkbox.Item
    value="gateway"
    label="Web traffic"
    description="Uploads and downloads through Gateway HTTP policies."
  />
  <Checkbox.Item
    value="ai"
    label="AI prompts"
    description="Prompts sent to AI apps, and the responses they return."
  />
</Checkbox.Group>
`),
  legendHidden: exampleCode(`
<Checkbox.Group v-model="hiddenLegend">
  <template #legend>
    <Checkbox.Legend class="sr-only">
      Notification preferences
    </Checkbox.Legend>
  </template>
  <Checkbox.Item value="email" label="Email notifications" />
  <Checkbox.Item value="sms" label="SMS notifications" />
</Checkbox.Group>
`),
  legendCustom: exampleCode(`
<Checkbox.Group v-model="customLegend">
  <template #legend>
    <Checkbox.Legend class="text-sm font-normal text-kumo-subtle">
      Notification preferences
    </Checkbox.Legend>
  </template>
  <Checkbox.Item value="email" label="Email notifications" />
  <Checkbox.Item value="sms" label="SMS notifications" />
</Checkbox.Group>
`),
};
</script>

<template>
  <DemoPage
    title="Checkbox"
    description="带标签的复选框。支持分组、卡片外观、错误态和半选。"
    import-path="import { Checkbox } from '@wyh/ui/composed';"
  >
    <DemoSection
      title="默认"
      :code="codes.basic"
    >
      <Checkbox
        v-model="terms"
        label="Accept terms and conditions"
      />
    </DemoSection>

    <DemoSection
      title="已选中"
      :code="codes.checked"
    >
      <Checkbox
        v-model="agreed"
        label="I agree"
      />
    </DemoSection>

    <DemoSection
      title="半选"
      :code="codes.indeterminate"
    >
      <Checkbox
        v-model="selectAll"
        label="Select all"
        indeterminate
      />
    </DemoSection>

    <DemoSection
      title="标签在前"
      :code="codes.labelFirst"
    >
      <Checkbox
        v-model="remember"
        label="Remember me"
        :control-first="false"
      />
    </DemoSection>

    <DemoSection
      title="禁用"
      :code="codes.disabled"
    >
      <Checkbox
        label="Disabled option"
        disabled
      />
    </DemoSection>

    <DemoSection
      title="错误"
      :code="codes.error"
    >
      <Checkbox
        label="Invalid option"
        variant="error"
      />
    </DemoSection>

    <DemoSection
      title="分组"
      :code="codes.group"
    >
      <Checkbox.Group
        v-model="preferences"
        legend="Email preferences"
        description="Choose how you'd like to receive updates"
      >
        <Checkbox.Item
          value="email"
          label="Email notifications"
        />
        <Checkbox.Item
          value="sms"
          label="SMS notifications"
        />
        <Checkbox.Item
          value="push"
          label="Push notifications"
        />
      </Checkbox.Group>
    </DemoSection>

    <DemoSection
      title="分组错误"
      :code="codes.groupError"
    >
      <Checkbox.Group
        legend="Required preferences"
        error="Please select at least one notification method"
        :model-value="[]"
      >
        <Checkbox.Item
          value="email"
          label="Email"
          variant="error"
        />
        <Checkbox.Item
          value="sms"
          label="SMS"
          variant="error"
        />
      </Checkbox.Group>
    </DemoSection>

    <DemoSection
      title="卡片"
      :code="codes.card"
    >
      <Checkbox.Group
        v-model="products"
        legend="Where should this profile scan?"
        appearance="card"
      >
        <Checkbox.Item
          value="gateway"
          label="Web traffic"
          description="Uploads and downloads through Gateway HTTP policies."
        />
        <Checkbox.Item
          value="ai"
          label="AI prompts"
          description="Prompts sent to AI apps, and the responses they return."
        />
        <Checkbox.Item
          value="casb"
          label="SaaS and cloud storage"
          description="Files stored in connected apps and cloud accounts."
        />
        <Checkbox.Item
          value="email"
          label="Outbound email"
          description="Email leaving your organization."
        />
      </Checkbox.Group>
    </DemoSection>

    <DemoSection
      title="卡片（横向）"
      :code="codes.cardHorizontal"
    >
      <Checkbox.Group
        v-model="products"
        legend="Where should this profile scan?"
        appearance="card"
        orientation="horizontal"
      >
        <Checkbox.Item
          value="gateway"
          label="Web traffic"
          description="Uploads and downloads through Gateway HTTP policies."
        />
        <Checkbox.Item
          value="ai"
          label="AI prompts"
          description="Prompts sent to AI apps, and the responses they return."
        />
        <Checkbox.Item
          value="casb"
          label="SaaS and cloud storage"
          description="Files stored in connected apps and cloud accounts."
        />
        <Checkbox.Item
          value="email"
          label="Outbound email"
          description="Email leaving your organization."
        />
      </Checkbox.Group>
    </DemoSection>

    <DemoSection
      title="隐藏图例"
      :code="codes.legendHidden"
    >
<Checkbox.Group v-model="hiddenLegend">
  <template #legend>
    <Checkbox.Legend class="sr-only">
      Notification preferences
    </Checkbox.Legend>
  </template>
  <Checkbox.Item
    value="email"
    label="Email notifications"
  />
  <Checkbox.Item
    value="sms"
    label="SMS notifications"
  />
  <Checkbox.Item
    value="push"
    label="Push notifications"
  />
</Checkbox.Group>
    </DemoSection>

    <DemoSection
      title="自定义图例"
      :code="codes.legendCustom"
    >
<Checkbox.Group v-model="customLegend">
  <template #legend>
    <Checkbox.Legend class="text-kumo-subtle text-sm font-normal">
      Notification preferences
    </Checkbox.Legend>
  </template>
  <Checkbox.Item
    value="email"
    label="Email notifications"
  />
  <Checkbox.Item
    value="sms"
    label="SMS notifications"
  />
  <Checkbox.Item
    value="push"
    label="Push notifications"
  />
</Checkbox.Group>
    </DemoSection>
  </DemoPage>
</template>
