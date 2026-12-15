package com.yoao.boot.plugin;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.reflect.TypeToken;
import com.yoao.plugin.api.YoaoPlugin;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.util.StringUtils;

public final class PluginBootstrap {

    private static final String PLUGIN_DIR = System.getProperty("yoao.plugin.dir", "plugins");
    private static final String PLUGIN_DESCRIPTOR = "yoao-plugin.json";

    private PluginBootstrap() {
    }

    public static PluginEnvironment buildEnvironment(ClassLoader parentClassLoader) {
        return buildEnvironment(parentClassLoader, resolveActiveSystemName());
    }

    public static PluginEnvironment buildEnvironment(ClassLoader parentClassLoader, String systemName) {
        try {
            List<File> pluginFiles = discoverPluginFiles();
            LinkedHashMap<String, PluginDescriptor> descriptorMap = new LinkedHashMap<String, PluginDescriptor>();
            LinkedHashMap<String, URL> urlMap = new LinkedHashMap<String, URL>();
            for (File pluginFile : pluginFiles) {
                PluginDescriptor descriptor = readDescriptor(pluginFile);
                if (descriptor == null || !descriptor.isEnabled() || descriptorMap.containsKey(descriptor.getId()) || !matchesSystem(descriptor, systemName)) {
                    continue;
                }
                descriptorMap.put(descriptor.getId(), descriptor);
                urlMap.put(descriptor.getId(), pluginFile.toURI().toURL());
            }
            List<PluginDescriptor> orderedDescriptors = sortDescriptors(new ArrayList<PluginDescriptor>(descriptorMap.values()));
            List<URL> urls = new ArrayList<URL>();
            for (PluginDescriptor descriptor : orderedDescriptors) {
                URL url = urlMap.get(descriptor.getId());
                if (url != null) {
                    urls.add(url);
                }
            }
            ClassLoader classLoader = new URLClassLoader(urls.toArray(new URL[0]), parentClassLoader);
            return new PluginEnvironment(classLoader, orderedDescriptors, systemName);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to build plugin environment", ex);
        }
    }

    public static List<Class<?>> loadAutoConfigurationClasses(PluginEnvironment environment) {
        if (environment == null) {
            return Collections.emptyList();
        }
        List<Class<?>> classes = new ArrayList<Class<?>>();
        for (PluginDescriptor descriptor : environment.getDescriptors()) {
            if (!StringUtils.hasText(descriptor.getAutoConfiguration())) {
                continue;
            }
            try {
                classes.add(Class.forName(descriptor.getAutoConfiguration(), true, environment.getClassLoader()));
            } catch (ClassNotFoundException ex) {
                throw new IllegalStateException("Failed to load plugin auto configuration: " + descriptor.getAutoConfiguration(), ex);
            }
        }
        return classes;
    }

    public static List<YoaoPlugin> loadPlugins(PluginEnvironment environment) {
        List<YoaoPlugin> plugins = new ArrayList<YoaoPlugin>();
        for (PluginDescriptor descriptor : environment.getDescriptors()) {
            if (!StringUtils.hasText(descriptor.getMainClass())) {
                continue;
            }
            try {
                Class<?> pluginClass = Class.forName(descriptor.getMainClass(), true, environment.getClassLoader());
                Object instance = pluginClass.getDeclaredConstructor().newInstance();
                if (instance instanceof YoaoPlugin) {
                    plugins.add((YoaoPlugin) instance);
                }
            } catch (Exception ex) {
                throw new IllegalStateException("Failed to load plugin " + descriptor.getId(), ex);
            }
        }
        return plugins;
    }

    public static ClassLoader buildClassLoader(ClassLoader parentClassLoader) {
        return buildEnvironment(parentClassLoader).getClassLoader();
    }

    private static List<PluginDescriptor> sortDescriptors(List<PluginDescriptor> descriptors) {
        Map<String, PluginDescriptor> descriptorMap = new LinkedHashMap<String, PluginDescriptor>();
        for (PluginDescriptor descriptor : descriptors) {
            if (descriptorMap.containsKey(descriptor.getId())) {
                throw new IllegalStateException("Duplicate plugin id detected: " + descriptor.getId());
            }
            descriptorMap.put(descriptor.getId(), descriptor);
        }

        Map<String, Integer> indegree = new HashMap<String, Integer>();
        Map<String, List<String>> dependents = new HashMap<String, List<String>>();
        for (PluginDescriptor descriptor : descriptors) {
            indegree.put(descriptor.getId(), 0);
        }
        for (PluginDescriptor descriptor : descriptors) {
            for (String dependencyId : descriptor.getDependsOn()) {
                if (!descriptorMap.containsKey(dependencyId)) {
                    continue;
                }
                indegree.put(descriptor.getId(), indegree.get(descriptor.getId()) + 1);
                List<String> childIds = dependents.get(dependencyId);
                if (childIds == null) {
                    childIds = new ArrayList<String>();
                    dependents.put(dependencyId, childIds);
                }
                childIds.add(descriptor.getId());
            }
        }

        PriorityQueue<PluginDescriptor> queue = new PriorityQueue<PluginDescriptor>(
            Comparator.comparingInt(PluginDescriptor::getOrder).thenComparing(PluginDescriptor::getId)
        );
        for (PluginDescriptor descriptor : descriptors) {
            if (indegree.get(descriptor.getId()) == 0) {
                queue.offer(descriptor);
            }
        }

        List<PluginDescriptor> ordered = new ArrayList<PluginDescriptor>();
        while (!queue.isEmpty()) {
            PluginDescriptor current = queue.poll();
            ordered.add(current);
            List<String> childIds = dependents.get(current.getId());
            if (childIds == null) {
                continue;
            }
            for (String childId : childIds) {
                int nextIndegree = indegree.get(childId) - 1;
                indegree.put(childId, nextIndegree);
                if (nextIndegree == 0) {
                    queue.offer(descriptorMap.get(childId));
                }
            }
        }

        if (ordered.size() != descriptors.size()) {
            throw new IllegalStateException("Circular plugin dependency detected");
        }
        return ordered;
    }

    private static List<File> discoverPluginFiles() {
        LinkedHashSet<File> result = new LinkedHashSet<File>();
        collectExternalPluginJars(result);
        collectLocalPluginClasses(result);
        return new ArrayList<File>(result);
    }

    private static void collectExternalPluginJars(LinkedHashSet<File> result) {
        File pluginDir = new File(PLUGIN_DIR);
        if (!pluginDir.exists() || !pluginDir.isDirectory()) {
            return;
        }
        File[] pluginFiles = pluginDir.listFiles((dir, name) -> name != null && name.toLowerCase().endsWith(".jar"));
        if (pluginFiles == null) {
            return;
        }
        List<File> jars = new ArrayList<File>();
        Collections.addAll(jars, pluginFiles);
        jars.sort(Comparator.comparing(File::getName));
        result.addAll(jars);
    }

    private static void collectLocalPluginClasses(LinkedHashSet<File> result) {
        result.addAll(discoverLocalPluginClassDirectories());
    }

    static List<File> discoverLocalPluginClassDirectories() {
        List<File> directories = new ArrayList<File>();
        for (File root : resolveWorkspaceRoots()) {
            File pluginRoot = new File(root, "yoao-plugin");
            if (!pluginRoot.exists() || !pluginRoot.isDirectory()) {
                continue;
            }
            File[] modules = pluginRoot.listFiles(File::isDirectory);
            if (modules == null) {
                continue;
            }
            List<File> moduleDirs = new ArrayList<File>();
            Collections.addAll(moduleDirs, modules);
            moduleDirs.sort(Comparator.comparing(File::getName));
            for (File moduleDir : moduleDirs) {
                File classesDir = new File(moduleDir, "target/classes");
                File descriptor = new File(classesDir, PLUGIN_DESCRIPTOR);
                if (classesDir.exists() && classesDir.isDirectory() && descriptor.exists()) {
                    directories.add(classesDir);
                }
            }
        }
        return directories;
    }

    private static List<File> resolveWorkspaceRoots() {
        List<File> roots = new ArrayList<File>();
        File userDir = new File(System.getProperty("user.dir", ".")).getAbsoluteFile();
        roots.add(userDir);
        File parent = userDir.getParentFile();
        if (parent != null) {
            roots.add(parent);
        }
        return roots;
    }

    private static PluginDescriptor readDescriptor(File pluginFile) {
        if (pluginFile.isDirectory()) {
            return readDescriptorFromDirectory(pluginFile);
        }
        try (java.util.jar.JarFile jarFile = new java.util.jar.JarFile(pluginFile)) {
            java.util.jar.JarEntry entry = jarFile.getJarEntry(PLUGIN_DESCRIPTOR);
            if (entry == null) {
                return null;
            }
            try (InputStream inputStream = jarFile.getInputStream(entry)) {
                String json = readToString(inputStream);
                return parseDescriptor(json);
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to read plugin descriptor from " + pluginFile.getName(), ex);
        }
    }

    private static PluginDescriptor readDescriptorFromDirectory(File pluginDir) {
        File descriptorFile = new File(pluginDir, PLUGIN_DESCRIPTOR);
        if (!descriptorFile.exists()) {
            return null;
        }
        try (InputStream inputStream = new FileInputStream(descriptorFile)) {
            String json = readToString(inputStream);
            return parseDescriptor(json);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to read plugin descriptor from " + pluginDir.getAbsolutePath(), ex);
        }
    }

    private static String readToString(InputStream inputStream) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int length;
        while ((length = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, length);
        }
        return new String(outputStream.toByteArray(), StandardCharsets.UTF_8);
    }

    private static PluginDescriptor parseDescriptor(String json) {
        JSONObject obj = JSONObject.parseObject(json);
        String id = obj.getString("id");
        String name = obj.getString( "name");
        String version = obj.getString("version");
        String mainClass = obj.getString("mainClass");
        String autoConfiguration = obj.getString("autoConfiguration");
        List<String> dependsOn = obj.getObject("dependsOn", new TypeToken<List<String>>() {
        }.getType());
        List<String> system = obj.getObject("system", new TypeToken<List<String>>() {
        }.getType());
        int order = Integer.parseInt(extractNumber(json, "order", "0"));
        boolean enabled = Boolean.parseBoolean(extractBoolean(json, "enabled", "true"));
        if (!StringUtils.hasText(id) || !StringUtils.hasText(name) || !StringUtils.hasText(version)) {
            return null;
        }
        return new PluginDescriptor(id, name, version, mainClass, autoConfiguration, dependsOn, system, order, enabled);
    }

    private static boolean matchesSystem(PluginDescriptor descriptor, String activeSystem) {
        List<String> systems = descriptor.getSystem();
        if (systems.isEmpty()) {
            return false;
        }
        if (!StringUtils.hasText(activeSystem)) {
            return true;
        }
        for (String system : systems) {
            if (activeSystem.equals(system)) {
                return true;
            }
        }
        return false;
    }

    private static String resolveActiveSystemName() {
        String configured = System.getProperty("spring.application.name");
        if (!StringUtils.hasText(configured)) {
            configured = System.getenv("SPRING_APPLICATION_NAME");
        }
        if (StringUtils.hasText(configured)) {
            return configured.trim();
        }
        try {
            YamlPropertySourceLoader loader = new YamlPropertySourceLoader();
            for (PropertySource<?> propertySource : loader.load("applicationConfig", new ClassPathResource("application.yml"))) {
                Object value = propertySource.getProperty("spring.application.name");
                if (value != null && StringUtils.hasText(value.toString())) {
                    return value.toString().trim();
                }
            }
        } catch (IOException ex) {
            // ignore and fall back to loading all plugins
        }
        return null;
    }

    private static List<String> extractArray(String json, String key) {
        String marker = '"' + key + '"';
        int start = json.indexOf(marker);
        if (start < 0) {
            return Collections.emptyList();
        }
        start = json.indexOf('[', start);
        int end = json.indexOf(']', start);
        if (start < 0 || end < 0 || end <= start) {
            return Collections.emptyList();
        }
        String raw = json.substring(start + 1, end).trim();
        if (raw.isEmpty()) {
            return Collections.emptyList();
        }
        String[] parts = raw.split(",");
        List<String> values = new ArrayList<String>();
        for (String part : parts) {
            String value = part.trim();
            if (value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }
            if (StringUtils.hasText(value)) {
                values.add(value);
            }
        }
        return values;
    }

    private static String extract(String json, String key) {
        return extract(json, key, null);
    }

    private static String extract(String json, String key, String defaultValue) {
        String marker = '"' + key + '"';
        int start = json.indexOf(marker);
        if (start < 0) {
            return defaultValue;
        }
        start = json.indexOf(':', start);
        if (start < 0) {
            return defaultValue;
        }
        start = json.indexOf('"', start);
        if (start < 0) {
            return defaultValue;
        }
        start++;
        int end = json.indexOf('"', start);
        if (end < 0) {
            return defaultValue;
        }
        return json.substring(start, end);
    }

    private static String extractNumber(String json, String key, String defaultValue) {
        String marker = '"' + key + '"';
        int start = json.indexOf(marker);
        if (start < 0) {
            return defaultValue;
        }
        start = json.indexOf(':', start);
        if (start < 0) {
            return defaultValue;
        }
        start++;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length()) {
            char ch = json.charAt(end);
            if ((ch >= '0' && ch <= '9') || ch == '-') {
                end++;
                continue;
            }
            break;
        }
        if (end == start) {
            return defaultValue;
        }
        return json.substring(start, end);
    }

    private static String extractBoolean(String json, String key, String defaultValue) {
        String marker = '"' + key + '"';
        int start = json.indexOf(marker);
        if (start < 0) {
            return defaultValue;
        }
        start = json.indexOf(':', start);
        if (start < 0) {
            return defaultValue;
        }
        start++;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length()) {
            char ch = json.charAt(end);
            if (Character.isLetter(ch)) {
                end++;
                continue;
            }
            break;
        }
        if (end == start) {
            return defaultValue;
        }
        return json.substring(start, end);
    }
}