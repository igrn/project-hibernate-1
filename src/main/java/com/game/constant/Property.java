package com.game.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Property {
    public final String PROPERTIES_FILE      = "application.properties";

    // Property keys
    public final String DB_URL               = "datasource.url";
    public final String DB_USER              = "datasource.user";
    public final String DB_PASSWORD          = "datasource.password";
    public final String DB_DRIVER            = "datasource.driver";

    public final String HIBERNATE_HBM2DDL    = "hibernate.hbm2ddl.auto";
    public final String HIBERNATE_SHOW_SQL   = "hibernate.show_sql";
    public final String HIBERNATE_FORMAT_SQL = "hibernate.format_sql";
    public final String HIBERNATE_ENTITIES   = "hibernate.entities_package";

    public final String LIQUIBASE_CHANGELOG  = "liquibase.changelog";
    public final String LIQUIBASE_SCHEMA     = "liquibase.schema";

    // Environment variable keys
    public final String ENV_URL              = "DB_URL";
    public final String ENV_USER             = "DB_USER";
    public final String ENV_PASSWORD         = "DB_PASSWORD";
}
