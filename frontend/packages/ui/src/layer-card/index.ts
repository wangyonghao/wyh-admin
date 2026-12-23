// Adapted from Cloudflare Kumo LayerCard (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import LayerCardPrimary from './layer-card-primary.vue';
import LayerCardSecondary from './layer-card-secondary.vue';
import LayerCardRoot from './layer-card.vue';

const LayerCard = Object.assign(LayerCardRoot, {
  Primary: LayerCardPrimary,
  Secondary: LayerCardSecondary,
});

export { LayerCard, LayerCardPrimary, LayerCardSecondary, LayerCardRoot };
export { hasLayerCardSections } from './layer-card-sections';
