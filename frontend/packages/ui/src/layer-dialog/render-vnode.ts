import { defineComponent, type PropType, type VNode } from 'vue';

export const RenderVNode = defineComponent({
  name: 'LayerDialogRenderVNode',
  props: {
    vnode: {
      type: Object as PropType<VNode | null>,
      default: null,
    },
  },
  setup(props) {
    return () => props.vnode;
  },
});
