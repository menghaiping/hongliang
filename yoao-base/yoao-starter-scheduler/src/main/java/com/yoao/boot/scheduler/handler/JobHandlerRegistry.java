package com.yoao.boot.scheduler.handler;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 任务处理器注册表，按 jobKey 路由到对应的业务处理器。
 */
public class JobHandlerRegistry {

    private final Map<String, JobHandler> handlerMap;

    private final Map<String, String> handlerDescriptions;

    public JobHandlerRegistry(List<JobHandler> handlers) {
        Map<String, JobHandler> map = new LinkedHashMap<String, JobHandler>();
        Map<String, String> descriptions = new LinkedHashMap<String, String>();
        if (handlers != null) {
            for (JobHandler handler : handlers) {
                String key = normalize(handler.jobKey());
                if (key == null) {
                    throw new IllegalStateException("任务处理器 jobKey 不能为空：" + handler.getClass().getName());
                }
                if (map.containsKey(key)) {
                    throw new IllegalStateException("任务处理器 jobKey 重复：" + key);
                }
                map.put(key, handler);
                descriptions.put(key, handler.displayName());
            }
        }
        this.handlerMap = Collections.unmodifiableMap(map);
        this.handlerDescriptions = Collections.unmodifiableMap(descriptions);
    }

    public boolean supports(String jobKey) {
        return handlerMap.containsKey(normalize(jobKey));
    }

    public Map<String, String> supportedHandlers() {
        return handlerDescriptions;
    }

    /**
     * 返回处理器声明的参数表单定义，供管理端动态渲染。
     */
    public Map<String, JobParameterSchema> supportedHandlerSchemas() {
        Map<String, JobParameterSchema> schemas = new LinkedHashMap<String, JobParameterSchema>();
        for (Map.Entry<String, JobHandler> entry : handlerMap.entrySet()) {
            JobParameterSchema schema = entry.getValue().parameterSchema();
            schemas.put(entry.getKey(), schema == null ? JobParameterSchema.empty() : schema);
        }
        return schemas;
    }

    public void execute(String jobKey, JobExecutionContext context) {
        String key = normalize(jobKey);
        JobHandler handler = handlerMap.get(key);
        if (handler == null) {
            throw new IllegalArgumentException("未注册任务处理器：" + jobKey);
        }
        handler.execute(context);
    }

    private String normalize(String jobKey) {
        if (jobKey == null) {
            return null;
        }
        String normalized = jobKey.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}