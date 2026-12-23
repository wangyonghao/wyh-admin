<script lang="ts" setup>
import { Flow } from '@wyh/ui/flow';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'FlowPage' });

const codes = {
  sequence: exampleCode(`
import { Flow } from '@wyh/ui/flow';

<Flow :padding="{ x: 8, y: 16 }">
  <Flow.Node>Step 1</Flow.Node>
  <Flow.Node>Step 2</Flow.Node>
  <Flow.Node>Step 3</Flow.Node>
</Flow>
`),
  parallel: exampleCode(`
<Flow :padding="{ x: 8, y: 16 }">
  <Flow.Node>Start</Flow.Node>
  <Flow.Parallel>
    <Flow.List>
      <Flow.Node>Branch A1</Flow.Node>
      <Flow.Node>Branch A2</Flow.Node>
    </Flow.List>
    <Flow.Node>Branch B</Flow.Node>
    <Flow.Node>Branch C</Flow.Node>
  </Flow.Parallel>
  <Flow.Node>End</Flow.Node>
</Flow>
`),
  vertical: exampleCode(`
<Flow orientation="vertical" align="center" :padding="{ x: 8, y: 16 }">
  <Flow.Node>Start</Flow.Node>
  <Flow.Parallel>
    <Flow.Node>Branch A</Flow.Node>
    <Flow.Node>Branch B</Flow.Node>
    <Flow.Node>Branch C</Flow.Node>
  </Flow.Parallel>
  <Flow.Node>End</Flow.Node>
</Flow>
`),
  custom: exampleCode(`
<Flow align="center" :padding="{ x: 8, y: 16 }">
  <Flow.Node as-child>
    <li class="bg-border size-4 rounded-full" />
  </Flow.Node>
  <Flow.Node as-child>
    <li class="bg-primary text-primary-foreground rounded-lg px-3 py-2 font-medium">
      my-worker
    </li>
  </Flow.Node>
  <Flow.Node as-child>
    <li class="bg-card ring-border rounded-md px-3 py-6 shadow-sm ring-1">
      Taller node
    </li>
  </Flow.Node>
</Flow>
`),
  complex: exampleCode(`
<Flow :padding="{ x: 8, y: 16 }">
  <Flow.Parallel>
    <Flow.Node>HTTP Trigger</Flow.Node>
    <Flow.Node>Cron Trigger</Flow.Node>
  </Flow.Parallel>
  <Flow.Node>Process Request</Flow.Node>
  <Flow.Parallel>
    <Flow.Node>Log Analytics</Flow.Node>
    <Flow.Node>Update Cache</Flow.Node>
    <Flow.Node>Send Notification</Flow.Node>
  </Flow.Parallel>
  <Flow.Node>Complete</Flow.Node>
</Flow>
`),
  anchor: exampleCode(`
<Flow :padding="{ x: 8, y: 16 }">
  <Flow.Node>Load balancer</Flow.Node>
  <Flow.Node as-child>
    <li class="bg-card ring-border rounded-lg shadow-none ring-1">
      <Flow.Anchor type="end">
        <div>my-worker</div>
      </Flow.Anchor>
      <Flow.Anchor type="start">
        <div>Bindings 2</div>
      </Flow.Anchor>
    </li>
  </Flow.Node>
  <Flow.Parallel>
    <Flow.Node>DATABASE</Flow.Node>
    <Flow.Node>OTHER_SERVICE</Flow.Node>
  </Flow.Parallel>
</Flow>
`),
  pan: exampleCode(`
<Flow class="h-48 rounded-lg border" :padding="{ x: 16, y: 24 }">
  <Flow.Node>Start</Flow.Node>
  <Flow.Node>Authenticate</Flow.Node>
  <Flow.Node>Validate</Flow.Node>
  <Flow.Node>Transform</Flow.Node>
  <Flow.Node>Process</Flow.Node>
  <Flow.Node>Store</Flow.Node>
  <Flow.Node>Notify</Flow.Node>
  <Flow.Node>Log</Flow.Node>
  <Flow.Node>Complete</Flow.Node>
  <Flow.Node>End</Flow.Node>
</Flow>
`),
  disabled: exampleCode(`
<Flow :padding="{ x: 8, y: 16 }">
  <Flow.Node>Request</Flow.Node>
  <Flow.Parallel>
    <Flow.Node>Primary Handler</Flow.Node>
    <Flow.Node disabled>Backup Handler (disabled)</Flow.Node>
  </Flow.Parallel>
  <Flow.Node>Response</Flow.Node>
</Flow>
`),
  alignEnd: exampleCode(`
<Flow :padding="{ x: 8, y: 16 }">
  <Flow.Node>Start</Flow.Node>
  <Flow.Parallel align="end">
    <Flow.Node>Short</Flow.Node>
    <Flow.Node>Medium Length</Flow.Node>
    <Flow.Node>Very Long Node Name</Flow.Node>
  </Flow.Parallel>
  <Flow.Node>End</Flow.Node>
</Flow>
`),
  nested: exampleCode(`
<Flow :padding="{ x: 8, y: 16 }">
  <Flow.Parallel>
    <Flow.List>
      <Flow.Node>Client Users</Flow.Node>
      <Flow.Node>Engineering Team Access</Flow.Node>
    </Flow.List>
    <Flow.List>
      <Flow.Parallel>
        <Flow.Node>All Authenticated Users</Flow.Node>
        <Flow.Node>Client Users</Flow.Node>
        <Flow.Node>Site Users</Flow.Node>
      </Flow.Parallel>
      <Flow.Node>Contractor Access</Flow.Node>
    </Flow.List>
  </Flow.Parallel>
  <Flow.Node>Destinations</Flow.Node>
</Flow>
`),
};
</script>

<template>
  <DemoPage
    title="Flow"
    description="有向流程图。Flow 做容器，Flow.Node 是步骤，Flow.Parallel 做并行分支，Flow.List 把一段顺序步骤收成一条分支。图画超出容器时可拖动画布或滚轮平移。"
    import-path="import { Flow } from '@wyh/ui/flow';"
  >
    <DemoSection
      title="顺序"
      :code="codes.sequence"
    >
      <Flow :padding="{ x: 8, y: 16 }">
        <Flow.Node>Step 1</Flow.Node>
        <Flow.Node>Step 2</Flow.Node>
        <Flow.Node>Step 3</Flow.Node>
      </Flow>
    </DemoSection>

    <DemoSection
      title="并行分支"
      :code="codes.parallel"
    >
      <Flow :padding="{ x: 8, y: 16 }">
        <Flow.Node>Start</Flow.Node>
        <Flow.Parallel>
          <Flow.List>
            <Flow.Node>Branch A1</Flow.Node>
            <Flow.Node>Branch A2</Flow.Node>
          </Flow.List>
          <Flow.Node>Branch B</Flow.Node>
          <Flow.Node>Branch C</Flow.Node>
        </Flow.Parallel>
        <Flow.Node>End</Flow.Node>
      </Flow>
    </DemoSection>

    <DemoSection
      title="纵向"
      :code="codes.vertical"
    >
      <Flow
        orientation="vertical"
        align="center"
        :padding="{ x: 8, y: 16 }"
      >
        <Flow.Node>Start</Flow.Node>
        <Flow.Parallel>
          <Flow.Node>Branch A</Flow.Node>
          <Flow.Node>Branch B</Flow.Node>
          <Flow.Node>Branch C</Flow.Node>
        </Flow.Parallel>
        <Flow.Node>End</Flow.Node>
      </Flow>
    </DemoSection>

    <DemoSection
      title="自定义节点"
      :code="codes.custom"
    >
      <Flow
        align="center"
        :padding="{ x: 8, y: 16 }"
      >
        <Flow.Node as-child>
          <li class="bg-border size-4 rounded-full" />
        </Flow.Node>
        <Flow.Node as-child>
          <li class="bg-primary text-primary-foreground rounded-lg px-3 py-2 font-medium">
            my-worker
          </li>
        </Flow.Node>
        <Flow.Node as-child>
          <li class="bg-card ring-border rounded-md px-3 py-6 shadow-sm ring-1">
            Taller node
          </li>
        </Flow.Node>
      </Flow>
    </DemoSection>

    <DemoSection
      title="复杂流程"
      :code="codes.complex"
    >
      <Flow :padding="{ x: 8, y: 16 }">
        <Flow.Parallel>
          <Flow.Node>HTTP Trigger</Flow.Node>
          <Flow.Node>Cron Trigger</Flow.Node>
        </Flow.Parallel>
        <Flow.Node>Process Request</Flow.Node>
        <Flow.Parallel>
          <Flow.Node>Log Analytics</Flow.Node>
          <Flow.Node>Update Cache</Flow.Node>
          <Flow.Node>Send Notification</Flow.Node>
        </Flow.Parallel>
        <Flow.Node>Complete</Flow.Node>
      </Flow>
    </DemoSection>

    <DemoSection
      title="自定义锚点"
      :code="codes.anchor"
    >
      <Flow :padding="{ x: 8, y: 16 }">
        <Flow.Node>Load balancer</Flow.Node>
        <Flow.Node as-child>
          <li class="bg-card ring-border rounded-lg shadow-none ring-1">
            <Flow.Anchor type="end">
              <div class="text-muted-foreground flex h-10 items-center px-2.5">
                my-worker
              </div>
            </Flow.Anchor>
            <Flow.Anchor type="start">
              <div class="bg-background ring-border m-1.5 mt-0 rounded px-2 py-1.5 shadow-sm ring-1">
                Bindings
                <span class="text-muted-foreground ml-3 w-5">2</span>
              </div>
            </Flow.Anchor>
          </li>
        </Flow.Node>
        <Flow.Parallel>
          <Flow.Node>DATABASE</Flow.Node>
          <Flow.Node>OTHER_SERVICE</Flow.Node>
        </Flow.Parallel>
      </Flow>
    </DemoSection>

    <DemoSection
      title="平移"
      :code="codes.pan"
    >
      <Flow
        class="border-border h-48 rounded-lg border"
        :padding="{ x: 16, y: 24 }"
      >
        <Flow.Node>Start</Flow.Node>
        <Flow.Node>Authenticate</Flow.Node>
        <Flow.Node>Validate</Flow.Node>
        <Flow.Node>Transform</Flow.Node>
        <Flow.Node>Process</Flow.Node>
        <Flow.Node>Store</Flow.Node>
        <Flow.Node>Notify</Flow.Node>
        <Flow.Node>Log</Flow.Node>
        <Flow.Node>Complete</Flow.Node>
        <Flow.Node>End</Flow.Node>
      </Flow>
    </DemoSection>

    <DemoSection
      title="禁用节点"
      :code="codes.disabled"
    >
      <Flow :padding="{ x: 8, y: 16 }">
        <Flow.Node>Request</Flow.Node>
        <Flow.Parallel>
          <Flow.Node>Primary Handler</Flow.Node>
          <Flow.Node disabled>
            Backup Handler (disabled)
          </Flow.Node>
        </Flow.Parallel>
        <Flow.Node>Response</Flow.Node>
      </Flow>
    </DemoSection>

    <DemoSection
      title="并行右对齐"
      :code="codes.alignEnd"
    >
      <Flow :padding="{ x: 8, y: 16 }">
        <Flow.Node>Start</Flow.Node>
        <Flow.Parallel align="end">
          <Flow.Node>Short</Flow.Node>
          <Flow.Node>Medium Length</Flow.Node>
          <Flow.Node>Very Long Node Name</Flow.Node>
        </Flow.Parallel>
        <Flow.Node>End</Flow.Node>
      </Flow>
    </DemoSection>

    <DemoSection
      title="并行中的嵌套列表"
      :code="codes.nested"
    >
      <Flow :padding="{ x: 8, y: 16 }">
        <Flow.Parallel>
          <Flow.List>
            <Flow.Node>Client Users</Flow.Node>
            <Flow.Node>Engineering Team Access</Flow.Node>
          </Flow.List>
          <Flow.List>
            <Flow.Parallel>
              <Flow.Node>All Authenticated Users</Flow.Node>
              <Flow.Node>Client Users</Flow.Node>
              <Flow.Node>Site Users</Flow.Node>
            </Flow.Parallel>
            <Flow.Node>Contractor Access</Flow.Node>
          </Flow.List>
        </Flow.Parallel>
        <Flow.Node>Destinations</Flow.Node>
      </Flow>
    </DemoSection>
  </DemoPage>
</template>
