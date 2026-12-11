package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "移除部门成员")
public class DepartmentMemberRemoveRequest {

    @NotEmpty
    @Schema(description = "用户 ID 列表")
    private List<Long> userIds;
}
