package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量添加部门成员")
public class DepartmentMemberAddRequest {

    @NotEmpty
    @Valid
    @Schema(description = "成员项")
    private List<DepartmentMemberAddItem> items;
}
