package com.yoao.boot.plugin;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

@Component
public class PluginShutdownListener implements ApplicationListener<ContextClosedEvent> {

    private final PluginManager pluginManager;

    public PluginShutdownListener(PluginManager pluginManager) {
        this.pluginManager = pluginManager;
    }

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        pluginManager.shutdown();
    }
}