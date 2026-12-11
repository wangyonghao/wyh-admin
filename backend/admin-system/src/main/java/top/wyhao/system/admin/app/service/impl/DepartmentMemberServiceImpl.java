package top.wyhao.system.admin.app.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.wyhao.system.admin.app.dto.DepartmentMemberAddItem;
import top.wyhao.system.admin.app.dto.DepartmentMemberAddRequest;
import top.wyhao.system.admin.app.dto.DepartmentMemberAddResult;
import top.wyhao.system.admin.app.dto.DepartmentMemberAdjustRequest;
import top.wyhao.system.admin.app.dto.DepartmentMemberRemoveRequest;
import top.wyhao.system.admin.app.dto.DepartmentMemberResolveItem;
import top.wyhao.system.admin.app.dto.DepartmentMemberResolveRequest;
import top.wyhao.system.admin.app.dto.DepartmentMemberResult;
import top.wyhao.system.admin.app.service.DepartmentMemberService;
import top.wyhao.system.admin.app.service.MembershipService;
import top.wyhao.system.admin.domain.exception.DepartmentException;
import top.wyhao.system.admin.domain.gateway.DepartmentRepository;
import top.wyhao.system.admin.domain.gateway.UserRepository;
import top.wyhao.system.admin.domain.model.Department;
import top.wyhao.system.admin.domain.model.Membership;
import top.wyhao.system.admin.domain.model.MembershipStatus;
import top.wyhao.system.admin.domain.model.User;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentMemberServiceImpl implements DepartmentMemberService {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final MembershipService membershipService;

    @Override
    public List<DepartmentMemberResult> listMembers(Long departmentId, boolean includeChildren) {
        requireDepartment(departmentId);
        Set<Long> departmentIds = resolveDepartmentIds(departmentId, includeChildren);
        Map<Long, Department> departmentMap = loadDepartments(departmentIds);

        Map<Long, Membership> membershipByUser = new LinkedHashMap<>();
        for (Membership membership : membershipService.listDepartmentMemberships(departmentIds)) {
            membershipByUser.putIfAbsent(membership.getUserId(), membership);
        }

        Map<Long, User> users = new LinkedHashMap<>();
        for (User user : userRepository.listByIds(new ArrayList<>(membershipByUser.keySet()))) {
            users.put(user.getId(), user);
        }
        for (User user : userRepository.listByDepartmentIds(departmentIds)) {
            users.putIfAbsent(user.getId(), user);
            membershipByUser.putIfAbsent(user.getId(), null);
        }

        List<DepartmentMemberResult> results = new ArrayList<>();
        for (Map.Entry<Long, User> entry : users.entrySet()) {
            Long userId = entry.getKey();
            User user = entry.getValue();
            Membership membership = membershipByUser.get(userId);
            Long memberDeptId = membership != null ? membership.getScopeId() : user.getDepartmentId();
            if (memberDeptId == null || !departmentIds.contains(memberDeptId)) {
                continue;
            }
            DepartmentMemberResult row = new DepartmentMemberResult();
            row.setUserId(userId);
            row.setDisplayName(StrUtil.blankToDefault(user.getDisplayName(), user.getUsername()));
            row.setUsername(user.getUsername());
            row.setEmail(user.getEmail());
            row.setDepartmentId(memberDeptId);
            Department dept = departmentMap.get(memberDeptId);
            row.setDepartmentName(dept != null ? dept.getName() : null);
            boolean primary = membership != null
                    ? Boolean.TRUE.equals(membership.getIsPrimary())
                    : Objects.equals(user.getDepartmentId(), memberDeptId);
            row.setPrimary(primary);
            Integer status = membership != null ? membership.getStatus() : MembershipStatus.NORMAL.getValue();
            row.setStatus(Objects.equals(status, MembershipStatus.INVITED.getValue()) ? "INVITED" : "JOINED");
            results.add(row);
        }
        return results;
    }

    @Override
    public List<DepartmentMemberResolveItem> resolveEmails(Long departmentId, DepartmentMemberResolveRequest request) {
        requireDepartment(departmentId);
        Map<Long, String> deptNames = departmentRepository.listByQuery(null).stream()
                .collect(Collectors.toMap(Department::getId, Department::getName, (a, b) -> a));

        Map<Long, Membership> membershipByUser = membershipService.listDepartmentMemberships(List.of(departmentId))
                .stream()
                .collect(Collectors.toMap(Membership::getUserId, m -> m, (a, b) -> a));

        List<DepartmentMemberResolveItem> items = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String raw : CollUtil.emptyIfNull(request.getEmails())) {
            String email = normalizeEmail(raw);
            if (StrUtil.isBlank(email) || !seen.add(email)) {
                continue;
            }
            DepartmentMemberResolveItem item = new DepartmentMemberResolveItem();
            item.setEmail(email);
            if (!Validator.isEmail(email)) {
                item.setStatus("INVALID");
                items.add(item);
                continue;
            }
            User user = userRepository.findByEmail(email);
            if (user == null) {
                item.setStatus("UNREGISTERED");
                items.add(item);
                continue;
            }
            item.setUserId(user.getId());
            item.setDisplayName(StrUtil.blankToDefault(user.getDisplayName(), user.getUsername()));
            Membership inDept = membershipByUser.get(user.getId());
            boolean legacyPrimary = Objects.equals(user.getDepartmentId(), departmentId);
            if (inDept != null || legacyPrimary) {
                item.setStatus("ALREADY_MEMBER");
                item.setAlreadyMember(true);
                item.setPrimaryInDepartment(inDept != null
                        ? Boolean.TRUE.equals(inDept.getIsPrimary())
                        : legacyPrimary);
            } else {
                item.setStatus("REGISTERED");
                item.setAlreadyMember(false);
            }
            if (user.getDepartmentId() != null) {
                item.setPrimaryDepartmentName(deptNames.get(user.getDepartmentId()));
            }
            items.add(item);
        }
        return items;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DepartmentMemberAddResult addMembers(Long departmentId, DepartmentMemberAddRequest request) {
        requireDepartment(departmentId);
        DepartmentMemberAddResult result = new DepartmentMemberAddResult();
        for (DepartmentMemberAddItem item : CollUtil.emptyIfNull(request.getItems())) {
            String email = normalizeEmail(item.getEmail());
            if (StrUtil.isBlank(email) || !Validator.isEmail(email)) {
                result.setSkipped(result.getSkipped() + 1);
                continue;
            }
            User user = userRepository.findByEmail(email);
            if (user == null) {
                // 未注册邀请需独立邀请链路；本期计入 invited 占位，实际不落库。
                result.setInvited(result.getInvited() + 1);
                continue;
            }
            boolean primary = item.getPrimary() == null || item.getPrimary();
            if (!primary && user.getDepartmentId() == null) {
                primary = true;
            }
            membershipService.ensureDepartmentMembership(user.getId(), departmentId, primary);
            if (primary) {
                User patch = new User();
                patch.setId(user.getId());
                patch.setDepartmentId(departmentId);
                userRepository.updatePartial(patch);
            }
            result.setAdded(result.getAdded() + 1);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMembers(Long departmentId, DepartmentMemberRemoveRequest request) {
        requireDepartment(departmentId);
        for (Long userId : CollUtil.emptyIfNull(request.getUserIds())) {
            User user = userRepository.findById(userId);
            if (user == null) {
                continue;
            }
            membershipService.removeDepartmentMembership(userId, departmentId);
            if (Objects.equals(user.getDepartmentId(), departmentId)) {
                userRepository.clearDepartmentId(userId);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustMember(Long departmentId, Long userId, DepartmentMemberAdjustRequest request) {
        requireDepartment(departmentId);
        requireDepartment(request.getTargetDepartmentId());
        User user = userRepository.findById(userId);
        if (user == null) {
            throw DepartmentException.memberNotFound(userId);
        }
        boolean wasMember = membershipService.listDepartmentMemberships(List.of(departmentId)).stream()
                .anyMatch(m -> Objects.equals(m.getUserId(), userId))
                || Objects.equals(user.getDepartmentId(), departmentId);
        if (!wasMember) {
            throw DepartmentException.memberNotFound(userId);
        }
        boolean primary = request.getPrimary() == null || request.getPrimary();
        membershipService.removeDepartmentMembership(userId, departmentId);
        membershipService.ensureDepartmentMembership(userId, request.getTargetDepartmentId(), primary);
        if (primary) {
            User patch = new User();
            patch.setId(userId);
            patch.setDepartmentId(request.getTargetDepartmentId());
            userRepository.updatePartial(patch);
        } else if (Objects.equals(user.getDepartmentId(), departmentId)) {
            userRepository.clearDepartmentId(userId);
        }
    }

    private Department requireDepartment(Long departmentId) {
        Department department = departmentRepository.findById(departmentId);
        if (department == null) {
            throw DepartmentException.notFound(departmentId);
        }
        return department;
    }

    private Set<Long> resolveDepartmentIds(Long departmentId, boolean includeChildren) {
        Set<Long> ids = new HashSet<>();
        ids.add(departmentId);
        if (includeChildren) {
            for (Department child : departmentRepository.listChildren(departmentId)) {
                ids.add(child.getId());
            }
        }
        return ids;
    }

    private Map<Long, Department> loadDepartments(Collection<Long> departmentIds) {
        Map<Long, Department> map = new HashMap<>();
        for (Department department : departmentRepository.listByQuery(null)) {
            if (departmentIds.contains(department.getId())) {
                map.put(department.getId(), department);
            }
        }
        return map;
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
