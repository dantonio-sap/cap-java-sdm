package com.sap.documentmanager.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builder class for constructing repository creation and update JSON payloads.
 * Provides a fluent API for building complex repository configurations.
 */
public class RepositoryBuilder {
    
    private final ObjectMapper mapper;
    private final ObjectNode root;
    private final ObjectNode repository;
    private ObjectNode connection;
    private final List<Map<String, String>> repositoryParams;
    
    private RepositoryBuilder(boolean isUpdate) {
        this.mapper = new ObjectMapper();
        this.root = mapper.createObjectNode();
        this.repository = mapper.createObjectNode();
        this.repositoryParams = new ArrayList<>();
        
        if (!isUpdate) {
            root.set("repository", repository);
        }
    }
    
    /**
     * Create a new builder for repository creation.
     */
    public static RepositoryBuilder create() {
        return new RepositoryBuilder(false);
    }
    
    /**
     * Create a new builder for repository updates.
     */
    public static RepositoryBuilder update() {
        return new RepositoryBuilder(true);
    }
    
    /**
     * Set the display name of the repository.
     */
    public RepositoryBuilder displayName(String displayName) {
        repository.put("displayName", displayName);
        return this;
    }
    
    /**
     * Set the description of the repository.
     */
    public RepositoryBuilder description(String description) {
        repository.put("description", description);
        return this;
    }
    
    /**
     * Set the repository type (internal or external).
     */
    public RepositoryBuilder repositoryType(String repositoryType) {
        repository.put("repositoryType", repositoryType);
        return this;
    }
    
    /**
     * Set the repository category (e.g., favorites, collaboration, instant).
     */
    public RepositoryBuilder repositoryCategory(String category) {
        repository.put("repositoryCategory", category);
        return this;
    }
    
    /**
     * Set the CMIS repository ID (for external repositories).
     */
    public RepositoryBuilder repositoryId(String repositoryId) {
        repository.put("repositoryId", repositoryId);
        return this;
    }
    
    /**
     * Set the external ID (unique name for the repository).
     */
    public RepositoryBuilder externalId(String externalId) {
        repository.put("externalId", externalId);
        return this;
    }
    
    /**
     * Enable or disable versioning for the repository.
     */
    public RepositoryBuilder versionEnabled(boolean enabled) {
        repository.put("isVersionEnabled", String.valueOf(enabled));
        return this;
    }
    
    /**
     * Enable or disable virus scanning.
     */
    public RepositoryBuilder virusScanEnabled(boolean enabled) {
        repository.put("isVirusScanEnabled", String.valueOf(enabled));
        return this;
    }
    
    /**
     * Skip virus scan for large files (>400MB).
     */
    public RepositoryBuilder skipVirusScanForLargeFile(boolean skip) {
        repository.put("skipVirusScanForLargeFile", String.valueOf(skip));
        return this;
    }
    
    /**
     * Enable or disable thumbnail generation.
     */
    public RepositoryBuilder thumbnailEnabled(boolean enabled) {
        repository.put("isThumbnailEnabled", String.valueOf(enabled));
        return this;
    }
    
    /**
     * Enable or disable encryption.
     */
    public RepositoryBuilder encryptionEnabled(boolean enabled) {
        repository.put("isEncryptionEnabled", String.valueOf(enabled));
        return this;
    }
    
    /**
     * Enable or disable client cache.
     */
    public RepositoryBuilder clientCacheEnabled(boolean enabled) {
        repository.put("isClientCacheEnabled", String.valueOf(enabled));
        return this;
    }
    
    /**
     * Enable or disable content bridge (required for SAP S/4HANA attachment service).
     */
    public RepositoryBuilder contentBridgeEnabled(boolean enabled) {
        repository.put("isContentBridgeEnabled", String.valueOf(enabled));
        return this;
    }
    
    /**
     * Enable or disable AI features.
     */
    public RepositoryBuilder aiEnabled(boolean enabled) {
        repository.put("isAIEnabled", String.valueOf(enabled));
        return this;
    }
    
    /**
     * Set hash algorithms (e.g., "SHA-256").
     */
    public RepositoryBuilder hashAlgorithms(String algorithms) {
        repository.put("hashAlgorithms", algorithms);
        return this;
    }
    
    /**
     * Add a repository parameter.
     */
    public RepositoryBuilder addParam(String paramName, String paramValue) {
        Map<String, String> param = new HashMap<>();
        param.put("paramName", paramName);
        param.put("paramValue", paramValue);
        repositoryParams.add(param);
        return this;
    }
    
    /**
     * Set change log duration in hours.
     */
    public RepositoryBuilder changeLogDuration(int hours) {
        return addParam("changeLogDuration", String.valueOf(hours));
    }
    
    /**
     * Set content server destination name (for external repositories).
     */
    public RepositoryBuilder contentServer(String destinationName) {
        return addParam("contentServer", destinationName);
    }
    
    /**
     * Enable content server download.
     */
    public RepositoryBuilder useContentServerDownload(boolean use) {
        return addParam("useContentServerDownload", String.valueOf(use));
    }
    
    /**
     * Enable classification.
     */
    public RepositoryBuilder classificationEnabled(boolean enabled) {
        return addParam("classificationEnabled", String.valueOf(enabled));
        }
    
    /**
     * Set file extensions configuration.
     * 
     * @param type "allow" or "block"
     * @param extensions List of file extensions (e.g., ["pdf", "txt", "png"])
     */
    public RepositoryBuilder fileExtensions(String type, List<String> extensions) {
        String value = String.format("{type:%s, list:[%s]}", 
                                    type, 
                                    String.join(", ", extensions));
        return addParam("fileExtensions", value);
    }
    
    /**
     * Add connection information for external repositories.
     */
    public RepositoryBuilder connection(String destinationName) {
        if (connection == null) {
            connection = mapper.createObjectNode();
            root.set("connection", connection);
        }
        connection.put("destinationName", destinationName);
        return this;
    }
    
    /**
     * Set connection display name.
     */
    public RepositoryBuilder connectionDisplayName(String displayName) {
        if (connection == null) {
            connection = mapper.createObjectNode();
            root.set("connection", connection);
        }
        connection.put("displayName", displayName);
        return this;
    }
    
    /**
     * Set connection description.
     */
    public RepositoryBuilder connectionDescription(String description) {
        if (connection == null) {
            connection = mapper.createObjectNode();
            root.set("connection", connection);
        }
        connection.put("description", description);
        return this;
    }
    
    /**
     * Build the JSON string.
     */
    public String build() {
        try {
            // Add repository parameters if any
            if (!repositoryParams.isEmpty()) {
                ArrayNode paramsArray = mapper.createArrayNode();
                for (Map<String, String> param : repositoryParams) {
                    ObjectNode paramNode = mapper.createObjectNode();
                    paramNode.put("paramName", param.get("paramName"));
                    paramNode.put("paramValue", param.get("paramValue"));
                    paramsArray.add(paramNode);
                }
                repository.set("repositoryParams", paramsArray);
            }
            
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        } catch (IOException e) {
            throw new RuntimeException("Failed to build JSON", e);
        }
    }
    
    /**
     * Build JSON for repository update (wraps in repository object).
     */
    public String buildUpdate() {
        try {
            // Add repository parameters if any
            if (!repositoryParams.isEmpty()) {
                ArrayNode paramsArray = mapper.createArrayNode();
                for (Map<String, String> param : repositoryParams) {
                    ObjectNode paramNode = mapper.createObjectNode();
                    paramNode.put("paramName", param.get("paramName"));
                    paramNode.put("paramValue", param.get("paramValue"));
                    paramsArray.add(paramNode);
                }
                repository.set("repositoryParams", paramsArray);
            }
            
            ObjectNode updateRoot = mapper.createObjectNode();
            updateRoot.set("repository", repository);
            
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(updateRoot);
        } catch (IOException e) {
            throw new RuntimeException("Failed to build JSON", e);
        }
    }
}
