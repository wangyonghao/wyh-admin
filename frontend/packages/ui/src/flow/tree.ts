// Adapted from Cloudflare Kumo Flow (MIT).
// Copyright (c) 2026 Cloudflare, Inc.

import type { TreeNode } from './flow-layout';
import type { NodeData } from './types';
import type { DescendantInfo } from './use-descendants';

export function descendantsToTree(
  descendants: DescendantInfo<NodeData>[],
  childrenByParent: Map<string, DescendantInfo<NodeData>[]> = new Map(),
): TreeNode {
  return {
    kind: 'list',
    children: descendants.map((d) => descendantToTreeNode(d, childrenByParent)),
  };
}

function descendantToTreeNode(
  d: DescendantInfo<NodeData>,
  childrenByParent: Map<string, DescendantInfo<NodeData>[]>,
): TreeNode {
  if (d.props.kind === 'node') return { kind: 'node', id: d.id };
  const ownDescendants = childrenByParent.get(d.id) ?? [];
  const children = ownDescendants.map((child) =>
    descendantToTreeNode(child, childrenByParent),
  );
  if (d.props.kind === 'parallel') {
    return { kind: 'parallel', children, align: d.props.align };
  }
  return { kind: 'list', children };
}

export function structuralKey(descendants: DescendantInfo<NodeData>[]): string {
  return JSON.stringify(
    descendants.map((d) => ({
      id: d.id,
      kind: d.props.kind,
      children: d.props.kind !== 'node' ? d.props.children : undefined,
      align: d.props.kind === 'parallel' ? d.props.align : undefined,
    })),
  );
}
