package com.game.common.annotation;

import jakarta.inject.Singleton;

import java.lang.annotation.*;

@Singleton
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Component {
}
