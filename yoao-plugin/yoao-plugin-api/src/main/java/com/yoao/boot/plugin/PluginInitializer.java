package com.yoao.boot.plugin;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class PluginInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final PluginManager pluginManager;

    public PluginInitializer(PluginManager pluginManager) {
        this.pluginManager = pluginManager;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        PluginEnvironment environment = PluginRuntimeHolder.getEnvironment();
        if (environment == null) {
            Environment springEnvironment = event.getApplicationContext().getEnvironment();
            String systemName = springEnvironment.getProperty("spring.application.name");
            environment = PluginBootstrap.buildEnvironment(event.getApplicationContext().getClassLoader(), systemName);
        }
        pluginManager.initialize(environment);
    }
}