package com.yoao.boot.plugin;

import java.util.Collections;
import java.util.List;

public final class PluginDescriptor {

    private final String id;
    private final String name;
    private final String version;
    private final String mainClass;
    private final String autoConfiguration;
    private final List<String> dependsOn;
    private final List<String> system;
    private final int order;
    private final boolean enabled;

    public PluginDescriptor(String id, String name, String version, String mainClass, String autoConfiguration, List<String> dependsOn, List<String> system, int order, boolean enabled) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.mainClass = mainClass;
        this.autoConfiguration = autoConfiguration;
        this.dependsOn = dependsOn;
        this.system = system;
        this.order = order;
        this.enabled = enabled;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getMainClass() {
        return mainClass;
    }

    public String getAutoConfiguration() {
        return autoConfiguration;
    }

    public List<String> getDependsOn() {
        return Collections.unmodifiableList(dependsOn);
    }

    public List<String> getSystem() {
        return Collections.unmodifiableList(system);
    }

    public int getOrder() {
        return order;
    }

    public boolean isEnabled() {
        return enabled;
    }
}