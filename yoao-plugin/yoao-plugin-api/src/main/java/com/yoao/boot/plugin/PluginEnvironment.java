package com.yoao.boot.plugin;

import java.util.Collections;
import java.util.List;

public final class PluginEnvironment {

    private final ClassLoader classLoader;
    private final List<PluginDescriptor> descriptors;
    private final String systemName;

    public PluginEnvironment(ClassLoader classLoader, List<PluginDescriptor> descriptors, String systemName) {
        this.classLoader = classLoader;
        this.descriptors = descriptors;
        this.systemName = systemName;
    }

    public ClassLoader getClassLoader() {
        return classLoader;
    }

    public List<PluginDescriptor> getDescriptors() {
        return Collections.unmodifiableList(descriptors);
    }

    public String getSystemName() {
        return systemName;
    }

    public PluginDescriptor findDescriptor(String pluginId) {
        for (PluginDescriptor descriptor : descriptors) {
            if (descriptor.getId().equals(pluginId)) {
                return descriptor;
            }
        }
        return null;
    }
}