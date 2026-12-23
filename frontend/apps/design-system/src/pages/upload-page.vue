<script lang="ts" setup>
import { ref } from 'vue';

import { Button } from '@wyh/ui/button';
import { FileUpload } from '@wyh/ui/upload';

import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'UploadPage' });

interface PickedFile {
  name: string;
  size: number;
}

const single = ref<PickedFile[]>([]);
const multiple = ref<PickedFile[]>([]);
const images = ref<PickedFile[]>([]);

function toPicked(files: File[]): PickedFile[] {
  return files.map((file) => ({ name: file.name, size: file.size }));
}

function formatSize(size: number) {
  if (size < 1024) return `${size} B`;
  return `${(size / 1024).toFixed(1)} KB`;
}

const codes = {
  single: exampleCode(`
import { FileUpload } from '@wyh/ui/upload';

<FileUpload @select="onSelect">
  <Button type="button">选择文件</Button>
</FileUpload>
`),
  multiple: exampleCode(`
<FileUpload
  multiple
  :max="3"
  @select="onSelect"
>
  <Button type="button" variant="outline">选择多个文件</Button>
</FileUpload>
`),
  image: exampleCode(`
<FileUpload
  accept="image/*"
  :max="1"
  @select="onSelect"
>
  <button type="button">选择图片</button>
</FileUpload>
`),
};
</script>

<template>
  <DemoPage
    title="FileUpload"
    description="只负责选出本地文件。演示页不发请求，选中后列出文件名。"
    import-path="import { FileUpload } from '@wyh/ui/upload';"
  >
    <DemoSection
      title="单文件"
      :code="codes.single"
    >
      <FileUpload @select="single = toPicked($event)">
        <Button type="button">
          选择文件
        </Button>
      </FileUpload>
      <ul
        v-if="single.length"
        class="text-muted-foreground text-xs"
      >
        <li
          v-for="file in single"
          :key="file.name"
        >
          {{ file.name }} · {{ formatSize(file.size) }}
        </li>
      </ul>
      <p
        v-else
        class="text-muted-foreground text-xs"
      >
        尚未选择
      </p>
    </DemoSection>

    <DemoSection
      title="多文件，最多 3 个"
      :code="codes.multiple"
    >
      <FileUpload
        multiple
        :max="3"
        @select="multiple = toPicked($event)"
      >
        <Button
          type="button"
          variant="outline"
        >
          选择多个文件
        </Button>
      </FileUpload>
      <ul
        v-if="multiple.length"
        class="text-muted-foreground text-xs"
      >
        <li
          v-for="file in multiple"
          :key="file.name"
        >
          {{ file.name }} · {{ formatSize(file.size) }}
        </li>
      </ul>
    </DemoSection>

    <DemoSection
      title="仅图片"
      :code="codes.image"
    >
      <FileUpload
        accept="image/*"
        :max="1"
        @select="images = toPicked($event)"
      >
        <button
          type="button"
          class="border-border text-muted-foreground flex size-[100px] items-center justify-center rounded-md border border-dashed text-sm"
        >
          选择图片
        </button>
      </FileUpload>
      <p class="text-muted-foreground text-xs">
        {{ images[0]?.name ?? '尚未选择' }}
      </p>
    </DemoSection>
  </DemoPage>
</template>
