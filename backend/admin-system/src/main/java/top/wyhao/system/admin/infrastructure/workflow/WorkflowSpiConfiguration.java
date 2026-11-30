package top.wyhao.system.admin.infrastructure.workflow;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import top.wyhao.cmn.workflow.spi.HandlerOption;
import top.wyhao.cmn.workflow.spi.HandlerQuery;
import top.wyhao.cmn.workflow.spi.WorkflowOrgProvider;
import top.wyhao.cmn.workflow.spi.WorkflowPermission;
import top.wyhao.cmn.workflow.spi.WorkflowTenantContext;
import top.wyhao.cmn.workflow.spi.WorkflowUserContext;
import top.wyhao.mybatis.query.PageResult;
import top.wyhao.satoken.util.LoginUtil;
import top.wyhao.tenant.context.TenantContextHolder;
import top.wyhao.tenant.util.TenantUtils;

/**
 * 宿主侧 Workflow SPI：对接 Sa-Token / 租户上下文。组织选人首版返回空页，后续接用户/角色查询。
 */
@Configuration
public class WorkflowSpiConfiguration {

    @Bean
    public WorkflowUserContext workflowUserContext() {
        return new WorkflowUserContext() {
            @Override
            public String currentUserId() {
                return String.valueOf(LoginUtil.getUserId());
            }

            @Override
            public List<String> currentPermissions() {
                List<String> flags = new ArrayList<>();
                flags.add("user:" + LoginUtil.getUserId());
                flags.addAll(LoginUtil.getPermissions());
                return flags;
            }

            @Override
            public boolean hasPermission(WorkflowPermission permission) {
                if (LoginUtil.isSuperadmin()) {
                    return true;
                }
                String code = "workflow:" + permission.name().toLowerCase();
                return LoginUtil.hasPermission(code) || LoginUtil.hasPermission("*:*:*");
            }
        };
    }

    @Bean
    public WorkflowTenantContext workflowTenantContext() {
        return new WorkflowTenantContext() {
            @Override
            public String currentTenantId() {
                Long tenantId = TenantContextHolder.getTenantId();
                if (tenantId == null) {
                    return null;
                }
                return String.valueOf(tenantId);
            }

            @Override
            public <T> T runAs(String tenantId, Supplier<T> action) {
                final Object[] box = new Object[1];
                TenantUtils.execute(Long.valueOf(tenantId), () -> box[0] = action.get());
                @SuppressWarnings("unchecked")
                T result = (T) box[0];
                return result;
            }
        };
    }

    @Bean
    public WorkflowOrgProvider workflowOrgProvider() {
        return new WorkflowOrgProvider() {
            @Override
            public List<String> handlerTypes() {
                return List.of("user", "role", "dept");
            }

            @Override
            public PageResult<HandlerOption> search(HandlerQuery query) {
                return PageResult.of(query.page(), query.pageSize(), List.of());
            }
        };
    }
}
