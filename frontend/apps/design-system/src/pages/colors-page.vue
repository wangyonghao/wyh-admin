<script lang="ts" setup>
import DemoPage from '../components/demo-page.vue';
import DemoSection from '../components/demo-section.vue';
import { exampleCode } from '../example-code';

defineOptions({ name: 'ColorsPage' });

const textTokens = [
  { name: '--text-color-kumo-default', swatch: 'bg-kumo-base text-kumo-default', sample: 'Default body text' },
  { name: '--text-color-kumo-inverse', swatch: 'bg-kumo-contrast text-kumo-inverse', sample: 'Inverse text' },
  { name: '--text-color-kumo-strong', swatch: 'bg-kumo-base text-kumo-strong', sample: 'Strong heading' },
  { name: '--text-color-kumo-subtle', swatch: 'bg-kumo-base text-kumo-subtle', sample: 'Subtle caption' },
  { name: '--text-color-kumo-inactive', swatch: 'bg-kumo-base text-kumo-inactive', sample: 'Inactive label' },
  { name: '--text-color-kumo-placeholder', swatch: 'bg-kumo-base text-kumo-placeholder', sample: 'Placeholder' },
  { name: '--text-color-kumo-brand', swatch: 'bg-kumo-base text-kumo-brand', sample: 'Brand text' },
  { name: '--text-color-kumo-link', swatch: 'bg-kumo-base text-kumo-link', sample: 'Link text' },
  { name: '--text-color-kumo-info', swatch: 'bg-kumo-info-tint text-kumo-info', sample: 'Info text' },
  { name: '--text-color-kumo-success', swatch: 'bg-kumo-success-tint text-kumo-success', sample: 'Success text' },
  { name: '--text-color-kumo-danger', swatch: 'bg-kumo-danger-tint text-kumo-danger', sample: 'Danger text' },
  { name: '--text-color-kumo-warning', swatch: 'bg-kumo-warning-tint text-kumo-warning', sample: 'Warning text' },
] as const;

const surfaceTokens = [
  { name: '--color-kumo-canvas', swatch: 'bg-kumo-canvas' },
  { name: '--color-kumo-elevated', swatch: 'bg-kumo-elevated' },
  { name: '--color-kumo-recessed', swatch: 'bg-kumo-recessed' },
  { name: '--color-kumo-base', swatch: 'bg-kumo-base' },
  { name: '--color-kumo-tint', swatch: 'bg-kumo-tint' },
  { name: '--color-kumo-contrast', swatch: 'bg-kumo-contrast' },
  { name: '--color-kumo-overlay', swatch: 'bg-kumo-overlay' },
  { name: '--color-kumo-control', swatch: 'bg-kumo-control' },
  { name: '--color-kumo-interact', swatch: 'bg-kumo-interact' },
  { name: '--color-kumo-fill', swatch: 'bg-kumo-fill' },
  { name: '--color-kumo-fill-hover', swatch: 'bg-kumo-fill-hover' },
  { name: '--color-kumo-brand', swatch: 'bg-kumo-brand' },
  { name: '--color-kumo-brand-hover', swatch: 'bg-kumo-brand-hover' },
  { name: '--color-kumo-line', swatch: 'bg-kumo-line' },
  { name: '--color-kumo-hairline', swatch: 'bg-kumo-hairline' },
  { name: '--color-kumo-focus', swatch: 'bg-kumo-focus' },
  { name: '--color-kumo-shadow-edge', swatch: 'bg-kumo-shadow-edge' },
  { name: '--color-kumo-shadow-drop', swatch: 'bg-kumo-shadow-drop' },
  { name: '--color-kumo-arrow-edge', swatch: 'bg-kumo-arrow-edge' },
  { name: '--color-kumo-arrow-stroke', swatch: 'bg-kumo-arrow-stroke' },
  { name: '--color-kumo-info-tint', swatch: 'bg-kumo-info-tint' },
  { name: '--color-kumo-info', swatch: 'bg-kumo-info' },
  { name: '--color-kumo-warning-tint', swatch: 'bg-kumo-warning-tint' },
  { name: '--color-kumo-warning', swatch: 'bg-kumo-warning' },
  { name: '--color-kumo-danger-tint', swatch: 'bg-kumo-danger-tint' },
  { name: '--color-kumo-danger', swatch: 'bg-kumo-danger' },
  { name: '--color-kumo-success-tint', swatch: 'bg-kumo-success-tint' },
  { name: '--color-kumo-success', swatch: 'bg-kumo-success' },
] as const;

const badgeTokens = [
  { name: '--text-color-kumo-badge-orange-subtle', swatch: 'bg-kumo-badge-orange text-kumo-badge-orange-subtle', sample: 'Orange subtle' },
  { name: '--text-color-kumo-badge-teal-subtle', swatch: 'bg-kumo-badge-teal text-kumo-badge-teal-subtle', sample: 'Teal subtle' },
  { name: '--text-color-kumo-badge-neutral-subtle', swatch: 'bg-kumo-badge-secondary text-kumo-badge-neutral-subtle', sample: 'Neutral subtle' },
  { name: '--text-color-kumo-badge-inverted', swatch: 'bg-kumo-badge-inverted text-kumo-badge-inverted', sample: 'Inverted' },
  { name: '--color-kumo-badge-secondary', swatch: 'bg-kumo-badge-secondary' },
  { name: '--color-kumo-badge-red', swatch: 'bg-kumo-badge-red' },
  { name: '--color-kumo-badge-green', swatch: 'bg-kumo-badge-green' },
  { name: '--color-kumo-badge-orange', swatch: 'bg-kumo-badge-orange' },
  { name: '--color-kumo-badge-purple', swatch: 'bg-kumo-badge-purple' },
  { name: '--color-kumo-badge-teal', swatch: 'bg-kumo-badge-teal' },
  { name: '--color-kumo-badge-blue', swatch: 'bg-kumo-badge-blue' },
  { name: '--color-kumo-badge-neutral', swatch: 'bg-kumo-badge-neutral' },
  { name: '--color-kumo-badge-inverted', swatch: 'bg-kumo-badge-inverted' },
] as const;

const bannerTokens = [
  { name: '--color-kumo-banner-info', swatch: 'bg-kumo-banner-info' },
  { name: '--color-kumo-banner-warning', swatch: 'bg-kumo-banner-warning' },
] as const;

const codes = {
  text: exampleCode(`
<p class="text-kumo-default">Default body text</p>
<p class="text-kumo-subtle">Subtle caption</p>
<a class="text-kumo-link">Link text</a>
`),
  surface: exampleCode(`
<div class="bg-kumo-canvas"></div>
<div class="bg-kumo-base text-kumo-default border-kumo-hairline"></div>
<button class="bg-kumo-brand text-kumo-inverse"></button>
`),
  badge: exampleCode(`
<span class="bg-kumo-badge-orange text-kumo-badge-orange-subtle">Orange subtle</span>
<span class="bg-kumo-badge-teal text-kumo-badge-teal-subtle">Teal subtle</span>
`),
  banner: exampleCode(`
<div class="bg-kumo-banner-info"></div>
<div class="bg-kumo-banner-warning"></div>
`),
};
</script>

<template>
  <DemoPage
    title="Colors"
    description="Kumo semantic color tokens。按角色使用，随 .light / .dark 切换。现有 shadcn / Vben token 保持不变。"
    import-path="bg-kumo-base text-kumo-default border-kumo-hairline"
  >
    <DemoSection
      title="Text Colors (12)"
      :code="codes.text"
    >
      <ul class="grid gap-2 sm:grid-cols-2">
        <li
          v-for="token in textTokens"
          :key="token.name"
          class="ring-kumo-hairline overflow-hidden rounded-md ring-1"
        >
          <div
            class="px-3 py-4 text-sm"
            :class="token.swatch"
          >
            {{ token.sample }}
          </div>
          <p class="bg-kumo-elevated text-kumo-subtle px-3 py-2 font-mono text-xs">
            {{ token.name }}
          </p>
        </li>
      </ul>
    </DemoSection>

    <DemoSection
      title="Surface, State & Theme Colors (28)"
      :code="codes.surface"
    >
      <ul class="grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
        <li
          v-for="token in surfaceTokens"
          :key="token.name"
          class="ring-kumo-hairline overflow-hidden rounded-md ring-1"
        >
          <div
            class="h-14"
            :class="token.swatch"
          />
          <p class="bg-kumo-elevated text-kumo-subtle px-3 py-2 font-mono text-xs">
            {{ token.name }}
          </p>
        </li>
      </ul>
    </DemoSection>

    <DemoSection
      title="Badge (13)"
      :code="codes.badge"
    >
      <ul class="grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
        <li
          v-for="token in badgeTokens"
          :key="token.name"
          class="ring-kumo-hairline overflow-hidden rounded-md ring-1"
        >
          <div
            class="flex h-14 items-center px-3 text-sm"
            :class="token.swatch"
          >
            {{ 'sample' in token ? token.sample : '' }}
          </div>
          <p class="bg-kumo-elevated text-kumo-subtle px-3 py-2 font-mono text-xs">
            {{ token.name }}
          </p>
        </li>
      </ul>
    </DemoSection>

    <DemoSection
      title="Banner (2)"
      :code="codes.banner"
    >
      <ul class="grid gap-2 sm:grid-cols-2">
        <li
          v-for="token in bannerTokens"
          :key="token.name"
          class="ring-kumo-hairline overflow-hidden rounded-md ring-1"
        >
          <div
            class="h-14"
            :class="token.swatch"
          />
          <p class="bg-kumo-elevated text-kumo-subtle px-3 py-2 font-mono text-xs">
            {{ token.name }}
          </p>
        </li>
      </ul>
    </DemoSection>
  </DemoPage>
</template>
