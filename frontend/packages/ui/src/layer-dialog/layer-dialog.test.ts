import { createApp, defineComponent, h, nextTick, ref } from 'vue';
import { afterEach, describe, expect, it, vi } from 'vitest';

import { LayerDialog } from './index';
import {
  collectLayerDialogAction,
  collectLayerDialogContentSlots,
} from './slots';
import {
  KUMO_LAYER_DIALOG_DEFAULT_VARIANTS,
  KUMO_LAYER_DIALOG_VARIANTS,
} from './types';

const mounted: Array<{ unmount: () => void }> = [];

function mount(component: ReturnType<typeof defineComponent>) {
  const host = document.createElement('div');
  document.body.append(host);
  const app = createApp(component);
  app.config.warnHandler = () => {};
  app.mount(host);
  const mountedApp = {
    host,
    unmount() {
      app.unmount();
      host.remove();
    },
  };
  mounted.push(mountedApp);
  return mountedApp;
}

afterEach(() => {
  while (mounted.length > 0) {
    mounted.pop()?.unmount();
  }
});

describe('LayerDialog', () => {
  it('exports its strict compound component slots', () => {
    expect(LayerDialog.Root).toBeDefined();
    expect(LayerDialog.Alert).toBeDefined();
    expect(LayerDialog.Content).toBeDefined();
    expect(LayerDialog.Title).toBeDefined();
    expect(LayerDialog.Description).toBeDefined();
    expect(LayerDialog.Body).toBeDefined();
    expect(LayerDialog.Separator).toBeDefined();
    expect(LayerDialog.Action).toBeDefined();
    expect(LayerDialog.Actions).toBeDefined();
  });

  it('uses a larger constrained desktop width by default', () => {
    expect(KUMO_LAYER_DIALOG_DEFAULT_VARIANTS.size).toBe('base');
    expect(KUMO_LAYER_DIALOG_VARIANTS.size.base.classes).toBe('sm:max-w-xl');
    expect(Object.keys(KUMO_LAYER_DIALOG_VARIANTS.size)).toEqual([
      'sm',
      'base',
      'lg',
      'xl',
    ]);
  });

  it('opens from the trigger when uncontrolled', async () => {
    const Host = defineComponent({
      setup() {
        return () =>
          h(LayerDialog.Root, null, () => [
            h(LayerDialog.Trigger, null, () => h('button', null, 'Open')),
            h(LayerDialog.Content, null, () => [
              h(LayerDialog.Title, null, () => 'Shortcuts'),
              h(LayerDialog.Body, null, () => 'Body'),
            ]),
          ]);
      },
    });

    mount(Host);
    await nextTick();
    document.querySelector('button')?.click();
    await nextTick();

    expect(document.querySelector('[data-slot="layer-dialog-title"]')?.textContent).toBe(
      'Shortcuts',
    );
  });

  it('renders a full-width body separator', async () => {
    const Host = defineComponent({
      setup() {
        return () =>
          h(LayerDialog.Root, { open: true }, () =>
            h(LayerDialog.Content, null, () => [
              h(LayerDialog.Title, null, () => 'Sections'),
              h(LayerDialog.Body, null, () => [
                'First',
                h(LayerDialog.Separator),
                'Second',
              ]),
            ]),
          );
      },
    });

    mount(Host);
    await nextTick();

    const separator = document.querySelector(
      '[data-slot="layer-dialog-separator"]',
    );
    expect(separator?.className).toContain('-mx-4');
    expect(separator?.className).toContain('sm:-mx-4.5');
    expect(separator?.className).toContain('bg-kumo-hairline');
  });

  it('rejects more than one description', () => {
    expect(() =>
      collectLayerDialogContentSlots(
        [
          h(LayerDialog.Title, null, () => 'Title'),
          h(LayerDialog.Description, null, () => 'One'),
          h(LayerDialog.Description, null, () => 'Two'),
          h(LayerDialog.Body, null, () => 'Body'),
        ],
        false,
      ),
    ).toThrow('LayerDialog.Content requires');
  });

  it('requires explicit actions for alert dialogs', () => {
    expect(() =>
      collectLayerDialogContentSlots(
        [
          h(LayerDialog.Title, null, () => 'Delete resource'),
          h(LayerDialog.Body, null, () => 'This action cannot be undone.'),
        ],
        true,
      ),
    ).toThrow('LayerDialog.Alert requires');
  });

  it('defaults the alert dismissal label to Cancel', async () => {
    const Host = defineComponent({
      setup() {
        return () =>
          h(LayerDialog.Alert, { open: true }, () =>
            h(LayerDialog.Content, null, () => [
              h(LayerDialog.Title, null, () => 'Delete resource'),
              h(LayerDialog.Body, null, () => 'This action cannot be undone.'),
              h(LayerDialog.Actions, null, () =>
                h(LayerDialog.Action, null, () => 'Delete'),
              ),
            ]),
          );
      },
    });

    mount(Host);
    await nextTick();

    const buttons = [...document.querySelectorAll('button')].map(
      (button) => button.textContent?.trim(),
    );
    expect(buttons).toContain('Cancel');
    expect(buttons).not.toContain('Close');
  });

  it('rejects arbitrary extra footer controls', () => {
    expect(() =>
      collectLayerDialogAction([
        h(LayerDialog.Action, null, () => 'Save and deploy'),
        h('button', null, 'Save as draft'),
      ]),
    ).toThrow(
      'LayerDialog.Actions requires exactly one direct LayerDialog.Action.',
    );
  });

  it('keeps the deprecated LayerDialog.Actions.Primary alias working', () => {
    expect(LayerDialog.Actions.Primary).toBe(LayerDialog.Action);
  });

  it('blocks user dismissal but not programmatic closes while dismissDisabled', async () => {
    const actionsRef = { current: null as null | { close: () => void } };
    const onOpenChange = vi.fn();
    const Host = defineComponent({
      setup() {
        const open = ref(true);
        return () =>
          h(
            LayerDialog.Root,
            {
              open: open.value,
              dismissDisabled: true,
              actionsRef,
              'onUpdate:open': (next: boolean) => {
                onOpenChange(next);
                open.value = next;
              },
            },
            () =>
              h(LayerDialog.Content, null, () => [
                h(LayerDialog.Title, null, () => 'Saving'),
                h(LayerDialog.Body, null, () => 'Please wait.'),
              ]),
          );
      },
    });

    mount(Host);
    await nextTick();

    document.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }),
    );
    await nextTick();
    expect(onOpenChange).not.toHaveBeenCalled();

    actionsRef.current?.close();
    await nextTick();
    expect(onOpenChange).toHaveBeenCalledWith(false);
  });
});
