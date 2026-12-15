package com.yoao.boot.plugin;

import java.util.ArrayList;
import java.util.List;

public final class PluginSummary {

    private final String id;
    private final String name;
    private final String version;
    private final boolean enabled;
    private final int order;
    private final List<String> dependsOn;
    private final List<String> system;

    public PluginSummary(String id, String name, String version, boolean enabled, int order, List<String> dependsOn, List<String> system) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.enabled = enabled;
        this.order = order;
        this.dependsOn = dependsOn;
        this.system = system;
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
}