package com.game.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Message {
    public final String BEAN_FACTORY_NOT_FOUND      = "No bean or factory found for type: ";
    public final String CANNOT_INSTANTIATE_CLASS    = "Cannot instantiate class: ";
    public final String CANNOT_INVOKE_METHOD        = "Cannot invoke @Bean method: ";
    public final String CANNOT_LOAD_PROPERTIES_FILE = "Failed to load properties from: ";
    public final String CANNOT_SCAN_PACKAGE         = "Cannot scan package: ";
    public final String CANNOT_SERIALIZE_ENUMS      = "Failed to serialize enums";
    public final String CLASS_NOT_FOUND             = "Class not found: ";
    public final String MIGRATION_FAILED            = "Database migration failed";
    public final String MULTIPLE_IMPLEMENTATIONS    = "Multiple implementations found for type: ";
    public final String PACKAGE_NOT_FOUND           = "Package not found: ";
    public final String PROPERTIES_FILE_NOT_FOUND   = "Properties file not found: ";
    public final String PROPERTY_NOT_FOUND          = "Missing required property: ";
}
