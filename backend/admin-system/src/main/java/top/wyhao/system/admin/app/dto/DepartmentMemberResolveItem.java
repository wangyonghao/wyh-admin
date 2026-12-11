package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮箱解析结果项。
 */
@Data
@Schema(description = "部门成员邮箱解析项")
public class DepartmentMemberResolveItem {

    @Schema(description = "规范化邮箱")
    private String email;

    @Schema(description = "REGISTERED / UNREGISTERED / INVALID / ALREADY_MEMBER")
    private String status;

    @Schema(description = "用户 ID（已注册时）")
    private Long userId;

    @Schema(description = "显示名称")
    private String displayName;

    @Schema(description = "当前主部门名称")
    private String primaryDepartmentName;

    @Schema(description = "当前是否已是本部门成员")
    private Boolean alreadyMember;

    @Schema(description = "当前在本部门是否主部门")
    private Boolean primaryInDepartment;
}
