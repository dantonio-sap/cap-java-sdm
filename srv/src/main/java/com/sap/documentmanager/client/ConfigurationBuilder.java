package com.sap.documentmanager.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder class for constructing repository configuration JSON payloads.
 */
public class ConfigurationBuilder {
    
    private final ObjectMapper mapper;
    private final ArrayNode configs;
    
    private ConfigurationBuilder() {
        this.mapper = new ObjectMapper();
        this.configs = mapper.createArrayNode();
    }
    
    /**
     * Create a new configuration builder.
     */
    public static ConfigurationBuilder create() {
        return new ConfigurationBuilder();
    }
    
    /**
     * Add a configuration item.
     */
    public ConfigurationBuilder addConfig(String configName, String configValue) {
        ObjectNode config = mapper.createObjectNode();
        config.put("configName", configName);
        config.put("configValue", configValue);
        configs.add(config);
        return this;
    }
    
    /**
     * Set blocked file extensions (comma-separated, e.g., "bat,dmg,txt").
     */
    public ConfigurationBuilder blockedFileExtensions(String extensions) {
        return addConfig("blockedFileExtensions", extensions);
    }
    
    /**
     * Set maximum content size in MB for tempspace.
     */
    public ConfigurationBuilder tempspaceMaxContentSize(int sizeInMB) {
        return addConfig("tempspaceMaxContentSize", String.valueOf(sizeInMB));
    }
    
    /**
     * Allow or disallow cross-domain mapping for Google Workspace.
     */
    public ConfigurationBuilder crossDomainMappingAllowed(boolean allowed) {
        return addConfig("isCrossDomainMappingAllowed", String.valueOf(allowed));
    }
    
    /**
     * Build the JSON array string.
     */
    public String build() {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(configs);
        } catch (IOException e) {
            throw new RuntimeException("Failed to build configuration JSON", e);
        }
    }
    
    /**
     * Build a single configuration update JSON object.
     */
    public String buildSingle(String configName, String configValue) {
        try {
            ObjectNode config = mapper.createObjectNode();
            config.put("configName", configName);
            config.put("configValue", configValue);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(config);
        } catch (IOException e) {
            throw new RuntimeException("Failed to build configuration JSON", e);
        }
    }
}
