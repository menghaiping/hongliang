package com.yoao.boot.scheduler.handler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 定时任务参数字段定义。
 *
 * 处理器只描述字段，不负责页面实现；管理端根据这些元数据渲染表单，
 * 保存时再将表单值组装为处理器原本需要的 params JSON。
 */
public class JobParameterDefinition {

    private String key;

    private String label;

    /**
     * TEXT、TEXTAREA、NUMBER、BOOLEAN、SELECT、LIST、KEY_VALUE。
     */
    private String type = "TEXT";

    private boolean required;

    private String description;

    private Object defaultValue;

    private List<JobParameterOption> options;

    /**
     * 字典编码。填写后前端使用系统字典渲染中文下拉。
     */
    private String dictCode;

    /**
     * 字典取值字段，默认 code，可按需要改为 value。
     */
    private String dictValueField = "code";

    /**
     * 简单显示条件，例如 field=targetSourceType、equals=SQL。
     */
    private Map<String, Object> visibleWhen = new LinkedHashMap<>();

    public static JobParameterDefinition create(String key, String label, String type, boolean required) {
        JobParameterDefinition definition = new JobParameterDefinition();
        definition.setKey(key);
        definition.setLabel(label);
        definition.setType(type);
        definition.setRequired(required);
        return definition;
    }
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(Object defaultValue) {
        this.defaultValue = defaultValue;
    }

    public List<JobParameterOption> getOptions() {
        return options;
    }

    public void setOptions(List<JobParameterOption> options) {
        this.options = options;
    }

    public String getDictCode() {
        return dictCode;
    }

    public void setDictCode(String dictCode) {
        this.dictCode = dictCode;
    }

    public String getDictValueField() {
        return dictValueField;
    }

    public void setDictValueField(String dictValueField) {
        this.dictValueField = dictValueField;
    }

    public Map<String, Object> getVisibleWhen() {
        return visibleWhen;
    }

    public void setVisibleWhen(Map<String, Object> visibleWhen) {
        this.visibleWhen = visibleWhen;
    }
}
