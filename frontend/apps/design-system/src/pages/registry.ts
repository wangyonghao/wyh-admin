import type { Component } from 'vue';

import AtomsDemo from '../sections/atoms-demo.vue';
import PatternsDemo from '../sections/patterns-demo.vue';
import ColorsPage from './colors-page.vue';
import DatePickerPage from './date-picker-page.vue';
import OverviewPage from './overview-page.vue';
import SwitchPage from './switch-page.vue';
import FlowPage from './flow-page.vue';
import LayerCardPage from './layer-card-page.vue';
import CheckboxPage from './checkbox-page.vue';
import LayerDialogPage from './layer-dialog-page.vue';
import TreePage from './tree-page.vue';
import UploadPage from './upload-page.vue';
import VbenAvatarPage from './vben-avatar-page.vue';
import VbenBackTopPage from './vben-back-top-page.vue';
import VbenBreadcrumbPage from './vben-breadcrumb-page.vue';
import VbenButtonPage from './vben-button-page.vue';
import VbenCollapsiblePage from './vben-collapsible-page.vue';
import VbenContextMenuPage from './vben-context-menu-page.vue';
import VbenCountToAnimatorPage from './vben-count-to-animator-page.vue';
import VbenDropdownMenuPage from './vben-dropdown-menu-page.vue';
import VbenExpandableArrowPage from './vben-expandable-arrow-page.vue';
import VbenFullScreenPage from './vben-full-screen-page.vue';
import VbenHoverCardPage from './vben-hover-card-page.vue';
import VbenIconPage from './vben-icon-page.vue';
import VbenInputCaptchaPage from './vben-input-captcha-page.vue';
import VbenInputPasswordPage from './vben-input-password-page.vue';
import VbenLogoPage from './vben-logo-page.vue';
import VbenPinInputPage from './vben-pin-input-page.vue';
import VbenPopoverPage from './vben-popover-page.vue';
import VbenScrollbarPage from './vben-scrollbar-page.vue';
import VbenSegmentedPage from './vben-segmented-page.vue';
import VbenSelectPage from './vben-select-page.vue';
import VbenSpinnerPage from './vben-spinner-page.vue';
import VbenSpineTextPage from './vben-spine-text-page.vue';
import VbenTooltipPage from './vben-tooltip-page.vue';

export const pages: Record<string, Component> = {
  '/': OverviewPage,
  '/atoms': AtomsDemo,
  '/patterns': PatternsDemo,
  '/colors': ColorsPage,
  '/date-picker': DatePickerPage,
  '/switch': SwitchPage,
  '/tree': TreePage,
  '/flow': FlowPage,
  '/layer-card': LayerCardPage,
  '/layer-dialog': LayerDialogPage,
  '/checkbox': CheckboxPage,
  '/upload': UploadPage,
  '/vben-button': VbenButtonPage,
  '/vben-icon': VbenIconPage,
  '/vben-avatar': VbenAvatarPage,
  '/vben-logo': VbenLogoPage,
  '/vben-breadcrumb': VbenBreadcrumbPage,
  '/vben-segmented': VbenSegmentedPage,
  '/vben-select': VbenSelectPage,
  '/vben-input-password': VbenInputPasswordPage,
  '/vben-input-captcha': VbenInputCaptchaPage,
  '/vben-pin-input': VbenPinInputPage,
  '/vben-tooltip': VbenTooltipPage,
  '/vben-popover': VbenPopoverPage,
  '/vben-hover-card': VbenHoverCardPage,
  '/vben-dropdown-menu': VbenDropdownMenuPage,
  '/vben-context-menu': VbenContextMenuPage,
  '/vben-spinner': VbenSpinnerPage,
  '/vben-count-to-animator': VbenCountToAnimatorPage,
  '/vben-collapsible': VbenCollapsiblePage,
  '/vben-scrollbar': VbenScrollbarPage,
  '/vben-back-top': VbenBackTopPage,
  '/vben-full-screen': VbenFullScreenPage,
  '/vben-spine-text': VbenSpineTextPage,
  '/vben-expandable-arrow': VbenExpandableArrowPage,
};
