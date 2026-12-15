package com.yoao.plugin.api;

public interface YoaoPlugin {

    String getId();

    default void start(PluginContext context) {
    }

    default void stop(PluginContext context) {
    }
}