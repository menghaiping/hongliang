package com.yoao.boot.plugin;

import java.util.ArrayList;
import java.util.List;

public final class PluginDetailView {

    private final String id;
    private final String name;
    private final String version;
    private final String mainClass;
    private final String autoConfiguration;
    private final boolean enabled;
    private final int order;
    private final List<String> dependsOn;
    private final List<String> system;
    private final boolean loaded;

    public PluginDetailView(String id, String name, String version, String mainClass, String autoConfiguration, boolean enabled, int order, List<String> dependsOn, List<String> system, boolean loaded) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.mainClass = mainClass;
        this.autoConfiguration = autoConfiguration;
        this.enabled = enabled;
        this.order = order;
        this.dependsOn = dependsOn;
        this.system = system;
        this.loaded = loaded;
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

    public boolean isEnabled() {
        return enabled;
    }

    public int getOrder() {
        return order;
    }

    public List<String> getDependsOn() {
        return new ArrayList<String>(dependsOn);
    }

    public List<String> getSystem() {
        return new ArrayList<String>(system);
    }

    public boolean isLoaded() {
        return loaded;
    }
}