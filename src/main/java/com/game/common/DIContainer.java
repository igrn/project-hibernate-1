package com.game.common;

import com.game.common.annotation.Bean;
import com.game.common.annotation.Component;
import com.game.common.annotation.Configuration;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static com.game.constant.Message.*;

public class DIContainer implements AutoCloseable {
    private final Map<Class<?>, Object> beans = new ConcurrentHashMap<>();
    private final Map<Class<?>, Supplier<?>> factories = new ConcurrentHashMap<>();
    private final Deque<AutoCloseable> closeables = new ArrayDeque<>();

    public void scanFrom(Class<?> rootClass) {
        String basePackage = rootClass.getPackageName();
        PackageScanner
                .findAnnotatedTypes(basePackage, Component.class)
                .forEach(this::registerComponent);
    }

    private void registerComponent(Class<?> type) {
        factories.put(type, () -> createInstance(type));
        if (!type.isAnnotationPresent(Configuration.class)) return;

        Arrays.stream(type.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Bean.class))
                .forEach(method -> factories.put(
                        method.getReturnType(),
                        () -> invokeBeanMethod(type, method)
                ));
    }

    public Stream<Class<?>> getBeanTypes() {
        return factories.keySet().stream();
    }

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> type) {
        Class<?> beanType = resolveBeanType(type, beans);
        if (beanType != null) {
            return (T) beans.get(beanType);
        }

        beanType = resolveBeanType(type, factories);
        if (beanType == null) {
            throw new IllegalStateException(BEAN_FACTORY_NOT_FOUND + type.getName());
        }

        Object bean = factories.get(beanType).get();
        beans.put(beanType, bean);
        if (bean instanceof AutoCloseable closeable) {
            closeables.push(closeable);
        }
        return (T) bean;
    }

    private Class<?> resolveBeanType(Class<?> type, Map<Class<?>, ?> registry) {
        if (registry.containsKey(type)) return type;

        List<Class<?>> matches = registry.keySet().stream()
                .filter(type::isAssignableFrom).toList();

        return switch (matches.size()) {
            case 0 -> null;
            case 1 -> matches.getFirst();
            default -> throw new RuntimeException(
                    MULTIPLE_IMPLEMENTATIONS + type.getName());
        };
    }

    private Object createInstance(Class<?> type) {
        try {
            Constructor<?> constructor = type.getConstructors()[0];
            return constructor.newInstance(resolveArguments(constructor));
        } catch (Exception e) {
            throw new RuntimeException(CANNOT_INSTANTIATE_CLASS + type.getName(), e);
        }
    }

    private Object invokeBeanMethod(Class<?> configType, Method method) {
        try {
            Object configBean = getBean(configType);
            method.setAccessible(true);
            return method.invoke(configBean, resolveArguments(method));
        } catch (Exception e) {
            throw new RuntimeException(CANNOT_INVOKE_METHOD + method.getName(), e);
        }
    }

    private Object[] resolveArguments(Executable executable) {
        return Arrays.stream(executable.getParameterTypes())
                .map(this::getBean).toArray();
    }

    // Closes Hibernate's SessionFactory, HikariCP's DataSource,
    // and unregisters JDBC drivers (in this order)
    @Override
    public void close() throws Exception {
        for (AutoCloseable closeable : closeables) {
            closeable.close();
        }
        beans.clear();
        factories.clear();
        closeables.clear();
    }
}
