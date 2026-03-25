package com.example.satoken.interceptor;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.StpSession;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.*;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Intercepts({
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, org.apache.ibatis.session.RowBounds.class, org.apache.ibatis.session.ResultHandler.class}),
    @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
@Component
public class TenantInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 获取当前租户ID
        Long tenantId = getCurrentTenantId();
        if (tenantId == null) {
            return invocation.proceed();  // 无租户信息，直接执行
        }

        // 获取SQL和参数
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];
        BoundSql boundSql = ms.getBoundSql(parameter);
        String sql = boundSql.getSql();

        // 判断是否需要自动加tenant_id
        if (needAddTenantId(sql)) {
            sql = addTenantIdCondition(sql, tenantId);
        }

        // 执行修改后的SQL
        return invocation.proceed();
    }

    private Long getCurrentTenantId() {
        try {
            StpSession session = StpUtil.getSession(false);
            return session != null ? (Long) session.get("tenantId") : null;
        } catch (NotLoginException e) {
            return null;
        }
    }

    private boolean needAddTenantId(String sql) {
        // 排除不需要加租户隔离的表
        String[] excludeTables = {"tenant", "system_config"};
        for (String table : excludeTables) {
            if (sql.toLowerCase().contains(table)) {
                return false;
            }
        }
        // 如果SQL中没有tenant_id，需要自动添加
        return !sql.toLowerCase().contains("tenant_id");
    }

    private String addTenantIdCondition(String sql, Long tenantId) {
        // 简单实现：在WHERE后面追加tenant_id条件
        String upperSql = sql.toUpperCase();
        if (upperSql.contains("WHERE")) {
            return sql.replaceFirst("WHERE", "WHERE tenant_id = " + tenantId + " AND");
        } else {
            return sql + " WHERE tenant_id = " + tenantId;
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
