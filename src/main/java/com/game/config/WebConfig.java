package com.game.config;

import com.game.common.DIContainer;

import com.game.common.annotation.Configuration;
import com.game.common.annotation.Servlet;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServlet;

@Configuration
public class WebConfig {

    public void registerServlets(DIContainer container,
                                 ServletContext servletContext) {
        container.getBeanTypes()
                .filter(HttpServlet.class::isAssignableFrom)
                .filter(type -> type.isAnnotationPresent(Servlet.class))
                .map(container::getBean)
                .map(HttpServlet.class::cast)
                .forEach(servlet -> {
                    Class<?> type = servlet.getClass();
                    servletContext
                            .addServlet(type.getSimpleName(), servlet)
                            .addMapping(type.getAnnotation(Servlet.class).value());
                });
    }
}
