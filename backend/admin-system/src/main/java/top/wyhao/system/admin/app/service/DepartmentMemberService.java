package top.wyhao.system.admin.app.service;

import top.wyhao.system.admin.app.dto.DepartmentMemberAddRequest;
import top.wyhao.system.admin.app.dto.DepartmentMemberAddResult;
import top.wyhao.system.admin.app.dto.DepartmentMemberAdjustRequest;
import top.wyhao.system.admin.app.dto.DepartmentMemberRemoveRequest;
import top.wyhao.system.admin.app.dto.DepartmentMemberResolveItem;
import top.wyhao.system.admin.app.dto.DepartmentMemberResolveRequest;
import top.wyhao.system.admin.app.dto.DepartmentMemberResult;

import java.util.List;

/**
 * 部门成员。
 */
public interface DepartmentMemberService {

    List<DepartmentMemberResult> listMembers(Long departmentId, boolean includeChildren);

    List<DepartmentMemberResolveItem> resolveEmails(Long departmentId, DepartmentMemberResolveRequest request);

    DepartmentMemberAddResult addMembers(Long departmentId, DepartmentMemberAddRequest request);

    void removeMembers(Long departmentId, DepartmentMemberRemoveRequest request);

    void adjustMember(Long departmentId, Long userId, DepartmentMemberAdjustRequest request);
}
