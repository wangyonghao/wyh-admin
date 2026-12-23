export interface CatalogItem {
  path: string;
  title: string;
}

export interface CatalogGroup {
  title: string;
  items: CatalogItem[];
}

export const catalog: CatalogGroup[] = [
  {
    title: '开始',
    items: [
      { path: '/', title: '概览' },
      { path: '/atoms', title: '原子' },
      { path: '/patterns', title: '页面模式' },
      { path: '/colors', title: 'Colors' },
    ],
  },
  {
    title: '自有控件',
    items: [
      { path: '/date-picker', title: 'DatePicker' },
      { path: '/switch', title: 'Switch' },
      { path: '/tree', title: 'VbenTree' },
      { path: '/flow', title: 'Flow' },
      { path: '/layer-card', title: 'LayerCard' },
      { path: '/layer-dialog', title: 'LayerDialog' },
      { path: '/checkbox', title: 'Checkbox' },
      { path: '/upload', title: 'FileUpload' },
    ],
  },
  {
    title: '组合组件',
    items: [
      { path: '/vben-button', title: 'VbenButton' },
      { path: '/vben-icon', title: 'VbenIcon' },
      { path: '/vben-avatar', title: 'VbenAvatar' },
      { path: '/vben-logo', title: 'VbenLogo' },
      { path: '/vben-breadcrumb', title: 'VbenBreadcrumb' },
      { path: '/vben-segmented', title: 'VbenSegmented' },
      { path: '/vben-select', title: 'VbenSelect' },
      { path: '/vben-input-password', title: 'VbenInputPassword' },
      { path: '/vben-input-captcha', title: 'VbenInputCaptcha' },
      { path: '/vben-pin-input', title: 'VbenPinInput' },
      { path: '/vben-tooltip', title: 'VbenTooltip' },
      { path: '/vben-popover', title: 'VbenPopover' },
      { path: '/vben-hover-card', title: 'VbenHoverCard' },
      { path: '/vben-dropdown-menu', title: 'VbenDropdownMenu' },
      { path: '/vben-context-menu', title: 'VbenContextMenu' },
      { path: '/vben-spinner', title: 'VbenSpinner' },
      { path: '/vben-count-to-animator', title: 'VbenCountToAnimator' },
      { path: '/vben-collapsible', title: 'VbenCollapsible' },
      { path: '/vben-scrollbar', title: 'VbenScrollbar' },
      { path: '/vben-back-top', title: 'VbenBackTop' },
      { path: '/vben-full-screen', title: 'VbenFullScreen' },
      { path: '/vben-spine-text', title: 'VbenSpineText' },
      { path: '/vben-expandable-arrow', title: 'VbenExpandableArrow' },
    ],
  },
];

export const catalogPaths = new Set(catalog.flatMap((group) => group.items.map((item) => item.path)));
