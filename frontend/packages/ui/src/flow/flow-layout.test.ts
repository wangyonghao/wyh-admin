import { describe, expect, it } from 'vitest';

import {
  computeDiagramRect,
  computeEdges,
  computePositions,
  type FlowState,
  type TreeNode,
} from './flow-layout';

function makeState(
  tree: TreeNode,
  nodes: FlowState['nodes'] = {},
  extras: Partial<Pick<FlowState, 'align' | 'orientation'>> = {},
): FlowState {
  return {
    nodes,
    tree,
    align: extras.align ?? 'start',
    orientation: extras.orientation ?? 'horizontal',
  };
}

function node(id: string): TreeNode {
  return { kind: 'node', id };
}

function parallel(children: TreeNode[], align?: 'end'): TreeNode {
  return { kind: 'parallel', children, align };
}

function list(children: TreeNode[]): TreeNode {
  return { kind: 'list', children };
}

function edgeSet(state: FlowState): Set<string> {
  return new Set(computeEdges(state).map(([from, to]) => `${from}—${to}`));
}

describe('computeEdges', () => {
  it('connects sequential nodes', () => {
    expect(edgeSet(makeState(list([node('A'), node('B'), node('C')])))).toEqual(
      new Set(['A—B', 'B—C']),
    );
  });

  it('connects a node to every parallel branch and back', () => {
    expect(
      edgeSet(
        makeState(list([node('A'), parallel([node('B1'), node('B2')]), node('C')])),
      ),
    ).toEqual(new Set(['A—B1', 'A—B2', 'B1—C', 'B2—C']));
  });

  it('does not connect adjacent parallel groups', () => {
    expect(
      edgeSet(
        makeState(
          list([
            node('A'),
            parallel([node('B1'), node('B2')]),
            parallel([node('C1'), node('C2')]),
            node('D'),
          ]),
        ),
      ),
    ).toEqual(new Set(['A—B1', 'A—B2', 'C1—D', 'C2—D']));
  });

  it('connects lists through the first and last child only', () => {
    expect(
      edgeSet(
        makeState(
          list([
            node('A'),
            parallel([list([node('B1'), node('B2')]), node('C1')]),
            node('D'),
          ]),
        ),
      ),
    ).toEqual(new Set(['A—B1', 'A—C1', 'B1—B2', 'B2—D', 'C1—D']));
  });
});

describe('computePositions', () => {
  const nodes = {
    A: { width: 40, height: 40 },
    B: { width: 60, height: 40 },
    C: { width: 40, height: 40 },
    B1: { width: 60, height: 40 },
    B2: { width: 100, height: 40 },
  };

  it('lays sequential nodes left to right with columnGap', () => {
    const positions = computePositions(
      makeState(list([node('A'), node('B'), node('C')]), nodes),
      { columnGap: 64, rowGap: 16 },
    );
    expect(positions).toEqual({
      A: { x: 0, y: 0 },
      B: { x: 104, y: 0 },
      C: { x: 228, y: 0 },
    });
  });

  it('stacks parallel branches and sizes the group to the widest child', () => {
    const positions = computePositions(
      makeState(
        list([node('A'), parallel([node('B1'), node('B2')]), node('C')]),
        nodes,
      ),
      { columnGap: 64, rowGap: 16 },
    );
    expect(positions).toEqual({
      A: { x: 0, y: 0 },
      B1: { x: 104, y: 0 },
      B2: { x: 104, y: 56 },
      C: { x: 268, y: 0 },
    });
  });

  it('centers nodes on the cross axis when align is center', () => {
    const positions = computePositions(
      makeState(
        list([node('A'), node('B')]),
        {
          A: { width: 40, height: 20 },
          B: { width: 40, height: 60 },
        },
        { align: 'center' },
      ),
    );
    expect(positions.A).toEqual({ x: 0, y: 20 });
    expect(positions.B).toEqual({ x: 104, y: 0 });
  });

  it('lays vertical lists top to bottom', () => {
    const positions = computePositions(
      makeState(list([node('A'), node('B')]), nodes, { orientation: 'vertical' }),
      { columnGap: 64, rowGap: 16 },
    );
    expect(positions).toEqual({
      A: { x: 0, y: 0 },
      B: { x: 0, y: 104 },
    });
  });

  it('right-aligns parallel branches when align is end', () => {
    const positions = computePositions(
      makeState(
        list([parallel([node('B1'), node('B2')], 'end')]),
        nodes,
      ),
    );
    expect(positions.B1?.x).toBe(40);
    expect(positions.B2?.x).toBe(0);
  });
});

describe('computeDiagramRect', () => {
  it('uses the farthest node edges', () => {
    const state = makeState(list([node('A'), node('B')]), {
      A: { width: 40, height: 20 },
      B: { width: 60, height: 40 },
    });
    const positions = computePositions(state, { columnGap: 64 });
    expect(computeDiagramRect(positions, state)).toEqual({
      width: 164,
      height: 40,
    });
  });
});
