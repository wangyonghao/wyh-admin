import { createApp, defineComponent, h, nextTick, ref } from 'vue';
import { afterEach, describe, expect, it } from 'vitest';

import { Checkbox } from './index';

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

describe('Checkbox', () => {
  it('exports the compound Group, Item, and Legend slots', () => {
    expect(Checkbox.Group).toBeDefined();
    expect(Checkbox.Item).toBeDefined();
    expect(Checkbox.Legend).toBeDefined();
  });

  it('toggles a labeled checkbox through v-model', async () => {
    const checked = ref(false);
    const Host = defineComponent({
      setup() {
        return () =>
          h(Checkbox, {
            label: 'Accept terms',
            modelValue: checked.value,
            'onUpdate:modelValue': (value: boolean | 'indeterminate') => {
              checked.value = value === true;
            },
          });
      },
    });

    mount(Host);
    await nextTick();

    const control = document.querySelector('[role="checkbox"]');
    expect(control).not.toBeNull();
    expect(document.body.textContent).toContain('Accept terms');
    (control as HTMLElement).click();
    await nextTick();
    expect(checked.value).toBe(true);
  });

  it('updates a group value when an item is checked', async () => {
    const value = ref<string[]>(['email']);
    const Host = defineComponent({
      setup() {
        return () =>
          h(
            Checkbox.Group,
            {
              legend: 'Preferences',
              modelValue: value.value,
              'onUpdate:modelValue': (next: string[]) => {
                value.value = next;
              },
            },
            () => [
              h(Checkbox.Item, { label: 'Email', value: 'email' }),
              h(Checkbox.Item, { label: 'SMS', value: 'sms' }),
            ],
          );
      },
    });

    mount(Host);
    await nextTick();

    const boxes = document.querySelectorAll('[role="checkbox"]');
    expect(boxes).toHaveLength(2);
    (boxes[1] as HTMLElement).click();
    await nextTick();
    expect(value.value).toEqual(['email', 'sms']);
  });
});
