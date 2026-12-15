package com.yoao.plugin.api;

import java.util.Collections;
import java.util.List;

public final class PluginContext {

    private final ClassLoader classLoader;
    private final String pluginDirectory;
    private final List<YoaoPlugin> plugins;

    public PluginContext(ClassLoader classLoader, String pluginDirectory, List<YoaoPlugin> plugins) {
        this.classLoader = classLoader;
        this.pluginDirectory = pluginDirectory;
        this.plugins = plugins;
    }

    public ClassLoader getClassLoader() {
        return classLoader;
    }

    public String getPluginDirectory() {
        return pluginDirectory;
    }

    public List<YoaoPlugin> getPlugins() {
        return Collections.unmodifiableList(plugins);
    }
}