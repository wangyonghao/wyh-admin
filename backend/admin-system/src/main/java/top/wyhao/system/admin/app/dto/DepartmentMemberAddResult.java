package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "添加部门成员结果")
public class DepartmentMemberAddResult {

    @Schema(description = "成功加入人数")
    private int added;

    @Schema(description = "发出邀请人数")
    private int invited;

    @Schema(description = "跳过人数")
    private int skipped;
}
