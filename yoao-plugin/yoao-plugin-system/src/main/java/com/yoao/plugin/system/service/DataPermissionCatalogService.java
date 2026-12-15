package com.yoao.plugin.system.service;

import com.yoao.boot.permission.annotation.DataPermission;
import com.yoao.boot.permission.annotation.DataPermissionIgnore;
import com.yoao.plugin.system.vo.DataPermissionMethodView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.stereotype.Service;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;
import org.springframework.core.annotation.AnnotatedElementUtils;

/** Discovers the data permission methods shipped by all loaded modules. */
@Service
public class DataPermissionCatalogService {
    private volatile List<DataPermissionMethodView> cache;

    public List<DataPermissionMethodView> listMethods() {
        List<DataPermissionMethodView> result = cache;
        if (result != null) {
            return result;
        }
        synchronized (this) {
            if (cache == null) {
                cache = Collections.unmodifiableList(scan());
            }
            return cache;
        }
    }

    public void refresh() {
        cache = null;
    }

    private List<DataPermissionMethodView> scan() {
        Map<String, DataPermissionMethodView> methods = new LinkedHashMap<String, DataPermissionMethodView>();
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            CachingMetadataReaderFactory factory = new CachingMetadataReaderFactory(resolver);
            for (Resource resource : resolver.getResources("classpath*:com/yoao/**/*.class")) {
                try {
                    MetadataReader reader = factory.getMetadataReader(resource);
                    String className = reader.getClassMetadata().getClassName();
                    if (className.contains("$")) {
                        continue;
                    }
                    Class<?> type = ClassUtils.forName(className, Thread.currentThread().getContextClassLoader());
                    if (type.isAnnotationPresent(DataPermissionIgnore.class)) {
                        continue;
                    }
                    for (java.lang.reflect.Method method : type.getDeclaredMethods()) {
                        if (method.isSynthetic() || method.isBridge()
                            || method.isAnnotationPresent(DataPermissionIgnore.class)) {
                            continue;
                        }
                        Set<DataPermission> annotations = AnnotatedElementUtils
                            .findMergedRepeatableAnnotations(method, DataPermission.class);
                        if (annotations.isEmpty() && type.isAnnotationPresent(DataPermission.class)) {
                            annotations = AnnotatedElementUtils.findMergedRepeatableAnnotations(type, DataPermission.class);
                        }
                        for (DataPermission annotation : annotations) {
                            if (!StringUtils.hasText(annotation.code())) {
                                continue;
                            }
                            DataPermissionMethodView view = new DataPermissionMethodView();
                            view.setCode(annotation.code());
                            view.setName(StringUtils.hasText(annotation.name()) ? annotation.name() : annotation.code());
                            view.setClassName(className);
                            view.setMethodName(method.getName());
                            methods.putIfAbsent(annotation.code(), view);
                        }
                    }
                } catch (Throwable ignored) {
                    // An optional plugin may have dependencies unavailable to this app.
                }
            }
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
        List<DataPermissionMethodView> result = new ArrayList<DataPermissionMethodView>(methods.values());
        result.sort(Comparator.comparing(DataPermissionMethodView::getCode));
        return result;
    }
}
