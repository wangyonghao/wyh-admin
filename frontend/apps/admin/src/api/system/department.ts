import http, { download } from '#/utils/request';

/* ==================== API 定义 ==================== */
export const departmentApi = {
  /** 查询部门列表 */
  tree: (query: DepartmentQuery) => {
    return http.get<DepartmentResult[]>(`/system/department/tree`, { params: query });
  },
  /** 查询部门详情 */
  get: (id: string) => {
    return http.get<DepartmentResult>(`/system/department/${id}`);
  },
  /** 新增部门 */
  create: (data: DepartmentWrite) => {
    return http.post<boolean>(`/system/department`, data);
  },
  /** 修改部门 */
  update: (data: DepartmentWrite, id: string) => {
    return http.patch(`/system/department/${id}`, data);
  },
  /** 删除部门 */
  delete: (id: string) => {
    return http.delete(`/system/department`, { data: { ids: [id] } });
  },
  /** 导出部门 */
  export: (query: DepartmentQuery) => {
    return download(`/system/department/export`, { params: query }, '部门.xlsx');
  },
  /** 查询部门字典树 */
  option: (query: { keyword: string | unknown }) => {
    return http.get<DepartmentResult[]>(`/system/department/dict/tree`, { params: query });
  },
  deactivateCheck: (id: string) => {
    return http.get<DepartmentDeactivateBlockers>(`/system/department/${id}/deactivate-check`);
  },
  deactivate: (id: string) => {
    return http.post(`/system/department/${id}/deactivate`);
  },
  members: (id: string, includeChildren = false) => {
    return http.get<DepartmentMember[]>(`/system/department/${id}/member`, {
      params: { includeChildren },
    });
  },
  resolveMembers: (id: string, emails: string[]) => {
    return http.post<DepartmentMemberResolveItem[]>(`/system/department/${id}/member/resolve`, {
      emails,
    });
  },
  addMembers: (id: string, items: DepartmentMemberAddItem[]) => {
    return http.post<DepartmentMemberAddResult>(`/system/department/${id}/member`, { items });
  },
  removeMembers: (id: string, userIds: string[]) => {
    return http.delete(`/system/department/${id}/member`, { data: { userIds } });
  },
  adjustMember: (
    id: string,
    userId: string,
    data: { targetDepartmentId: string; primary?: boolean },
  ) => {
    return http.patch(`/system/department/${id}/member/${userId}`, data);
  },
};

/* ==================== Schema 定义 ==================== */
/** 部门类型 */
export interface DepartmentResult {
  id: string;
  parentId: string;
  name: string;
  code: string;
  type: string;
  sort: number;
  status: 1 | 2;
  isBuiltin: boolean;
  description: string;
  path?: string;
  directMemberCount?: number;
  totalMemberCount?: number;
  childCount?: number;
  createUserString: string;
  createTime: string;
  updateUserString: string;
  updateTime: string;
  children: DepartmentResult[];
}
export interface DepartmentQuery {
  keyword?: string;
  status?: number;
}

/** 部门新增或修改请求。type 与库列 varchar(20) 一致，为字符串。 */
export interface DepartmentWrite {
  id?: string;
  parentId?: string | null;
  code?: string;
  name?: string;
  type: string;
  sort: number;
  description: string;
  status: 1 | 2;
}

export interface DepartmentDeactivateBlockers {
  canDeactivate: boolean;
  departmentName: string;
  directMemberCount: number;
  childCount: number;
}

export interface DepartmentMember {
  userId: string;
  displayName: string;
  username: string;
  email: string;
  departmentId: string;
  departmentName: string;
  primary: boolean;
  status: 'JOINED' | 'INVITED';
}

export interface DepartmentMemberResolveItem {
  email: string;
  status: 'REGISTERED' | 'UNREGISTERED' | 'INVALID' | 'ALREADY_MEMBER';
  userId?: string;
  displayName?: string;
  primaryDepartmentName?: string;
  alreadyMember?: boolean;
  primaryInDepartment?: boolean;
}

export interface DepartmentMemberAddItem {
  email: string;
  primary: boolean;
}

export interface DepartmentMemberAddResult {
  added: number;
  invited: number;
  skipped: number;
}
