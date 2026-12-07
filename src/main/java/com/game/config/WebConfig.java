package com.game.config;

import com.game.common.DIContainer;
import com.game.common.annotation.Component;
import com.game.common.annotation.Servlet;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServlet;

@Component
public class WebConfig {

    public void registerServlets(DIContainer container,
                                 ServletContext servletContext) {
        container.getBeans().forEach((type, bean) -> {
            if (!HttpServlet.class.isAssignableFrom(type)) return;

            Servlet annotation = type.getAnnotation(Servlet.class);
            if (annotation == null) return;

            servletContext
                    .addServlet(type.getSimpleName(), (HttpServlet) bean)
                    .addMapping(annotation.value());
        });
    }
}
