package com.yoao.boot.scheduler.handler;

import java.util.ArrayList;
import java.util.List;

/**
 * 定时任务处理器的参数表单定义。
 */
public class JobParameterSchema {

    private String displayName;

    private String description;

    private List<JobParameterDefinition> fields = new ArrayList<>();

    public static JobParameterSchema empty() {
        return new JobParameterSchema();
    }
    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<JobParameterDefinition> getFields() {
        return fields;
    }

    public void setFields(List<JobParameterDefinition> fields) {
        this.fields = fields;
    }
}
