package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "调整成员部门")
public class DepartmentMemberAdjustRequest {

    @NotNull
    @Schema(description = "目标部门 ID")
    private Long targetDepartmentId;

    @Schema(description = "是否设为目标部门的主部门")
    private Boolean primary = true;
}
