package com.game;

import com.game.common.DIContainer;
import com.game.config.WebConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class ApplicationRunner implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent servletContextEvent) {
        DIContainer container = new DIContainer();
        container.scanFrom(ApplicationRunner.class);

        ServletContext servletContext = servletContextEvent.getServletContext();
        WebConfig webConfig = container.getBean(WebConfig.class);
        webConfig.registerServlets(container, servletContext);

    }
}
