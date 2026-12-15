package com.yoao.boot.permission.sql;

import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.yoao.boot.permission.annotation.DataPermission;
import com.yoao.boot.permission.annotation.DataPermissionIgnore;
import com.yoao.boot.permission.config.DataPermissionProperties;
import com.yoao.boot.permission.context.DataPermissionContext;
import com.yoao.boot.permission.model.DataPermissionCombine;
import com.yoao.boot.permission.model.DataPermissionRule;
import com.yoao.boot.permission.model.DataPermissionScope;
import com.yoao.boot.permission.service.DataPermissionService;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.util.ClassUtils;

public class DataPermissionInnerInterceptor implements InnerInterceptor {

    private final DataPermissionProperties properties;
    private final DataPermissionService dataPermissionService;
    private final DataPermissionSqlBuilder sqlBuilder;

    public DataPermissionInnerInterceptor(DataPermissionProperties properties,
                                          DataPermissionService dataPermissionService,
                                          DataPermissionSqlBuilder sqlBuilder) {
        this.properties = properties;
        this.dataPermissionService = dataPermissionService;
        this.sqlBuilder = sqlBuilder;
    }

    @Override
    public boolean willDoQuery(Executor executor,
                               MappedStatement ms,
                               Object parameter,
                               RowBounds rowBounds,
                               ResultHandler resultHandler,
                               BoundSql boundSql) {
        if (!properties.isEnabled() || DataPermissionContext.ignored()) {
            return true;
        }
        if (isPaginationCount(ms)) {
            return true;
        }
        String sql = boundSql.getSql();
        if (!isSelect(sql)) {
            return true;
        }
        List<DataPermissionRule> rules = resolveRules(ms);
        if (rules.isEmpty()) {
            return true;
        }
        validatePermissionBlocks(sql);
        List<SqlCondition> conditions = resolveConditions(rules);
        String blockAppliedSql = applyPermissionBlock(sql, conditions);
        boolean blockReplaced = !sql.equals(blockAppliedSql);
        sql = blockAppliedSql;
        String authoritySql = replaceAuthorityPlaceholder(sql, conditions);
        boolean authorityReplaced = !sql.equals(authoritySql);
        sql = authoritySql;
        PlaceholderResult placeholderResult = replacePlaceholders(sql, conditions);
        if (blockReplaced || placeholderResult.isReplaced() || authorityReplaced) {
            PluginUtils.mpBoundSql(boundSql).sql(placeholderResult.getSql());
            return true;
        }
        if (conditions.isEmpty() || !hasRenderableCondition(conditions) || !properties.isAutoAppendEnabled()) {
            return true;
        }
        PluginUtils.mpBoundSql(boundSql).sql(appendConditions(sql, conditions));
        return true;
    }

    private boolean isPaginationCount(MappedStatement ms) {
        return ms != null && ms.getId() != null && ms.getId().endsWith("_mpCount");
    }

    @Override
    public void beforeQuery(Executor executor,
                            MappedStatement ms,
                            Object parameter,
                            RowBounds rowBounds,
                            ResultHandler resultHandler,
                            BoundSql boundSql) {
        // SQL is rewritten in willDoQuery, before PaginationInnerInterceptor
        // creates its COUNT query from BoundSql.
    }

    @Override
    public void beforePrepare(org.apache.ibatis.executor.statement.StatementHandler sh, Connection connection, Integer transactionTimeout) {
        // SELECT rewriting is handled in beforeQuery so MyBatis-Plus pagination sees the scoped SQL.
    }

    private List<DataPermissionRule> resolveRules(MappedStatement ms) {
        List<DataPermissionRule> contextRules = DataPermissionContext.currentRules();
        if (!contextRules.isEmpty()) {
            return contextRules;
        }
        return resolveMapperRules(ms);
    }

    private List<DataPermissionRule> resolveMapperRules(MappedStatement ms) {
        if (ms == null || !hasText(ms.getId())) {
            return Collections.<DataPermissionRule>emptyList();
        }
        String statementId = ms.getId();
        int methodSeparator = statementId.lastIndexOf('.');
        if (methodSeparator <= 0 || methodSeparator >= statementId.length() - 1) {
            return Collections.<DataPermissionRule>emptyList();
        }
        String mapperClassName = statementId.substring(0, methodSeparator);
        String methodName = statementId.substring(methodSeparator + 1);
        try {
            Class<?> mapperClass = ClassUtils.forName(mapperClassName, Thread.currentThread().getContextClassLoader());
            Method mapperMethod = findMapperMethod(mapperClass, methodName);
            if (mapperMethod == null || isIgnored(mapperClass, mapperMethod)) {
                return Collections.<DataPermissionRule>emptyList();
            }
            List<DataPermissionRule> rules = new ArrayList<DataPermissionRule>();
            addRules(rules, AnnotatedElementUtils.findMergedRepeatableAnnotations(mapperClass, DataPermission.class));
            addRules(rules, AnnotatedElementUtils.findMergedRepeatableAnnotations(mapperMethod, DataPermission.class));
            return rules.isEmpty() ? Collections.<DataPermissionRule>emptyList() : rules;
        } catch (ClassNotFoundException ex) {
            return Collections.<DataPermissionRule>emptyList();
        }
    }

    private Method findMapperMethod(Class<?> mapperClass, String methodName) {
        Method matched = null;
        for (Method method : mapperClass.getMethods()) {
            if (!methodName.equals(method.getName())) {
                continue;
            }
            if (matched != null) {
                return method;
            }
            matched = method;
        }
        return matched;
    }

    private boolean isIgnored(Class<?> mapperClass, Method mapperMethod) {
        return AnnotatedElementUtils.hasAnnotation(mapperClass, DataPermissionIgnore.class)
            || AnnotatedElementUtils.hasAnnotation(mapperMethod, DataPermissionIgnore.class);
    }

    private void addRule(List<DataPermissionRule> rules, DataPermissionRule rule) {
        if (!rules.contains(rule)) {
            rules.add(rule);
        }
    }

    private void addRules(List<DataPermissionRule> rules, Iterable<DataPermission> annotations) {
        if (annotations == null) {
            return;
        }
        for (DataPermission annotation : annotations) {
            addRule(rules, DataPermissionRule.from(annotation));
        }
    }

    private List<SqlCondition> resolveConditions(List<DataPermissionRule> rules) {
        List<SqlCondition> conditions = new ArrayList<SqlCondition>();
        for (DataPermissionRule rule : rules) {
            DataPermissionScope scope = dataPermissionService.resolveScope(rule);
            // ALL is a user-level decision. Once it is effective, no other
            // marker on the same statement may reintroduce a restriction.
            if (scope != null && scope.isUnrestricted()) {
                conditions.clear();
                conditions.add(new SqlCondition(DataPermissionCombine.AND, "", null, true));
                return conditions;
            }
            String condition = sqlBuilder.buildCondition(rule, scope);
            if (hasText(condition)) {
                conditions.add(new SqlCondition(DataPermissionCombine.AND, condition,
                    scope == null ? null : scope.getAuthoritySql(), false));
            } else if (scope != null && hasText(scope.getAuthoritySql())) {
                conditions.add(new SqlCondition(DataPermissionCombine.AND, "", scope.getAuthoritySql(), false));
            }
        }
        return conditions;
    }

    private PlaceholderResult replacePlaceholders(String sql, List<SqlCondition> conditions) {
        String result = sql;
        boolean replaced = false;
        String expression = conditions.isEmpty() ? "" : buildExpression(conditions);
        if (hasText(properties.getPlaceholder()) && result.contains(properties.getPlaceholder())) {
            String replacement = hasText(expression) ? " and " + expression : "";
            result = result.replace(properties.getPlaceholder(), replacement);
            replaced = true;
        }
        if (hasText(properties.getConditionPlaceholder()) && result.contains(properties.getConditionPlaceholder())) {
            String replacement = hasText(expression) ? expression : "1 = 1";
            result = result.replace(properties.getConditionPlaceholder(), replacement);
            replaced = true;
        }
        return new PlaceholderResult(replaced, result);
    }

    private String replaceAuthorityPlaceholder(String sql, List<SqlCondition> conditions) {
        String marker = properties.getAuthorityPlaceholder();
        if (!hasText(marker) || !sql.contains(marker)) {
            return sql;
        }
        String authoritySql = "";
        boolean unrestricted = false;
        for (SqlCondition condition : conditions) {
            if (condition.isUnrestricted()) {
                unrestricted = true;
                break;
            }
            if (hasText(condition.getAuthoritySql())) {
                authoritySql = condition.getAuthoritySql();
                break;
            }
        }
        if (unrestricted) {
            throw new IllegalStateException(
                "ALL data permission requires a complete "
                    + properties.getBlockStartMarker() + " ... "
                    + properties.getBlockEndMarker() + " block around the business predicate");
        }
        return sql.replace(marker, hasText(authoritySql)
            ? authoritySql : "select null where 1 = 0");
    }

    private void validatePermissionBlocks(String sql) {
        String start = properties.getBlockStartMarker();
        String end = properties.getBlockEndMarker();
        if (!hasText(start) || !hasText(end)) {
            return;
        }
        int cursor = 0;
        int openBlocks = 0;
        while (cursor < sql.length()) {
            int startIndex = sql.indexOf(start, cursor);
            int endIndex = sql.indexOf(end, cursor);
            if (startIndex < 0 && endIndex < 0) {
                break;
            }
            if (endIndex >= 0 && (startIndex < 0 || endIndex < startIndex)) {
                throw new IllegalStateException(
                    "Data permission block end marker appears before its start marker");
            }
            openBlocks++;
            cursor = startIndex + start.length();
            int closingIndex = sql.indexOf(end, cursor);
            if (closingIndex < 0) {
                throw new IllegalStateException(
                    "Data permission block start marker has no matching end marker");
            }
            openBlocks--;
            cursor = closingIndex + end.length();
        }
        if (openBlocks != 0) {
            throw new IllegalStateException("Data permission block markers must be paired");
        }
    }

    private String applyPermissionBlock(String sql, List<SqlCondition> conditions) {
        String start = properties.getBlockStartMarker();
        String end = properties.getBlockEndMarker();
        if (!hasText(start) || !hasText(end)) {
            return sql;
        }
        boolean unrestricted = false;
        for (SqlCondition condition : conditions) {
            if (condition.isUnrestricted()) {
                unrestricted = true;
                break;
            }
        }
        String result = sql;
        int searchFrom = 0;
        while (true) {
            int startIndex = result.indexOf(start, searchFrom);
            if (startIndex < 0) {
                return result;
            }
            int endIndex = result.indexOf(end, startIndex + start.length());
            if (endIndex < 0) {
                // Do not guess the business SQL shape when the marker pair is
                // incomplete. Leave it untouched so the configuration error
                // is visible instead of deleting unrelated predicates.
                return result;
            }
            result = result.substring(0, startIndex)
                + (unrestricted ? "" : result.substring(startIndex + start.length(), endIndex))
                + result.substring(endIndex + end.length());
            if (!unrestricted) {
                searchFrom = startIndex;
            }
        }
    }

    private String appendConditions(String sql, List<SqlCondition> conditions) {
        String condition = buildExpression(conditions);
        String trimmed = sql.trim();
        String lower = trimmed.toLowerCase();
        int orderIndex = lastKeywordIndex(lower, " order by ");
        int limitIndex = lastKeywordIndex(lower, " limit ");
        int cutIndex = minPositive(orderIndex, limitIndex);
        String head = cutIndex >= 0 ? trimmed.substring(0, cutIndex) : trimmed;
        String tail = cutIndex >= 0 ? trimmed.substring(cutIndex) : "";
        String glue = containsWhere(head) ? " and " : " where ";
        return head + glue + condition + tail;
    }

    private String buildExpression(List<SqlCondition> conditions) {
        StringBuilder expression = new StringBuilder();
        int rendered = 0;
        for (SqlCondition condition : conditions) {
            if (!hasText(condition.getSql())) {
                continue;
            }
            if (rendered > 0) {
                expression.append(DataPermissionCombine.OR == condition.getCombine() ? " or " : " and ");
            }
            expression.append('(').append(condition.getSql()).append(')');
            rendered++;
        }
        return expression.toString();
    }

    private boolean hasRenderableCondition(List<SqlCondition> conditions) {
        for (SqlCondition condition : conditions) {
            if (hasText(condition.getSql())) {
                return true;
            }
        }
        return false;
    }

    private int minPositive(int left, int right) {
        if (left < 0) {
            return right;
        }
        if (right < 0) {
            return left;
        }
        return Math.min(left, right);
    }

    private int lastKeywordIndex(String sql, String keyword) {
        return sql.lastIndexOf(keyword);
    }

    private boolean containsWhere(String sql) {
        return sql.toLowerCase().contains(" where ");
    }

    private boolean isSelect(String sql) {
        if (sql == null) {
            return false;
        }
        String trimmed = sql.trim().toLowerCase();
        return trimmed.startsWith("select") || trimmed.startsWith("with");
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static final class PlaceholderResult {
        private final boolean replaced;
        private final String sql;

        private PlaceholderResult(boolean replaced, String sql) {
            this.replaced = replaced;
            this.sql = sql;
        }

        private boolean isReplaced() {
            return replaced;
        }

        private String getSql() {
            return sql;
        }
    }

    private static final class SqlCondition {
        private final DataPermissionCombine combine;
        private final String sql;
        private final String authoritySql;
        private final boolean unrestricted;

        private SqlCondition(DataPermissionCombine combine, String sql, String authoritySql, boolean unrestricted) {
            this.combine = combine;
            this.sql = sql;
            this.authoritySql = authoritySql;
            this.unrestricted = unrestricted;
        }

        private DataPermissionCombine getCombine() {
            return combine;
        }

        private String getSql() {
            return sql;
        }

        private String getAuthoritySql() {
            return authoritySql;
        }

        private boolean isUnrestricted() {
            return unrestricted;
        }
    }
}
