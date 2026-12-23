// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

export type TreeNode =
  | { kind: 'list'; children: TreeNode[] }
  | { kind: 'parallel'; children: TreeNode[]; align?: 'end' }
  | { kind: 'node'; id: string };

export type FlowAlign = 'start' | 'center';
export type FlowOrientation = 'horizontal' | 'vertical';

export type FlowNodeMeasure = {
  width: number;
  height: number;
  disabled?: boolean;
  /** Offset from the node's top edge to the outgoing anchor's midpoint. */
  startAnchorOffset?: number;
  /** Offset from the node's top edge to the incoming anchor's midpoint. */
  endAnchorOffset?: number;
};

export type FlowState = {
  nodes: {
    [id: string]: FlowNodeMeasure;
  };
  tree: TreeNode;
  align: FlowAlign;
  orientation: FlowOrientation;
};

export type Edges = [string, string][];
export type NodePositions = Record<string, { x: number; y: number }>;
export type DiagramRect = { width: number; height: number };

/**
 * Computes edges between flow nodes from the tree stored in FlowState.
 *
 * Rules:
 * 1. Adjacent `node` entries in a list are connected directly.
 * 2. A `node` adjacent to a `parallel` group connects to all of that group's
 *    immediate entry/exit points.
 * 3. Adjacent `parallel` groups are NOT connected to one another.
 * 4. A `list` group connects externally to its first and last node only.
 */
export function computeEdges(flowState: FlowState): Edges {
  const edges: Edges = [];
  collectEdges(flowState.tree, edges);
  return edges;
}

function entryIds(node: TreeNode): string[] {
  if (node.kind === 'node') return [node.id];
  if (node.kind === 'parallel') {
    return node.children.flatMap((child) => entryIds(child));
  }
  if (node.children.length === 0) return [];
  const first = node.children[0];
  return first ? entryIds(first) : [];
}

function exitIds(node: TreeNode): string[] {
  if (node.kind === 'node') return [node.id];
  if (node.kind === 'parallel') {
    return node.children.flatMap((child) => exitIds(child));
  }
  if (node.children.length === 0) return [];
  const last = node.children[node.children.length - 1];
  return last ? exitIds(last) : [];
}

function collectEdges(node: TreeNode, edges: Edges) {
  if (node.kind === 'node') return;

  if (node.kind === 'parallel') {
    for (const child of node.children) {
      collectEdges(child, edges);
    }
    return;
  }

  for (const child of node.children) {
    collectEdges(child, edges);
  }

  for (let i = 0; i < node.children.length - 1; i++) {
    const current = node.children[i];
    const next = node.children[i + 1];
    if (!current || !next) continue;

    if (current.kind === 'parallel' && next.kind === 'parallel') continue;

    for (const from of exitIds(current)) {
      for (const to of entryIds(next)) {
        edges.push([from, to]);
      }
    }
  }
}

/**
 * Computes pixel positions for every node in the flow.
 *
 * - Horizontal flows lay lists left-to-right and parallel branches top-to-bottom.
 * - Vertical flows lay lists top-to-bottom and parallel branches left-to-right.
 */
export function computePositions(
  flowState: FlowState,
  { columnGap = 64, rowGap = 16 } = {},
): NodePositions {
  const positions: NodePositions = {};
  const align = flowState.align;
  const orientation = flowState.orientation;

  function layout(
    node: TreeNode,
    originX: number,
    originY: number,
    out: NodePositions,
  ): { width: number; height: number } {
    if (node.kind === 'node') {
      const measured = flowState.nodes[node.id];
      const w = measured?.width ?? 0;
      const h = measured?.height ?? 0;
      out[node.id] = { x: originX, y: originY };
      return { width: w, height: h };
    }

    if (node.kind === 'list') {
      if (orientation === 'vertical') {
        if (align === 'center') {
          const sizes = node.children.map((child) => layout(child, 0, 0, {}));
          const columnWidth = sizes.reduce(
            (max, s) => Math.max(max, s.width),
            0,
          );

          let cursorY = originY;
          for (let i = 0; i < node.children.length; i++) {
            const child = node.children[i];
            const size = sizes[i];
            if (!child || !size) continue;
            const childX = originX + (columnWidth - size.width) / 2;
            layout(child, childX, cursorY, out);
            cursorY += size.height;
            if (i < node.children.length - 1) cursorY += columnGap;
          }

          return { width: columnWidth, height: cursorY - originY };
        }

        let cursorY = originY;
        let totalWidth = 0;

        for (let i = 0; i < node.children.length; i++) {
          const child = node.children[i];
          if (!child) continue;
          const { width, height } = layout(child, originX, cursorY, out);
          cursorY += height;
          if (i < node.children.length - 1) cursorY += columnGap;
          totalWidth = Math.max(totalWidth, width);
        }

        return { width: totalWidth, height: cursorY - originY };
      }

      if (align === 'center') {
        const sizes = node.children.map((child) => layout(child, 0, 0, {}));
        const rowHeight = sizes.reduce((max, s) => Math.max(max, s.height), 0);

        let cursorX = originX;
        for (let i = 0; i < node.children.length; i++) {
          const child = node.children[i];
          const size = sizes[i];
          if (!child || !size) continue;
          const childY = originY + (rowHeight - size.height) / 2;
          layout(child, cursorX, childY, out);
          cursorX += size.width;
          if (i < node.children.length - 1) cursorX += columnGap;
        }

        return { width: cursorX - originX, height: rowHeight };
      }

      let cursorX = originX;
      let totalHeight = 0;

      for (let i = 0; i < node.children.length; i++) {
        const child = node.children[i];
        if (!child) continue;
        const { width, height } = layout(child, cursorX, originY, out);
        cursorX += width;
        if (i < node.children.length - 1) cursorX += columnGap;
        totalHeight = Math.max(totalHeight, height);
      }

      return { width: cursorX - originX, height: totalHeight };
    }

    if (orientation === 'vertical') {
      if (node.align === 'end') {
        const sizes = node.children.map((child) => layout(child, 0, 0, {}));
        const maxHeight = sizes.reduce((max, s) => Math.max(max, s.height), 0);

        let cursorX = originX;
        for (let i = 0; i < node.children.length; i++) {
          const child = node.children[i];
          const size = sizes[i];
          if (!child || !size) continue;
          const childY = originY + maxHeight - size.height;
          layout(child, cursorX, childY, out);
          cursorX += size.width;
          if (i < node.children.length - 1) cursorX += rowGap;
        }

        return { width: cursorX - originX, height: maxHeight };
      }

      let cursorX = originX;
      let maxHeight = 0;

      for (let i = 0; i < node.children.length; i++) {
        const child = node.children[i];
        if (!child) continue;
        const { width, height } = layout(child, cursorX, originY, out);
        maxHeight = Math.max(maxHeight, height);
        cursorX += width;
        if (i < node.children.length - 1) cursorX += rowGap;
      }

      return { width: cursorX - originX, height: maxHeight };
    }

    if (node.align === 'end') {
      const sizes = node.children.map((child) => layout(child, 0, 0, {}));
      const maxWidth = sizes.reduce((max, s) => Math.max(max, s.width), 0);

      let cursorY = originY;
      for (let i = 0; i < node.children.length; i++) {
        const child = node.children[i];
        const size = sizes[i];
        if (!child || !size) continue;
        const childX = originX + maxWidth - size.width;
        layout(child, childX, cursorY, out);
        cursorY += size.height;
        if (i < node.children.length - 1) cursorY += rowGap;
      }

      return { width: maxWidth, height: cursorY - originY };
    }

    let cursorY = originY;
    let maxWidth = 0;

    for (let i = 0; i < node.children.length; i++) {
      const child = node.children[i];
      if (!child) continue;
      const { width, height } = layout(child, originX, cursorY, out);
      maxWidth = Math.max(maxWidth, width);
      cursorY += height;
      if (i < node.children.length - 1) cursorY += rowGap;
    }

    return { width: maxWidth, height: cursorY - originY };
  }

  layout(flowState.tree, 0, 0, positions);

  return positions;
}

export function computeDiagramRect(
  positions: NodePositions,
  flowState: FlowState,
): DiagramRect {
  let width = 0;
  let height = 0;

  for (const [id, pos] of Object.entries(positions)) {
    const node = flowState.nodes[id];
    if (!node) continue;
    width = Math.max(width, pos.x + node.width);
    height = Math.max(height, pos.y + node.height);
  }

  return { width, height };
}
