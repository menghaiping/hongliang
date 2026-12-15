package com.yoao.boot.scheduler.handler;

/**
 * 定时任务参数下拉选项。
 *
 * 基础调度模块不依赖 Lombok，避免业务插件的编译依赖泄漏到基础能力。
 */
public class JobParameterOption {

    private String label;

    private String value;

    public JobParameterOption() {
    }

    public JobParameterOption(String label, String value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
