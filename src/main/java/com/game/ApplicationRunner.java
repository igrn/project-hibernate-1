package com.game;

import com.game.common.DIContainer;
import com.game.config.DatabaseConfig;
import com.game.config.WebConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import javax.sql.DataSource;

@WebListener
public class ApplicationRunner implements ServletContextListener {
    private DIContainer container;

    @Override
    public void contextInitialized(ServletContextEvent servletContextEvent) {
        try {
            container = new DIContainer();
            container.scanFrom(ApplicationRunner.class);

            DatabaseConfig databaseConfig = container.getBean(DatabaseConfig.class);
            DataSource dataSource = container.getBean(DataSource.class);
            databaseConfig.runMigrations(dataSource);

            WebConfig webConfig = container.getBean(WebConfig.class);
            ServletContext servletContext = servletContextEvent.getServletContext();
            webConfig.registerServlets(container, servletContext);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent servletContextEvent) {
        try {
            container.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
