package top.wyhao.system.admin.app.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "解析待添加成员邮箱")
public class DepartmentMemberResolveRequest {

    @NotEmpty
    @Schema(description = "邮箱列表")
    private List<String> emails;
}
