package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "停用部门拦截项")
public class DepartmentDeactivateBlockers {

    @Schema(description = "是否可停用")
    private boolean canDeactivate;

    @Schema(description = "部门名称")
    private String departmentName;

    @Schema(description = "直属成员数（含兼职）")
    private long directMemberCount;

    @Schema(description = "下级部门数")
    private long childCount;
}
