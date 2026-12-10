package com.game.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Property {
    public final String PROPERTIES_FILE      = "application.properties";

    public final String DS_URL               = "datasource.url";
    public final String DS_USER              = "datasource.user";
    public final String DS_PASSWORD          = "datasource.password";
    public final String DS_DRIVER            = "datasource.driver";

    public final String HIBERNATE_HBM2DDL    = "hibernate.hbm2ddl.auto";
    public final String HIBERNATE_SHOW_SQL   = "hibernate.show_sql";
    public final String HIBERNATE_FORMAT_SQL = "hibernate.format_sql";
    public final String HIBERNATE_ENTITIES   = "hibernate.entities_package";

    public final String LIQUIBASE_SCHEMA     = "liquibase.schema";
    public final String LIQUIBASE_CHANGELOG  = "liquibase.changelog";
}
