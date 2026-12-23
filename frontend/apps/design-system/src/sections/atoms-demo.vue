<script lang="ts" setup>
import { ref } from 'vue';

import { Badge } from '@wyh/ui/badge';
import { Button } from '@wyh/ui/button';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@wyh/ui/card';
import { Checkbox } from '@wyh/ui/checkbox';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogTitle,
  DialogTrigger,
} from '@wyh/ui/dialog';
import { Input } from '@wyh/ui/input';
import { Label } from '@wyh/ui/label';
import { RadioGroup, RadioGroupItem } from '@wyh/ui/radio-group';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@wyh/ui/select';
import { Separator } from '@wyh/ui/separator';
import { Skeleton } from '@wyh/ui/skeleton';
import { Switch, type SwitchScalar } from '@wyh/ui/switch';
import { Textarea } from '@wyh/ui/textarea';

import DemoCode from '../components/demo-code.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'AtomsDemo' });

const name = ref('');
const note = ref('');
const agreed = ref(false);
const enabled = ref(true);
const bit = ref<SwitchScalar>(1);
const tone = ref('default');
const role = ref('editor');
const dialogOpen = ref(false);

const buttonVariants = [
  'default',
  'secondary',
  'outline',
  'destructive',
  'ghost',
  'link',
] as const;

const codes = {
  button: exampleCode(`
import { Button } from '@wyh/ui/button';

<Button>default</Button>
<Button variant="secondary">secondary</Button>
<Button variant="outline">outline</Button>
<Button size="sm">小号</Button>
<Button loading>提交中</Button>
`),
  input: exampleCode(`
import { Input } from '@wyh/ui/input';
import { Label } from '@wyh/ui/label';
import { Textarea } from '@wyh/ui/textarea';

<Label for="name">Input</Label>
<Input id="name" v-model="name" placeholder="名称" />
<Label for="note">Textarea</Label>
<Textarea id="note" v-model="note" placeholder="备注" />
`),
  select: exampleCode(`
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@wyh/ui/select';

<Select v-model="role">
  <SelectTrigger class="w-56">
    <SelectValue placeholder="选择角色" />
  </SelectTrigger>
  <SelectContent>
    <SelectItem value="viewer">查看</SelectItem>
    <SelectItem value="editor">编辑</SelectItem>
    <SelectItem value="admin">管理</SelectItem>
  </SelectContent>
</Select>
`),
  choice: exampleCode(`
import { Checkbox } from '@wyh/ui/checkbox';
import { RadioGroup, RadioGroupItem } from '@wyh/ui/radio-group';
import { Switch } from '@wyh/ui/switch';

<Checkbox v-model="agreed" />
<Switch v-model="enabled" />
<Switch v-model="bit" :checked-value="1" :unchecked-value="0" />
<RadioGroup v-model="tone">
  <RadioGroupItem value="default" />
  <RadioGroupItem value="quiet" />
</RadioGroup>
`),
  badge: exampleCode(`
import { Badge } from '@wyh/ui/badge';
import { Skeleton } from '@wyh/ui/skeleton';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogTitle,
  DialogTrigger,
} from '@wyh/ui/dialog';

<Badge>default</Badge>
<Badge variant="success" appearance="dot">Healthy</Badge>
<Badge as-child variant="outline">
  <a href="#badge-link">View changelog</a>
</Badge>
<Skeleton class="h-4 w-48" />
<Dialog v-model:open="dialogOpen">
  <DialogTrigger as-child>
    <Button type="button" variant="outline">打开对话框</Button>
  </DialogTrigger>
  <DialogContent :open="dialogOpen">
    <DialogTitle>原子对话框</DialogTitle>
    <DialogDescription>确认 Dialog 能打开和关闭。</DialogDescription>
  </DialogContent>
</Dialog>
`),
};
</script>

<template>
  <Card>
    <CardHeader>
      <CardTitle>原子</CardTitle>
      <CardDescription>来自 @wyh/ui。颜色走同一套 HSL token。</CardDescription>
    </CardHeader>
    <CardContent class="flex flex-col gap-6">
      <section class="flex flex-col gap-3">
        <h2 class="text-sm font-medium">
          Button
        </h2>
        <div class="flex flex-wrap items-center gap-2">
          <Button
            v-for="variant in buttonVariants"
            :key="variant"
            type="button"
            :variant="variant"
          >
            {{ variant }}
          </Button>
          <Button
            type="button"
            size="sm"
          >
            小号
          </Button>
          <Button
            type="button"
            loading
          >
            提交中
          </Button>
        </div>
        <DemoCode :code="codes.button" />
      </section>

      <Separator />

      <section class="grid gap-4 sm:grid-cols-2">
        <div class="flex flex-col gap-2">
          <Label for="ds-name">Input</Label>
          <Input
            id="ds-name"
            v-model="name"
            placeholder="名称"
          />
          <p class="text-muted-foreground text-xs">
            当前值：{{ name || '（空）' }}
          </p>
        </div>
        <div class="flex flex-col gap-2">
          <Label for="ds-note">Textarea</Label>
          <Textarea
            id="ds-note"
            v-model="note"
            placeholder="备注"
          />
        </div>
        <div class="sm:col-span-2">
          <DemoCode :code="codes.input" />
        </div>
      </section>

      <section class="flex flex-col gap-2">
        <Label>Select</Label>
        <Select v-model="role">
          <SelectTrigger class="w-56">
            <SelectValue placeholder="选择角色" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="viewer">
              查看
            </SelectItem>
            <SelectItem value="editor">
              编辑
            </SelectItem>
            <SelectItem value="admin">
              管理
            </SelectItem>
          </SelectContent>
        </Select>
        <p class="text-muted-foreground text-xs">
          当前值：{{ role }}
        </p>
        <DemoCode :code="codes.select" />
      </section>

      <Separator />

      <section class="flex flex-col gap-3">
        <h2 class="text-sm font-medium">
          Checkbox / Switch / Radio
        </h2>
        <label class="flex items-center gap-2 text-sm">
          <Checkbox v-model="agreed" />
          已阅读说明（{{ agreed ? '是' : '否' }}）
        </label>
        <label class="flex items-center gap-2 text-sm">
          <Switch v-model="enabled" />
          布尔开关（{{ enabled ? '开' : '关' }}）
        </label>
        <label class="flex items-center gap-2 text-sm">
          <Switch
            v-model="bit"
            :checked-value="1"
            :unchecked-value="0"
          />
          1 / 0 开关（{{ bit }}）
        </label>
        <RadioGroup
          v-model="tone"
          class="flex flex-wrap gap-4"
        >
          <label class="flex items-center gap-2 text-sm">
            <RadioGroupItem value="default" />
            默认
          </label>
          <label class="flex items-center gap-2 text-sm">
            <RadioGroupItem value="quiet" />
            安静
          </label>
        </RadioGroup>
        <DemoCode :code="codes.choice" />
      </section>

      <Separator />

      <section class="flex flex-col gap-3">
        <h2 class="text-sm font-medium">
          Badge / Skeleton / Dialog
        </h2>
        <div class="flex flex-wrap gap-2">
          <Badge>default</Badge>
          <Badge variant="secondary">
            secondary
          </Badge>
          <Badge variant="outline">
            outline
          </Badge>
          <Badge variant="success">
            success
          </Badge>
          <Badge variant="warning">
            warning
          </Badge>
          <Badge variant="destructive">
            destructive
          </Badge>
          <Badge variant="info">
            info
          </Badge>
          <Badge variant="beta">
            beta
          </Badge>
        </div>
        <div class="flex flex-wrap gap-2">
          <Badge variant="neutral">
            neutral
          </Badge>
          <Badge variant="red">
            red
          </Badge>
          <Badge variant="green">
            green
          </Badge>
          <Badge variant="orange">
            orange
          </Badge>
          <Badge variant="teal">
            teal
          </Badge>
          <Badge variant="blue">
            blue
          </Badge>
          <Badge variant="purple">
            purple
          </Badge>
        </div>
        <div class="flex flex-wrap gap-2">
          <Badge
            variant="success"
            appearance="dot"
          >
            Healthy
          </Badge>
          <Badge
            variant="warning"
            appearance="dot"
          >
            Warning
          </Badge>
          <Badge
            variant="destructive"
            appearance="dot"
          >
            Error
          </Badge>
          <Badge
            variant="secondary"
            appearance="dot"
          >
            Neutral
          </Badge>
        </div>
        <p class="flex items-center gap-2 text-sm">
          Workers
          <Badge variant="secondary">
            New
          </Badge>
        </p>
        <div>
          <Badge as-child variant="outline">
            <a href="#badge-link">View changelog</a>
          </Badge>
        </div>
        <div class="flex flex-col gap-2">
          <Skeleton class="h-4 w-48" />
          <Skeleton class="h-4 w-32" />
        </div>
        <Dialog v-model:open="dialogOpen">
          <DialogTrigger as-child>
            <Button
              type="button"
              variant="outline"
            >
              打开对话框
            </Button>
          </DialogTrigger>
          <DialogContent
            :open="dialogOpen"
            class="max-w-md"
          >
            <DialogTitle>原子对话框</DialogTitle>
            <DialogDescription class="mt-2">
              这里没有业务表单，只确认 Dialog 能打开和关闭。
            </DialogDescription>
          </DialogContent>
        </Dialog>
        <DemoCode :code="codes.badge" />
      </section>
    </CardContent>
  </Card>
</template>
