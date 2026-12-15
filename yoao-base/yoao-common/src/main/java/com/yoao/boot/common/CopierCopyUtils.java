package com.yoao.boot.common;

import io.github.swqxdba.smartcopier.Copier;
import io.github.swqxdba.smartcopier.SmartCopier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 *
 * <p>
 * Description: 浅拷贝单个对象属性拷贝、列表对象拷贝
 * JavaBean链式set方法不符合bean规范Jdk会抛出异常，输出返回结果强制使用CopierCopyUtils，其余地方按需选择参考MapperCopyUtils
 * </p>
 *
 * 底层实现：优先 SmartCopier，插件类加载器场景回退到反射拷贝
 *
 * @author hz
 */
@Slf4j
public class CopierCopyUtils {

    private static final SmartCopier SMART_COPIER = new SmartCopier();
    private static final ClassLoader SMART_COPIER_CLASS_LOADER = SmartCopier.class.getClassLoader();

    private CopierCopyUtils() {}

    public static <T, M> T convertTo(M source, Class<T> clazz) {
        return copyProperties(source, clazz);
    }

    public static <T, M> void convertTo(M source, T desc) {
        if (Objects.isNull(source) || Objects.isNull(desc)) {
            return;
        }
        copyProperties(source, desc);
    }

    public static <T, M> List<T> convertTo(List<M> sources, Class<T> clazz) {
        if (Objects.isNull(sources) || Objects.isNull(clazz) || sources.isEmpty()) {
            return Collections.emptyList();
        }
        return sources.stream()
                .map(m -> copyProperties(m, clazz))
                .collect(Collectors.toList());
    }

    public static <T, M> List<M> convertTo(List<T> records, Function<? super T, ? extends M> mapper) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        return records.stream().map(mapper).collect(toList());
    }

    private static <T, M> T copyProperties(M source, Class<T> clazz) {
        if (Objects.isNull(source) || Objects.isNull(clazz)) {
            return null;
        }

        try {
            // SmartCopier 0.1.2 固定使用主应用 ClassLoader 生成字节码，插件类需走兼容兜底。
            if (!isVisibleFromSmartCopier(source.getClass()) || !isVisibleFromSmartCopier(clazz)) {
                return copyWithReflection(source, clazz);
            }

            Copier copier = SMART_COPIER.getCopier(source.getClass(), clazz);
            T target = clazz.getDeclaredConstructor().newInstance();
            copier.copy(source, target);
            return target;
        } catch (LinkageError | Exception e) {
            log.warn("SmartCopier 拷贝失败，回退到反射拷贝, sourceClass={}, targetClass={}, error={}",
                    source.getClass().getName(), clazz.getName(), e.toString());
            return copyWithReflection(source, clazz);
        }
    }

    private static <T, M> void copyProperties(M source, T desc) {
        if (Objects.isNull(source) || Objects.isNull(desc)) {
            return;
        }

        try {
            if (!isVisibleFromSmartCopier(source.getClass()) || !isVisibleFromSmartCopier(desc.getClass())) {
                copyWithReflection(source, desc);
                return;
            }

            Copier copier = SMART_COPIER.getCopier(source.getClass(), desc.getClass());
            copier.copy(source, desc);
        } catch (LinkageError | Exception e) {
            log.warn("SmartCopier 拷贝失败，回退到反射拷贝, sourceClass={}, targetClass={}, error={}",
                    source.getClass().getName(), desc.getClass().getName(), e.toString());
            copyWithReflection(source, desc);
        }
    }

    private static boolean isVisibleFromSmartCopier(Class<?> type) {
        try {
            return Class.forName(type.getName(), false, SMART_COPIER_CLASS_LOADER) == type;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    private static <T> T copyWithReflection(Object source, Class<T> clazz) {
        try {
            T target = clazz.getDeclaredConstructor().newInstance();
            copyWithReflection(source, target);
            return target;
        } catch (Exception e) {
            log.error("反射拷贝目标对象创建失败, sourceClass={}, targetClass={}", source.getClass().getName(), clazz.getName(), e);
            return null;
        }
    }

    private static void copyWithReflection(Object source, Object target) {
        Map<String, Method> getters = findGetters(source.getClass());
        Map<String, Method> setters = findSetters(target.getClass());
        for (Map.Entry<String, Method> entry : getters.entrySet()) {
            Method getter = entry.getValue();
            Method setter = setters.get(entry.getKey());
            if (setter == null) {
                continue;
            }
            try {
                Object value = getter.invoke(source);
                Object convertedValue = adaptValue(value, setter.getGenericParameterTypes()[0]);
                Class<?> parameterType = setter.getParameterTypes()[0];
                if (convertedValue == null && parameterType.isPrimitive()) {
                    continue;
                }
                if (convertedValue != null && !isAssignable(parameterType, convertedValue.getClass())) {
                    continue;
                }
                setter.invoke(target, convertedValue);
            } catch (Exception e) {
                log.debug("反射拷贝属性失败, property={}, error={}", entry.getKey(), e.toString());
            }
        }
    }

    private static Object adaptValue(Object value, Type targetType) {
        if (value == null || !(targetType instanceof ParameterizedType)) {
            return value;
        }
        ParameterizedType parameterizedType = (ParameterizedType) targetType;
        Class<?> targetRawType = rawClass(parameterizedType.getRawType());
        if (targetRawType == null || !Collection.class.isAssignableFrom(targetRawType)
                || !(value instanceof Collection)) {
            return value;
        }
        Type[] actualTypes = parameterizedType.getActualTypeArguments();
        if (actualTypes.length != 1) {
            return value;
        }
        Class<?> elementType = rawClass(actualTypes[0]);
        if (elementType == null) {
            return value;
        }
        Collection<?> sourceCollection = (Collection<?>) value;
        Collection<Object> targetCollection = new ArrayList<>(sourceCollection.size());
        for (Object item : sourceCollection) {
            if (item == null || isAssignable(elementType, item.getClass())) {
                targetCollection.add(item);
            } else {
                targetCollection.add(copyProperties(item, elementType));
            }
        }
        return targetCollection;
    }

    private static Class<?> rawClass(Type type) {
        if (type instanceof Class<?>) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            Type rawType = ((ParameterizedType) type).getRawType();
            return rawType instanceof Class<?> ? (Class<?>) rawType : null;
        }
        return null;
    }
    private static Map<String, Method> findGetters(Class<?> type) {
        Map<String, Method> result = new LinkedHashMap<>();
        for (Method method : type.getMethods()) {
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 0 || method.getReturnType() == void.class) continue;
            String name = method.getName();
            if (name.equals("getClass")) continue;
            if (name.startsWith("get") && name.length() > 3) result.put(propertyName(name.substring(3)), method);
            else if (name.startsWith("is") && name.length() > 2 && (method.getReturnType() == boolean.class || method.getReturnType() == Boolean.class)) result.put(propertyName(name.substring(2)), method);
        }
        return result;
    }

    private static Map<String, Method> findSetters(Class<?> type) {
        Map<String, Method> result = new LinkedHashMap<>();
        for (Method method : type.getMethods()) {
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 1) continue;
            String name = method.getName();
            if (name.startsWith("set") && name.length() > 3) result.put(propertyName(name.substring(3)), method);
        }
        return result;
    }

    private static boolean isAssignable(Class<?> targetType, Class<?> sourceType) {
        if (targetType.isAssignableFrom(sourceType)) return true;
        return targetType.isPrimitive() ? primitiveWrapper(targetType) == sourceType : sourceType.isPrimitive() && targetType.isAssignableFrom(primitiveWrapper(sourceType));
    }

    private static Class<?> primitiveWrapper(Class<?> type) {
        if (type == boolean.class) return Boolean.class;
        if (type == byte.class) return Byte.class;
        if (type == short.class) return Short.class;
        if (type == int.class) return Integer.class;
        if (type == long.class) return Long.class;
        if (type == float.class) return Float.class;
        if (type == double.class) return Double.class;
        if (type == char.class) return Character.class;
        return type;
    }

    private static String propertyName(String name) {
        if (name.length() > 1 && Character.isUpperCase(name.charAt(0)) && Character.isUpperCase(name.charAt(1))) return name;
        return Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }
}
