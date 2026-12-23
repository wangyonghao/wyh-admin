import { describe, expect, it } from 'vitest';

import { createRoundedPath } from './connectors';

describe('createRoundedPath', () => {
  it('serializes SVG path commands without array commas for Firefox', () => {
    const path = createRoundedPath(
      { x1: 0, y1: 17, x2: 56, y2: 71 },
      { orientation: 'horizontal', single: false },
    );

    expect(path).toBe('M 0 17 L 32 17 L 32 63 Q 32 71 40 71 L 48 71');
    expect(path).not.toContain(',');
  });

  it('routes vertical paths through a horizontal mid-segment', () => {
    const path = createRoundedPath(
      { x1: 17, y1: 0, x2: 71, y2: 56 },
      { orientation: 'vertical', single: false },
    );

    expect(path).toContain('M 17 0');
    expect(path).not.toContain(',');
  });

  it('rounds both corners for single vertical connector paths', () => {
    const path = createRoundedPath(
      { x1: 0, y1: 0, x2: 56, y2: 71 },
      { orientation: 'vertical', single: true },
    );

    expect(path).toBe(
      'M 0 0 L 0 31 Q 0 39 8 39 L 48 39 Q 56 39 56 47 L 56 63',
    );
    expect(path).not.toContain(',');
  });
});
