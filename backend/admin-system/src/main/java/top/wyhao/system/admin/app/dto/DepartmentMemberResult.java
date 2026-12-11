package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 部门成员。
 */
@Data
@Schema(description = "部门成员")
public class DepartmentMemberResult {

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "显示名称")
    private String displayName;

    @Schema(description = "用户名 / 工号展示")
    private String username;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "所在部门 ID")
    private Long departmentId;

    @Schema(description = "所在部门名称")
    private String departmentName;

    @Schema(description = "是否主部门")
    private Boolean primary;

    @Schema(description = "成员状态：JOINED / INVITED")
    private String status;
}
