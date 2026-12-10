package com.game.common;

import lombok.experimental.UtilityClass;

import java.io.File;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.game.constant.Message.*;

@UtilityClass
public class PackageScanner {

    public List<Class<?>> findAnnotatedTypes(String basePackage,
                                             Class<? extends Annotation> annotation) {
        Path rootPath = resolveRootPath(basePackage);

        try (Stream<Path> files = Files.walk(rootPath)) {
            return files
                    .filter(path -> path.toString().endsWith(".class"))
                    .filter(Files::isRegularFile)
                    .map(rootPath::relativize)
                    .map(Path::toString)
                    .map(path -> mapPathToClass(path, basePackage))
                    .filter(PackageScanner::isRegularClass)
                    .filter(type -> hasAnnotation(type, annotation))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException(CANNOT_SCAN_PACKAGE + basePackage, e);
        }
    }

    private Path resolveRootPath(String basePackage) {
        String packagePath = basePackage.replace('.', '/');
        URL resource = PackageScanner.class.getClassLoader().getResource(packagePath);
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

    private boolean hasAnnotation(Class<?> type,
                                  Class<? extends Annotation> annotation) {
        if (type.isAnnotationPresent(annotation)) return true;

        return Arrays.stream(type.getAnnotations())
                .map(Annotation::annotationType)
                .filter(annotationType -> {
                    String packageName = annotationType.getPackageName();
                    return !packageName.startsWith("java.lang.annotation");
                })
                .anyMatch(annotationType ->
                        hasAnnotation(annotationType, annotation));
    }
}
