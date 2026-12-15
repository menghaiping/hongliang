package com.yoao.boot.plugin;

public final class PluginRuntimeHolder {

    private static volatile PluginEnvironment environment;

    private PluginRuntimeHolder() {
    }

    public static void setEnvironment(PluginEnvironment pluginEnvironment) {
        environment = pluginEnvironment;
    }

    public static PluginEnvironment getEnvironment() {
        return environment;
    }

    public static void clearEnvironment() {
        environment = null;
    }
}