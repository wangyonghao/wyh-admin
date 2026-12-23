<script lang="ts" setup>
import { computed, ref } from 'vue';

import { Badge } from '@wyh/ui/badge';
import { Button } from '@wyh/ui/button';
import { Input } from '@wyh/ui/input';
import { LayerCard } from '@wyh/ui/layer-card';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'LayerCardPage' });

type StatusFilter = 'all' | '2xx' | '3xx' | '4xx' | '5xx';

const origins = [
  { origin: 'challenges.cloudflare.com', s2xx: 1, s4xx: 0, duration: '95.4ms' },
  { origin: 'api.example.com', s2xx: 42, s4xx: 3, duration: '128.1ms' },
  { origin: 'Unknown', s2xx: 19, s4xx: 7, duration: '463.7ms' },
];

const filter = ref<StatusFilter>('all');
const search = ref('');

const filtered = computed(() =>
  origins.filter((row) => {
    if (filter.value === '2xx' && row.s2xx === 0) return false;
    if (filter.value === '4xx' && row.s4xx === 0) return false;
    if (filter.value === '3xx' || filter.value === '5xx') return false;
    if (
      search.value &&
      !row.origin.toLowerCase().includes(search.value.toLowerCase())
    ) {
      return false;
    }
    return true;
  }),
);

const filters: StatusFilter[] = ['all', '2xx', '3xx', '4xx', '5xx'];

const codes = {
  default: exampleCode(`
import { LayerCard } from '@wyh/ui/layer-card';

<LayerCard class="w-[250px]">
  <LayerCard.Secondary class="flex items-center justify-between">
    <div>Next Steps</div>
    <Button variant="ghost" size="sm" aria-label="Go to next steps">→</Button>
  </LayerCard.Secondary>
  <LayerCard.Primary>Get started with Kumo</LayerCard.Primary>
</LayerCard>
`),
  basic: exampleCode(`
<LayerCard class="w-[250px]">
  <LayerCard.Secondary>Getting Started</LayerCard.Secondary>
  <LayerCard.Primary>
    <p class="text-kumo-subtle text-sm">Quick start guide for new users</p>
  </LayerCard.Primary>
</LayerCard>
`),
  surface: exampleCode(`
<LayerCard class="w-[250px] p-4">
  <p class="text-kumo-subtle text-sm">Quick start guide for new users</p>
</LayerCard>
`),
  multiple: exampleCode(`
<div class="flex flex-wrap gap-4">
  <LayerCard class="w-[200px]">
    <LayerCard.Secondary>Components</LayerCard.Secondary>
    <LayerCard.Primary>
      <p class="text-sm">Browse all components</p>
    </LayerCard.Primary>
  </LayerCard>
  <LayerCard class="w-[200px]">
    <LayerCard.Secondary>Examples</LayerCard.Secondary>
    <LayerCard.Primary>
      <p class="text-sm">View code examples</p>
    </LayerCard.Primary>
  </LayerCard>
</div>
`),
  toolbar: exampleCode(`
<LayerCard class="w-full max-w-[540px]">
  <LayerCard.Secondary>Subrequests</LayerCard.Secondary>
  <LayerCard.Primary>
    <div class="mb-2 flex items-center gap-3">
      <Input v-model="search" placeholder="Filter origins…" />
      <Button
        v-for="item in filters"
        :key="item"
        size="sm"
        :variant="filter === item ? 'default' : 'outline'"
        @click="filter = item"
      >
        {{ item === 'all' ? 'All' : item }}
      </Button>
    </div>
    <!-- table rows -->
  </LayerCard.Primary>
</LayerCard>
`),
  testIds: exampleCode(`
<LayerCard class="w-[250px]">
  <LayerCard.Secondary data-testid="card-header">
    Getting Started
  </LayerCard.Secondary>
  <LayerCard.Primary data-testid="card-body">
    <p class="text-kumo-subtle text-sm">Quick start guide for new users</p>
  </LayerCard.Primary>
</LayerCard>
`),
};
</script>

<template>
  <DemoPage
    title="LayerCard"
    description="分层卡片。直接往 LayerCard 里放内容是单层表面；用 LayerCard.Secondary 做标题行、LayerCard.Primary 做主体，会得到抬起的层叠效果。"
    import-path="import { LayerCard } from '@wyh/ui/layer-card';"
  >
    <DemoSection
      title="默认"
      :code="codes.default"
    >
      <LayerCard class="w-[250px]">
        <LayerCard.Secondary class="flex items-center justify-between">
          <div>Next Steps</div>
          <Button
            variant="ghost"
            size="sm"
            aria-label="Go to next steps"
          >
            →
          </Button>
        </LayerCard.Secondary>
        <LayerCard.Primary>Get started with Kumo</LayerCard.Primary>
      </LayerCard>
    </DemoSection>

    <DemoSection
      title="基础"
      :code="codes.basic"
    >
      <LayerCard class="w-[250px]">
        <LayerCard.Secondary>Getting Started</LayerCard.Secondary>
        <LayerCard.Primary>
          <p class="text-kumo-subtle text-sm">
            Quick start guide for new users
          </p>
        </LayerCard.Primary>
      </LayerCard>
    </DemoSection>

    <DemoSection
      title="表面样式"
      :code="codes.surface"
    >
      <LayerCard class="w-[250px] p-4">
        <p class="text-kumo-subtle text-sm">
          Quick start guide for new users
        </p>
      </LayerCard>
    </DemoSection>

    <DemoSection
      title="多卡片"
      :code="codes.multiple"
    >
      <div class="flex flex-wrap gap-4">
        <LayerCard class="w-[200px]">
          <LayerCard.Secondary>Components</LayerCard.Secondary>
          <LayerCard.Primary>
            <p class="text-sm">Browse all components</p>
          </LayerCard.Primary>
        </LayerCard>
        <LayerCard class="w-[200px]">
          <LayerCard.Secondary>Examples</LayerCard.Secondary>
          <LayerCard.Primary>
            <p class="text-sm">View code examples</p>
          </LayerCard.Primary>
        </LayerCard>
      </div>
    </DemoSection>

    <DemoSection
      title="筛选工具栏"
      :code="codes.toolbar"
    >
      <LayerCard class="w-full max-w-[540px]">
        <LayerCard.Secondary>Subrequests</LayerCard.Secondary>
        <LayerCard.Primary>
          <div class="mb-2 flex items-center gap-3">
            <Input
              v-model="search"
              placeholder="Filter origins…"
              aria-label="Filter origins"
              class="h-[26px] min-w-0 flex-1"
            />
            <div class="flex shrink-0 gap-1">
              <Button
                v-for="item in filters"
                :key="item"
                size="sm"
                :variant="filter === item ? 'default' : 'outline'"
                @click="filter = item"
              >
                {{ item === 'all' ? 'All' : item }}
              </Button>
            </div>
          </div>

          <div class="-mx-1 text-sm">
            <div
              class="border-kumo-fill text-kumo-subtle grid grid-cols-[1fr_auto_auto] gap-x-4 border-b px-1 pb-2 text-xs font-medium"
            >
              <span>Origin</span>
              <span class="w-28 text-right">Requests</span>
              <span class="w-20 text-right">Duration</span>
            </div>
            <div
              v-for="(row, index) in filtered"
              :key="row.origin"
              class="grid grid-cols-[1fr_auto_auto] items-center gap-x-4 px-1 py-2.5"
              :class="
                index < filtered.length - 1
                  ? 'border-kumo-hairline border-b'
                  : ''
              "
            >
              <span class="text-kumo-default truncate font-medium">
                {{ row.origin }}
              </span>
              <div class="flex w-28 items-center justify-end gap-1.5">
                <Badge
                  v-if="row.s2xx > 0"
                  variant="success"
                >
                  2xx {{ row.s2xx }}
                </Badge>
                <Badge
                  v-if="row.s4xx > 0"
                  variant="destructive"
                >
                  4xx {{ row.s4xx }}
                </Badge>
              </div>
              <span class="text-kumo-subtle w-20 text-right">
                {{ row.duration }}
              </span>
            </div>
          </div>

          <div class="border-kumo-fill text-kumo-subtle -mx-1 border-t pt-2 text-xs">
            Showing {{ filtered.length }} of {{ origins.length }}
          </div>
        </LayerCard.Primary>
      </LayerCard>
    </DemoSection>

    <DemoSection
      title="Test IDs"
      :code="codes.testIds"
    >
      <LayerCard class="w-[250px]">
        <LayerCard.Secondary data-testid="card-header">
          Getting Started
        </LayerCard.Secondary>
        <LayerCard.Primary data-testid="card-body">
          <p class="text-kumo-subtle text-sm">
            Quick start guide for new users
          </p>
        </LayerCard.Primary>
      </LayerCard>
    </DemoSection>
  </DemoPage>
</template>
