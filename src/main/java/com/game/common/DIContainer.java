package com.game.common;

import com.game.common.annotation.Component;
import lombok.Getter;

import java.io.File;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public class DIContainer {
    @Getter
    private final Map<Class<?>, Object> beans = new ConcurrentHashMap<>();

    private static final String CANNOT_CREATE_BEAN = "Cannot create bean for class: ";
    private static final String CANNOT_SCAN_PACKAGE = "Cannot scan package: ";
    private static final String CLASS_NOT_FOUND = "Class not found: ";
    private static final String PACKAGE_NOT_FOUND = "Package not found: ";

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> type) {
        if (beans.containsKey(type)) return (T) beans.get(type);

        Constructor<?> constructor = type.getConstructors()[0];
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] parameters = Arrays.stream(parameterTypes).map(this::getBean).toArray();

        try {
            T bean = (T) constructor.newInstance(parameters);
            beans.put(type, bean);
            return bean;
        } catch (Exception e) {
            throw new RuntimeException(CANNOT_CREATE_BEAN + type.getName(), e);
        }
    }

    public void scanFrom(Class<?> rootClass) {
        String basePackage = rootClass.getPackageName();
        Path rootPath = resolveRootPath(rootClass, basePackage);

        try (Stream<Path> files = Files.walk(rootPath)) {
            files.filter(path -> path.toString().endsWith(".class"))
                    .filter(Files::isRegularFile)
                    .map(rootPath::relativize)
                    .map(Path::toString)
                    .map(path -> mapPathToClass(path, basePackage))
                    .filter(this::isRegularClass)
                    .filter(this::isComponent)
                    .forEach(this::getBean);
        } catch (IOException e) {
            throw new RuntimeException(CANNOT_SCAN_PACKAGE + basePackage, e);
        }
    }

    private Path resolveRootPath(Class<?> rootClass, String basePackage) {
        String packagePath = basePackage.replace('.', '/');
        URL resource = rootClass.getClassLoader().getResource(packagePath);
        Objects.requireNonNull(resource, PACKAGE_NOT_FOUND + basePackage);

        try {
            return Path.of(resource.toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException(CANNOT_SCAN_PACKAGE + basePackage, e);
        }
    }

    private Class<?> mapPathToClass(String relativePath, String basePackage) {
        String className = relativePath
                .substring(0, relativePath.length() - 6) //remove .class
                .replace(File.separatorChar, '.')
                .transform(path -> basePackage.isEmpty() ?
                        path : "%s.%s".formatted(basePackage, path));
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(CLASS_NOT_FOUND + className, e);
        }
    }

    private boolean isRegularClass(Class<?> type) {
        return !type.isInterface() && !type.isAnnotation()
                && !Modifier.isAbstract(type.getModifiers());
    }

    private boolean isComponent(Class<?> type) {
        if (type.isAnnotationPresent(Component.class)) return true;

        return Arrays.stream(type.getAnnotations())
                .map(Annotation::annotationType)
                .filter(annotationClass -> {
                    String packageName = annotationClass.getPackageName();
                    return !packageName.startsWith("java.lang.annotation");
                })
                .anyMatch(this::isComponent);
    }
}
