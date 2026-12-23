import { createApp, defineComponent, h, nextTick } from 'vue';
import { describe, expect, it } from 'vitest';

import { LayerCard } from './index';
import { hasLayerCardSections } from './layer-card-sections';

function mount(component: ReturnType<typeof defineComponent>) {
  const host = document.createElement('div');
  document.body.append(host);
  const app = createApp(component);
  app.mount(host);
  return {
    host,
    unmount() {
      app.unmount();
      host.remove();
    },
  };
}

describe('hasLayerCardSections', () => {
  it('detects Primary and Secondary among slot children', () => {
    expect(
      hasLayerCardSections([
        h(LayerCard.Secondary, null, () => 'Header'),
        h(LayerCard.Primary, null, () => 'Body'),
      ]),
    ).toBe(true);
  });

  it('treats plain content as a surface card', () => {
    expect(hasLayerCardSections([h('p', null, 'Quick start')])).toBe(false);
  });
});

describe('LayerCard', () => {
  it('passes data-testid to LayerCard.Primary', async () => {
    const Host = defineComponent({
      setup() {
        return () =>
          h(LayerCard, null, {
            default: () => [
              h(LayerCard.Secondary, null, () => 'Header'),
              h(
                LayerCard.Primary,
                { 'data-testid': 'primary-card' },
                () => 'Content',
              ),
            ],
          });
      },
    });

    const { host, unmount } = mount(Host);
    await nextTick();

    const primary = host.querySelector('[data-testid="primary-card"]');
    expect(primary).toBeTruthy();
    expect(primary?.textContent).toBe('Content');
    unmount();
  });

  it('passes data-testid to LayerCard.Secondary', async () => {
    const Host = defineComponent({
      setup() {
        return () =>
          h(LayerCard, null, {
            default: () => [
              h(
                LayerCard.Secondary,
                { 'data-testid': 'secondary-card' },
                () => 'Header',
              ),
              h(LayerCard.Primary, null, () => 'Content'),
            ],
          });
      },
    });

    const { host, unmount } = mount(Host);
    await nextTick();

    const secondary = host.querySelector('[data-testid="secondary-card"]');
    expect(secondary).toBeTruthy();
    expect(secondary?.textContent).toBe('Header');
    unmount();
  });

  it('passes aria attributes to sections', async () => {
    const Host = defineComponent({
      setup() {
        return () =>
          h(LayerCard, null, {
            default: () => [
              h(
                LayerCard.Secondary,
                { 'aria-label': 'secondary section' },
                () => 'Header',
              ),
              h(
                LayerCard.Primary,
                { 'aria-label': 'primary section' },
                () => 'Content',
              ),
            ],
          });
      },
    });

    const { host, unmount } = mount(Host);
    await nextTick();

    expect(host.querySelector('[aria-label="secondary section"]')).toBeTruthy();
    expect(host.querySelector('[aria-label="primary section"]')).toBeTruthy();
    unmount();
  });

  it('uses surface classes when children are not layered sections', async () => {
    const Host = defineComponent({
      setup() {
        return () =>
          h(LayerCard, { class: 'p-4' }, { default: () => 'Surface content' });
      },
    });

    const { host, unmount } = mount(Host);
    await nextTick();

    const root = host.querySelector('[data-slot="layer-card"]');
    expect(root?.className).toContain('bg-kumo-base');
    expect(root?.className).toContain('shadow-xs');
    expect(root?.textContent).toBe('Surface content');
    unmount();
  });

  it('uses layered classes when Primary or Secondary is present', async () => {
    const Host = defineComponent({
      setup() {
        return () =>
          h(LayerCard, null, {
            default: () => [
              h(LayerCard.Secondary, null, () => 'Getting Started'),
              h(LayerCard.Primary, null, () => 'Quick start guide'),
            ],
          });
      },
    });

    const { host, unmount } = mount(Host);
    await nextTick();

    const root = host.querySelector('[data-slot="layer-card"]');
    expect(root?.className).toContain('bg-kumo-elevated');
    expect(host.querySelector('[data-slot="layer-card-secondary"]')).toBeTruthy();
    expect(host.querySelector('[data-slot="layer-card-primary"]')).toBeTruthy();
    unmount();
  });
});
