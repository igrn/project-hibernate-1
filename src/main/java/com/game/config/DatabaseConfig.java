package com.game.config;

import com.game.common.PackageScanner;
import com.game.common.PropertiesLoader;
import com.game.common.annotation.Bean;
import com.game.common.annotation.Configuration;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.Entity;
import liquibase.Scope;
import liquibase.command.CommandScope;
import liquibase.command.core.UpdateCommandStep;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.game.constant.Message.*;
import static com.game.constant.Property.*;
import static liquibase.command.core.UpdateCommandStep.CHANGELOG_FILE_ARG;
import static liquibase.command.core.helpers.DbUrlConnectionArgumentsCommandStep.DATABASE_ARG;
import static org.hibernate.cfg.AvailableSettings.*;
import static org.hibernate.cfg.SchemaToolingSettings.HBM2DDL_AUTO;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DatabaseConfig implements AutoCloseable {
    private final PropertiesLoader properties;

    @Bean
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(properties.get(DB_URL, ENV_URL));
        config.setUsername(properties.get(DB_USER, ENV_USER));
        config.setPassword(properties.get(DB_PASSWORD, ENV_PASSWORD));
        config.setDriverClassName(properties.get(DB_DRIVER));
        return new HikariDataSource(config);
    }

    @Bean
    public SessionFactory sessionFactory(DataSource dataSource) {
        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting(JAKARTA_NON_JTA_DATASOURCE, dataSource)
                .applySetting(HBM2DDL_AUTO, properties.get(HIBERNATE_HBM2DDL))
                .applySetting(SHOW_SQL, properties.get(HIBERNATE_SHOW_SQL))
                .applySetting(FORMAT_SQL, properties.get(HIBERNATE_FORMAT_SQL))
                .build();
        MetadataSources sources = new MetadataSources(registry);

        PackageScanner
                .findAnnotatedTypes(properties.get(HIBERNATE_ENTITIES), Entity.class)
                .forEach(sources::addAnnotatedClass);
        return sources.buildMetadata().buildSessionFactory();
    }

    // Run in a separate thread because of a known bug in Liquibase 4.x+:
    // https://github.com/liquibase/liquibase/issues/6891
    public void runMigrations(DataSource dataSource) {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            CompletableFuture.runAsync(() -> updateDatabase(dataSource), executor).join();
        }
    }

    private void updateDatabase(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()) {
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            database.setLiquibaseSchemaName(properties.get(LIQUIBASE_SCHEMA));

            CommandScope update = new CommandScope(UpdateCommandStep.COMMAND_NAME)
                    .addArgumentValue(CHANGELOG_FILE_ARG, properties.get(LIQUIBASE_CHANGELOG))
                    .addArgumentValue(DATABASE_ARG, database);

            Scope.child(Scope.Attr.resourceAccessor,
                    new ClassLoaderResourceAccessor(), update::execute);
        } catch (Exception e) {
            throw new RuntimeException(MIGRATION_FAILED, e);
        }
    }

    //Unregisters JDBC drivers on shutdown (only one in this case)
    @Override
    public void close() {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();

        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (classLoader == driver.getClass().getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    log.error("Failed to deregister JDBC driver", e);
                }
            }
        }
    }
}
