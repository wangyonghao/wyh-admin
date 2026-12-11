package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "添加部门成员项")
public class DepartmentMemberAddItem {

    @NotBlank
    @Email
    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "是否设为主部门；已有主部门时 false 表示兼职")
    private Boolean primary = true;
}
