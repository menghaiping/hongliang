package com.yoao.boot.plugin;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.AbstractMessageSource;
import org.springframework.util.StringUtils;

public class PluginAwareMessageSource extends AbstractMessageSource {

    private static final Logger log = LoggerFactory.getLogger(PluginAwareMessageSource.class);

    private final List<String> basenames;
    private final Charset encoding;
    private final ConcurrentMap<CacheKey, Properties> cache = new ConcurrentHashMap<CacheKey, Properties>();
    private volatile ClassLoader lastClassLoader;

    public PluginAwareMessageSource(List<String> basenames, Charset encoding) {
        this.basenames = normalizeBasenames(basenames);
        this.encoding = encoding == null ? StandardCharsets.UTF_8 : encoding;
    }

    @Override
    protected MessageFormat resolveCode(String code, Locale locale) {
        String message = resolveCodeWithoutArguments(code, locale);
        return message == null ? null : createMessageFormat(message, locale);
    }

    @Override
    protected String resolveCodeWithoutArguments(String code, Locale locale) {
        if (!StringUtils.hasText(code)) {
            return null;
        }
        return getMergedProperties(locale).getProperty(code);
    }

    private Properties getMergedProperties(Locale locale) {
        ClassLoader classLoader = resolveMessageClassLoader();
        clearCacheIfClassLoaderChanged(classLoader);
        CacheKey cacheKey = new CacheKey(classLoader, basenames, locale);
        Properties properties = cache.get(cacheKey);
        if (properties != null) {
            return properties;
        }
        Properties loaded = loadMergedProperties(classLoader, locale);
        Properties existing = cache.putIfAbsent(cacheKey, loaded);
        return existing == null ? loaded : existing;
    }

    private Properties loadMergedProperties(ClassLoader classLoader, Locale locale) {
        Properties merged = new Properties();
        for (String basename : basenames) {
            Properties basenameProperties = loadBasenameProperties(classLoader, basename, locale);
            for (String name : basenameProperties.stringPropertyNames()) {
                if (!merged.containsKey(name)) {
                    merged.setProperty(name, basenameProperties.getProperty(name));
                }
            }
        }
        return merged;
    }

    private Properties loadBasenameProperties(ClassLoader classLoader, String basename, Locale locale) {
        Properties merged = new Properties();
        for (String resourceName : buildResourceNames(basename, locale)) {
            Properties layer = loadResourceLayer(classLoader, resourceName);
            for (String name : layer.stringPropertyNames()) {
                merged.setProperty(name, layer.getProperty(name));
            }
        }
        return merged;
    }

    private Properties loadResourceLayer(ClassLoader classLoader, String resourceName) {
        Properties layer = new Properties();
        try {
            Enumeration<URL> urls = classLoader.getResources(resourceName);
            LinkedHashSet<String> visited = new LinkedHashSet<String>();
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if (url == null || !visited.add(url.toExternalForm())) {
                    continue;
                }
                Properties properties = loadProperties(url);
                for (String name : properties.stringPropertyNames()) {
                    if (!layer.containsKey(name)) {
                        layer.setProperty(name, properties.getProperty(name));
                    }
                }
            }
        } catch (IOException ex) {
            log.warn("Failed to load message resource layer: {}", resourceName, ex);
        }
        return layer;
    }

    private Properties loadProperties(URL url) throws IOException {
        Properties properties = new Properties();
        InputStream inputStream = null;
        InputStreamReader reader = null;
        try {
            inputStream = url.openStream();
            reader = new InputStreamReader(inputStream, encoding);
            properties.load(reader);
            return properties;
        } finally {
            if (reader != null) {
                reader.close();
            } else if (inputStream != null) {
                inputStream.close();
            }
        }
    }

    private List<String> buildResourceNames(String basename, Locale locale) {
        String normalizedBasename = normalizeBasename(basename);
        List<String> names = new ArrayList<String>();
        names.add(normalizedBasename + ".properties");
        if (locale == null) {
            return names;
        }
        String language = locale.getLanguage();
        String country = locale.getCountry();
        String variant = locale.getVariant();
        if (StringUtils.hasText(language)) {
            names.add(normalizedBasename + "_" + language + ".properties");
        }
        if (StringUtils.hasText(language) && StringUtils.hasText(country)) {
            names.add(normalizedBasename + "_" + language + "_" + country + ".properties");
        }
        if (StringUtils.hasText(language) && StringUtils.hasText(country) && StringUtils.hasText(variant)) {
            names.add(normalizedBasename + "_" + language + "_" + country + "_" + variant + ".properties");
        }
        return names;
    }

    private ClassLoader resolveMessageClassLoader() {
        PluginEnvironment environment = PluginRuntimeHolder.getEnvironment();
        if (environment != null && environment.getClassLoader() != null) {
            return environment.getClassLoader();
        }
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        if (contextClassLoader != null) {
            return contextClassLoader;
        }
        return PluginAwareMessageSource.class.getClassLoader();
    }

    private void clearCacheIfClassLoaderChanged(ClassLoader classLoader) {
        if (lastClassLoader == classLoader) {
            return;
        }
        synchronized (this) {
            if (lastClassLoader != classLoader) {
                cache.clear();
                lastClassLoader = classLoader;
            }
        }
    }

    private List<String> normalizeBasenames(List<String> sourceBasenames) {
        if (sourceBasenames == null || sourceBasenames.isEmpty()) {
            return Collections.singletonList("messages");
        }
        List<String> normalized = new ArrayList<String>();
        for (String basename : sourceBasenames) {
            if (!StringUtils.hasText(basename)) {
                continue;
            }
            normalized.add(basename.trim());
        }
        if (normalized.isEmpty()) {
            normalized.add("messages");
        }
        return Collections.unmodifiableList(normalized);
    }

    private String normalizeBasename(String basename) {
        String normalized = basename.trim();
        if (normalized.startsWith("classpath*:")) {
            normalized = normalized.substring("classpath*:".length());
        } else if (normalized.startsWith("classpath:")) {
            normalized = normalized.substring("classpath:".length());
        }
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.indexOf('/') < 0) {
            normalized = normalized.replace('.', '/');
        }
        return normalized;
    }

    private static final class CacheKey {

        private final ClassLoader classLoader;
        private final List<String> basenames;
        private final Locale locale;

        private CacheKey(ClassLoader classLoader, List<String> basenames, Locale locale) {
            this.classLoader = classLoader;
            this.basenames = basenames;
            this.locale = locale == null ? Locale.ROOT : locale;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof CacheKey)) {
                return false;
            }
            CacheKey other = (CacheKey) obj;
            return classLoader == other.classLoader
                && basenames.equals(other.basenames)
                && locale.equals(other.locale);
        }

        @Override
        public int hashCode() {
            int result = System.identityHashCode(classLoader);
            result = 31 * result + basenames.hashCode();
            result = 31 * result + locale.hashCode();
            return result;
        }
    }
}
