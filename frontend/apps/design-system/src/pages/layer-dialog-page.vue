<script lang="ts" setup>
import { computed, ref, useId } from 'vue';

import { Button } from '@wyh/ui/button';
import { DropdownMenuItem } from '@wyh/ui/dropdown-menu';
import { Input } from '@wyh/ui/input';
import { LayerDialog } from '@wyh/ui/layer-dialog';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'LayerDialogPage' });

const hostname = ref('api.example.com');
const displayName = ref('Production API');
const query = ref('');
const workers = ['api-gateway', 'image-resize', 'auth-edge', 'cron-worker'];
const matches = computed(() =>
  workers.filter((worker) =>
    worker.toLowerCase().includes(query.value.trim().toLowerCase()),
  ),
);

const formId = useId();
const confirmation = ref('');
const workerName = 'example-worker';

const pending = ref(false);
const pendingOpen = ref(false);

const sizeOpen = ref(false);
const size = ref<'sm' | 'base' | 'lg' | 'xl'>('base');

function openAtSize(next: 'sm' | 'base' | 'lg' | 'xl') {
  size.value = next;
  sizeOpen.value = true;
}

function savePending() {
  pending.value = true;
  window.setTimeout(() => {
    pending.value = false;
    pendingOpen.value = false;
  }, 1500);
}

const codes = {
  info: exampleCode(`
import { LayerDialog } from '@wyh/ui/layer-dialog';

<LayerDialog.Root>
  <LayerDialog.Trigger>
    <Button>Open keyboard shortcuts</Button>
  </LayerDialog.Trigger>
  <LayerDialog.Content>
    <LayerDialog.Title>Keyboard shortcuts</LayerDialog.Title>
    <LayerDialog.Description>
      Browse available shortcuts without changing a setting.
    </LayerDialog.Description>
    <LayerDialog.Body>
      <!-- content -->
    </LayerDialog.Body>
  </LayerDialog.Content>
</LayerDialog.Root>
`),
  actions: exampleCode(`
<LayerDialog.Root>
  <LayerDialog.Trigger>
    <Button>Open settings</Button>
  </LayerDialog.Trigger>
  <LayerDialog.Content>
    <LayerDialog.Title>Configure custom hostname</LayerDialog.Title>
    <LayerDialog.Description>
      Route requests for this hostname to your Worker.
    </LayerDialog.Description>
    <LayerDialog.Body>
      <Input v-model="hostname" />
      <Input v-model="displayName" />
    </LayerDialog.Body>
    <LayerDialog.Actions>
      <LayerDialog.Action :disabled="!hostname || !displayName">
        Save hostname
      </LayerDialog.Action>
    </LayerDialog.Actions>
  </LayerDialog.Content>
</LayerDialog.Root>
`),
  form: exampleCode(`
<LayerDialog.Root>
  <LayerDialog.Trigger>
    <Button>Create deployment</Button>
  </LayerDialog.Trigger>
  <LayerDialog.Content>
    <LayerDialog.Title>Create deployment</LayerDialog.Title>
    <LayerDialog.Body>
      <form :id="formId" @submit.prevent>
        <Input name="serviceName" required />
        <Input name="compatibilityDate" type="date" required />
      </form>
    </LayerDialog.Body>
    <LayerDialog.Actions dismiss-label="Cancel">
      <LayerDialog.Action type="submit" :form="formId">
        Create deployment
      </LayerDialog.Action>
    </LayerDialog.Actions>
  </LayerDialog.Content>
</LayerDialog.Root>
`),
  search: exampleCode(`
<LayerDialog.Root>
  <LayerDialog.Trigger>
    <Button>Choose a Worker</Button>
  </LayerDialog.Trigger>
  <LayerDialog.Content>
    <LayerDialog.Title>Choose a Worker</LayerDialog.Title>
    <LayerDialog.Body>
      <Input v-model="query" type="search" placeholder="Search Workers" />
      <ul>
        <li v-for="worker in matches" :key="worker">{{ worker }}</li>
      </ul>
    </LayerDialog.Body>
  </LayerDialog.Content>
</LayerDialog.Root>
`),
  separator: exampleCode(`
<LayerDialog.Root>
  <LayerDialog.Trigger>
    <Button>Review deployment</Button>
  </LayerDialog.Trigger>
  <LayerDialog.Content>
    <LayerDialog.Title>Deployment summary</LayerDialog.Title>
    <LayerDialog.Body>
      <p>production-api will deploy to the global network.</p>
      <LayerDialog.Separator />
      <p>The deployment uses compatibility date 2026-10-26.</p>
    </LayerDialog.Body>
    <LayerDialog.Actions>
      <LayerDialog.Action>Deploy</LayerDialog.Action>
    </LayerDialog.Actions>
  </LayerDialog.Content>
</LayerDialog.Root>
`),
  split: exampleCode(`
<LayerDialog.Actions>
  <LayerDialog.Action menu-label="Save options">
    Save and deploy
    <template #menu>
      <DropdownMenuItem>Save as draft</DropdownMenuItem>
    </template>
  </LayerDialog.Action>
</LayerDialog.Actions>
`),
  alert: exampleCode(`
<LayerDialog.Alert>
  <LayerDialog.Trigger>
    <Button variant="outline">Delete Worker</Button>
  </LayerDialog.Trigger>
  <LayerDialog.Content>
    <LayerDialog.Title>Delete Worker</LayerDialog.Title>
    <LayerDialog.Description>
      Deleting {{ workerName }} is permanent.
    </LayerDialog.Description>
    <LayerDialog.Body>
      <Input v-model="confirmation" :placeholder="workerName" />
    </LayerDialog.Body>
    <LayerDialog.Actions>
      <LayerDialog.Action
        variant="destructive"
        :disabled="confirmation !== workerName"
      >
        Delete Worker
      </LayerDialog.Action>
    </LayerDialog.Actions>
  </LayerDialog.Content>
</LayerDialog.Alert>
`),
  nested: exampleCode(`
<LayerDialog.Root>
  <LayerDialog.Content>
    <LayerDialog.Title>Configure route</LayerDialog.Title>
    <LayerDialog.Body>
      <LayerDialog.Root>
        <LayerDialog.Trigger>
          <Button variant="outline">Choose Worker</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Choose a Worker</LayerDialog.Title>
          <LayerDialog.Actions>
            <LayerDialog.Action>Use Worker</LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </LayerDialog.Body>
    <LayerDialog.Actions>
      <LayerDialog.Action>Save route</LayerDialog.Action>
    </LayerDialog.Actions>
  </LayerDialog.Content>
</LayerDialog.Root>
`),
  pending: exampleCode(`
<LayerDialog.Root
  v-model:open="pendingOpen"
  :dismiss-disabled="pending"
>
  <LayerDialog.Trigger>
    <Button>Save a setting</Button>
  </LayerDialog.Trigger>
  <LayerDialog.Content>
    <LayerDialog.Title>Save a setting</LayerDialog.Title>
    <LayerDialog.Actions>
      <LayerDialog.Action :loading="pending" @click="savePending">
        Save changes
      </LayerDialog.Action>
    </LayerDialog.Actions>
  </LayerDialog.Content>
</LayerDialog.Root>
`),
  size: exampleCode(`
<LayerDialog.Root v-model:open="sizeOpen">
  <LayerDialog.Content :size="size">
    <LayerDialog.Title>Review deployment configuration</LayerDialog.Title>
    <LayerDialog.Body>
      <Input default-value="production-api" />
    </LayerDialog.Body>
    <LayerDialog.Actions>
      <LayerDialog.Action>Create deployment</LayerDialog.Action>
    </LayerDialog.Actions>
  </LayerDialog.Content>
</LayerDialog.Root>
`),
};
</script>

<template>
  <DemoPage
    title="LayerDialog"
    description="分层对话框。桌面居中，移动端是底部抽屉。Content 必须包含 Title 和 Body；有 Actions 时用页脚确认，没有 Actions 时标题栏显示关闭按钮。"
    import-path="import { LayerDialog } from '@wyh/ui/layer-dialog';"
  >
    <DemoSection
      title="信息对话框"
      :code="codes.info"
    >
      <LayerDialog.Root>
        <LayerDialog.Trigger>
          <Button>Open keyboard shortcuts</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Keyboard shortcuts</LayerDialog.Title>
          <LayerDialog.Description>
            Browse available shortcuts without changing a setting.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <div class="flex flex-col gap-5">
              <div class="border-kumo-line text-kumo-subtle rounded-lg border p-4">
                Navigation and command shortcuts
              </div>
              <p class="text-kumo-subtle text-sm">
                The title frame stays visible and receives a divider once content
                scrolls.
              </p>
              <div class="h-96" />
            </div>
          </LayerDialog.Body>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>

    <DemoSection
      title="标准操作"
      :code="codes.actions"
    >
      <LayerDialog.Root>
        <LayerDialog.Trigger>
          <Button>Open settings</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Configure custom hostname</LayerDialog.Title>
          <LayerDialog.Description>
            Route requests for this hostname to your Worker.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <div class="flex flex-col gap-5">
              <label class="flex flex-col gap-2 text-sm">
                Hostname
                <Input v-model="hostname" />
              </label>
              <label class="flex flex-col gap-2 text-sm">
                Display name
                <Input v-model="displayName" />
              </label>
            </div>
          </LayerDialog.Body>
          <LayerDialog.Actions>
            <LayerDialog.Action :disabled="!hostname || !displayName">
              Save hostname
            </LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>

    <DemoSection
      title="原生表单"
      :code="codes.form"
    >
      <LayerDialog.Root>
        <LayerDialog.Trigger>
          <Button>Create deployment</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Create deployment</LayerDialog.Title>
          <LayerDialog.Description>
            The browser owns the form’s native validation and submission state.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <form
              :id="formId"
              class="flex flex-col gap-5"
              @submit.prevent
            >
              <label class="flex flex-col gap-2 text-sm">
                Service name
                <Input
                  name="serviceName"
                  placeholder="production-api"
                  required
                />
              </label>
              <label class="flex flex-col gap-2 text-sm">
                Compatibility date
                <Input
                  name="compatibilityDate"
                  type="date"
                  required
                />
              </label>
            </form>
          </LayerDialog.Body>
          <LayerDialog.Actions dismiss-label="Cancel">
            <LayerDialog.Action
              type="submit"
              :form="formId"
            >
              Create deployment
            </LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>

    <DemoSection
      title="搜索选择"
      :code="codes.search"
    >
      <LayerDialog.Root>
        <LayerDialog.Trigger>
          <Button>Choose a Worker</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Choose a Worker</LayerDialog.Title>
          <LayerDialog.Description>
            Select the Worker that handles requests for this route.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <div class="flex flex-col gap-3">
              <Input
                v-model="query"
                aria-label="Search Workers"
                placeholder="Search Workers"
                type="search"
              />
              <ul
                v-if="matches.length > 0"
                class="divide-kumo-hairline border-kumo-hairline flex flex-col divide-y rounded-lg border"
              >
                <li
                  v-for="worker in matches"
                  :key="worker"
                  class="text-kumo-default px-3 py-2"
                >
                  {{ worker }}
                </li>
              </ul>
              <p
                v-else
                class="text-kumo-subtle text-sm"
              >
                No Workers match “{{ query }}”.
              </p>
            </div>
          </LayerDialog.Body>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>

    <DemoSection
      title="分隔内容"
      :code="codes.separator"
    >
      <LayerDialog.Root>
        <LayerDialog.Trigger>
          <Button>Review deployment</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Deployment summary</LayerDialog.Title>
          <LayerDialog.Description>
            Review the configuration before deploying.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <p class="text-kumo-subtle text-sm">
              production-api will deploy to the global network.
            </p>
            <LayerDialog.Separator />
            <p class="text-kumo-subtle text-sm">
              The deployment uses compatibility date 2026-10-26.
            </p>
          </LayerDialog.Body>
          <LayerDialog.Actions>
            <LayerDialog.Action>Deploy</LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>

    <DemoSection
      title="拆分操作"
      :code="codes.split"
    >
      <LayerDialog.Root>
        <LayerDialog.Trigger>
          <Button>Edit deployment</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Save deployment</LayerDialog.Title>
          <LayerDialog.Description>
            Deploy these changes now, or keep them as a draft.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <p class="text-kumo-subtle text-sm">
              The alternate save outcome lives in the split-button menu.
            </p>
          </LayerDialog.Body>
          <LayerDialog.Actions>
            <LayerDialog.Action menu-label="Save options">
              Save and deploy
              <template #menu>
                <DropdownMenuItem>Save as draft</DropdownMenuItem>
              </template>
            </LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>

    <DemoSection
      title="确认删除"
      :code="codes.alert"
    >
      <LayerDialog.Alert>
        <LayerDialog.Trigger>
          <Button variant="outline">Delete Worker</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Delete Worker</LayerDialog.Title>
          <LayerDialog.Description>
            Deleting
            <strong class="text-kumo-default font-medium">{{ workerName }}</strong>
            is permanent.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <div class="flex flex-col gap-5">
              <p class="text-kumo-subtle text-sm">
                This deletes the Worker, deployments, and configuration.
              </p>
              <label class="flex flex-col gap-2 text-sm">
                Type {{ workerName }} to confirm
                <Input
                  v-model="confirmation"
                  :placeholder="workerName"
                />
              </label>
            </div>
          </LayerDialog.Body>
          <LayerDialog.Actions>
            <LayerDialog.Action
              variant="destructive"
              :disabled="confirmation !== workerName"
            >
              Delete Worker
            </LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Alert>
    </DemoSection>

    <DemoSection
      title="嵌套对话框"
      :code="codes.nested"
    >
      <LayerDialog.Root>
        <LayerDialog.Trigger>
          <Button>Configure route</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Configure route</LayerDialog.Title>
          <LayerDialog.Description>
            Nested dialogs keep an independent backdrop.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <div class="flex flex-col gap-4">
              <p class="text-kumo-subtle text-sm">
                Open a second dialog without closing this one.
              </p>
              <LayerDialog.Root>
                <LayerDialog.Trigger>
                  <Button variant="outline">Choose Worker</Button>
                </LayerDialog.Trigger>
                <LayerDialog.Content>
                  <LayerDialog.Title>Choose a Worker</LayerDialog.Title>
                  <LayerDialog.Body>
                    <p class="text-kumo-subtle text-sm">
                      api-gateway handles requests for this route.
                    </p>
                  </LayerDialog.Body>
                  <LayerDialog.Actions>
                    <LayerDialog.Action>Use Worker</LayerDialog.Action>
                  </LayerDialog.Actions>
                </LayerDialog.Content>
              </LayerDialog.Root>
            </div>
          </LayerDialog.Body>
          <LayerDialog.Actions>
            <LayerDialog.Action>Save route</LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>

    <DemoSection
      title="进行中"
      :code="codes.pending"
    >
      <LayerDialog.Root
        v-model:open="pendingOpen"
        :dismiss-disabled="pending"
      >
        <LayerDialog.Trigger>
          <Button>Save a setting</Button>
        </LayerDialog.Trigger>
        <LayerDialog.Content>
          <LayerDialog.Title>Save a setting</LayerDialog.Title>
          <LayerDialog.Description>
            While saving, Close, Escape, and backdrop dismissals are blocked.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <p class="text-kumo-subtle text-sm">
              Programmatic closes still work after a successful save.
            </p>
          </LayerDialog.Body>
          <LayerDialog.Actions>
            <LayerDialog.Action
              :loading="pending"
              @click="savePending"
            >
              Save changes
            </LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>

    <DemoSection
      title="桌面宽度"
      :code="codes.size"
    >
      <div class="flex flex-wrap gap-2">
        <Button @click="openAtSize('sm')">Small</Button>
        <Button @click="openAtSize('base')">Default</Button>
        <Button @click="openAtSize('lg')">Large</Button>
        <Button @click="openAtSize('xl')">Extra large</Button>
      </div>
      <LayerDialog.Root v-model:open="sizeOpen">
        <LayerDialog.Content :size="size">
          <LayerDialog.Title>Review deployment configuration</LayerDialog.Title>
          <LayerDialog.Description>
            Confirm the service details before this deployment is created.
          </LayerDialog.Description>
          <LayerDialog.Body>
            <div class="grid gap-5 sm:grid-cols-2">
              <Input default-value="production-api" />
              <Input default-value="Production" />
            </div>
          </LayerDialog.Body>
          <LayerDialog.Actions>
            <LayerDialog.Action>Create deployment</LayerDialog.Action>
          </LayerDialog.Actions>
        </LayerDialog.Content>
      </LayerDialog.Root>
    </DemoSection>
  </DemoPage>
</template>
