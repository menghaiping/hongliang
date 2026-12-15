package com.yoao.boot.plugin;

import com.yoao.boot.common.PageResult;
import com.yoao.plugin.api.PluginContext;
import com.yoao.plugin.api.YoaoPlugin;
import java.io.IOException;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class PluginManager {

    private volatile PluginContext pluginContext;
    private volatile PluginEnvironment pluginEnvironment;
    private volatile List<YoaoPlugin> plugins = Collections.emptyList();

    public synchronized void initialize(PluginEnvironment environment) {
        shutdownCurrent();
        if (environment == null) {
            clearState();
            return;
        }
        List<YoaoPlugin> loadedPlugins = PluginBootstrap.loadPlugins(environment);
        PluginContext context = new PluginContext(environment.getClassLoader(), resolvePluginDirectory(), loadedPlugins);
        for (YoaoPlugin plugin : loadedPlugins) {
            plugin.start(context);
        }
        this.pluginEnvironment = environment;
        this.pluginContext = context;
        this.plugins = Collections.unmodifiableList(new ArrayList<YoaoPlugin>(loadedPlugins));
        PluginRuntimeHolder.setEnvironment(environment);
    }

    public synchronized List<PluginSummary> reload() {
        ClassLoader parentClassLoader = resolveParentClassLoader();
        String systemName = pluginEnvironment != null ? pluginEnvironment.getSystemName() : resolveSystemName();
        PluginEnvironment environment = PluginBootstrap.buildEnvironment(parentClassLoader, systemName);
        initialize(environment);
        return getPluginSummaries();
    }

    public synchronized void shutdown() {
        shutdownCurrent();
        clearState();
        PluginRuntimeHolder.clearEnvironment();
    }

    public PluginContext getPluginContext() {
        return pluginContext;
    }

    public PluginEnvironment getPluginEnvironment() {
        return pluginEnvironment;
    }

    public List<YoaoPlugin> getPlugins() {
        return plugins;
    }

    public List<String> getLoadedPluginIds() {
        List<String> ids = new ArrayList<String>();
        for (YoaoPlugin plugin : plugins) {
            ids.add(plugin.getId());
        }
        return Collections.unmodifiableList(ids);
    }

    public List<PluginSummary> getPluginSummaries() {
        PluginEnvironment environment = this.pluginEnvironment;
        if (environment == null) {
            return Collections.emptyList();
        }
        List<PluginSummary> summaries = new ArrayList<PluginSummary>();
        String systemName = environment.getSystemName();
        for (PluginDescriptor descriptor : environment.getDescriptors()) {
            if (!matchesSystem(descriptor, systemName)) {
                continue;
            }
            summaries.add(new PluginSummary(
                descriptor.getId(),
                descriptor.getName(),
                descriptor.getVersion(),
                descriptor.isEnabled(),
                descriptor.getOrder(),
                descriptor.getDependsOn(),
                descriptor.getSystem()
            ));
        }
        return Collections.unmodifiableList(summaries);
    }

    public PageResult<PluginSummary> pagePluginSummaries(long pageNum, long pageSize, String id, String name) {
        List<PluginSummary> filtered = new ArrayList<PluginSummary>();
        String normalizedId = normalizeKeyword(id);
        String normalizedName = normalizeKeyword(name);
        for (PluginSummary summary : getPluginSummaries()) {
            if (!matchesKeyword(summary.getId(), normalizedId)) {
                continue;
            }
            if (!matchesKeyword(summary.getName(), normalizedName)) {
                continue;
            }
            filtered.add(summary);
        }
        int fromIndex = (int) Math.max(0L, (pageNum - 1L) * pageSize);
        int toIndex = Math.min(filtered.size(), fromIndex + (int) pageSize);
        List<PluginSummary> records = fromIndex >= filtered.size()
            ? Collections.<PluginSummary>emptyList()
            : filtered.subList(fromIndex, toIndex);
        return new PageResult<PluginSummary>(pageNum, pageSize, filtered.size(), records);
    }

    public PluginDetailView getPluginDetail(String pluginId) {
        PluginEnvironment environment = this.pluginEnvironment;
        if (environment == null) {
            return null;
        }
        PluginDescriptor descriptor = environment.findDescriptor(pluginId);
        if (descriptor == null || !matchesSystem(descriptor, environment.getSystemName())) {
            return null;
        }
        return new PluginDetailView(
            descriptor.getId(),
            descriptor.getName(),
            descriptor.getVersion(),
            descriptor.getMainClass(),
            descriptor.getAutoConfiguration(),
            descriptor.isEnabled(),
            descriptor.getOrder(),
            descriptor.getDependsOn(),
            descriptor.getSystem(),
            isLoaded(pluginId)
        );
    }

    private boolean matchesSystem(PluginDescriptor descriptor, String systemName) {
        List<String> systems = descriptor.getSystem();
        if (systems.isEmpty()) {
            return false;
        }
        if (systemName == null || systemName.trim().isEmpty()) {
            return true;
        }
        for (String system : systems) {
            if (systemName.equals(system)) {
                return true;
            }
        }
        return false;
    }

    private String resolveSystemName() {
        String systemName = System.getProperty("spring.application.name");
        if (systemName == null || systemName.trim().isEmpty()) {
            systemName = System.getenv("SPRING_APPLICATION_NAME");
        }
        if (systemName != null && !systemName.trim().isEmpty()) {
            return systemName.trim();
        }
        return null;
    }

    private boolean isLoaded(String pluginId) {
        for (YoaoPlugin plugin : plugins) {
            if (plugin.getId().equals(pluginId)) {
                return true;
            }
        }
        return false;
    }

    private void shutdownCurrent() {
        PluginContext context = this.pluginContext;
        List<YoaoPlugin> loadedPlugins = this.plugins;
        for (int i = loadedPlugins.size() - 1; i >= 0; i--) {
            try {
                loadedPlugins.get(i).stop(context);
            } catch (Exception ex) {
                // keep host alive even if one plugin fails to stop
            }
        }
        closeClassLoader(this.pluginEnvironment);
    }

    private void clearState() {
        this.pluginEnvironment = null;
        this.pluginContext = null;
        this.plugins = Collections.emptyList();
    }

    private void closeClassLoader(PluginEnvironment environment) {
        if (environment == null) {
            return;
        }
        ClassLoader classLoader = environment.getClassLoader();
        if (classLoader instanceof URLClassLoader) {
            try {
                ((URLClassLoader) classLoader).close();
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to close plugin classloader", ex);
            }
        }
    }

    private String resolvePluginDirectory() {
        return System.getProperty("yoao.plugin.dir", "plugins");
    }

    private ClassLoader resolveParentClassLoader() {
        PluginEnvironment environment = this.pluginEnvironment;
        if (environment != null && environment.getClassLoader() != null && environment.getClassLoader().getParent() != null) {
            return environment.getClassLoader().getParent();
        }
        PluginEnvironment runtimeEnvironment = PluginRuntimeHolder.getEnvironment();
        if (runtimeEnvironment != null && runtimeEnvironment.getClassLoader() != null && runtimeEnvironment.getClassLoader().getParent() != null) {
            return runtimeEnvironment.getClassLoader().getParent();
        }
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        if (contextClassLoader != null) {
            return contextClassLoader;
        }
        return PluginManager.class.getClassLoader();
    }

    private String normalizeKeyword(String keyword) {
        return keyword == null ? null : keyword.trim().toLowerCase(Locale.ROOT);
    }

    private boolean matchesKeyword(String source, String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return true;
        }
        return source != null && source.toLowerCase(Locale.ROOT).contains(keyword);
    }
}
