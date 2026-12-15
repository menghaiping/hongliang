package com.yoao.boot;

import com.yoao.boot.plugin.PluginBootstrap;
import com.yoao.boot.plugin.PluginEnvironment;
import com.yoao.boot.plugin.PluginRuntimeHolder;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.io.DefaultResourceLoader;

@SpringBootApplication
public class HLApplication {

    public static void main(String[] args) {
        ClassLoader parentClassLoader = HLApplication.class.getClassLoader();
        PluginEnvironment pluginEnvironment = PluginBootstrap.buildEnvironment(parentClassLoader);
        PluginRuntimeHolder.setEnvironment(pluginEnvironment);
        Thread.currentThread().setContextClassLoader(pluginEnvironment.getClassLoader());

        List<Class<?>> sources = new ArrayList<Class<?>>();
        sources.add(HLApplication.class);
        sources.addAll(PluginBootstrap.loadAutoConfigurationClasses(pluginEnvironment));

        new SpringApplicationBuilder(sources.toArray(new Class<?>[0]))
            .resourceLoader(new DefaultResourceLoader(pluginEnvironment.getClassLoader()))
            .run(args);
    }
}