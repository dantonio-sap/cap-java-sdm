package com.sap.documentmanager.client;

import java.io.InputStream;
import java.util.Arrays;

/**
 * Example usage of the SAP Document Manager Client.
 * Demonstrates how to use the client to interact with the SAP BTP Document Management Service.
 */
public class ExampleUsage {
    
    public static void main(String[] args) {
        try {
            // Initialize the client with credentials
            SAPDocumentManagerClient client = new SAPDocumentManagerClient(
                "your-subdomain",        // Your SAP BTP subdomain
                "eu10",                  // Region (e.g., eu10, us10, ap10)
                "your-identity-zone",    // Identity zone
                "your-client-id",        // OAuth2 client ID
                "your-client-secret"     // OAuth2 client secret
            );
            
            // ==================== REPOSITORY MANAGEMENT EXAMPLES ====================
            
            // Example 1: Create an internal repository
            String internalRepoJson = RepositoryBuilder.create()
                .displayName("My Internal Repository")
                .description("Repository for storing documents")
                .repositoryType("internal")
                .externalId("my-internal-repo")
                .versionEnabled(true)
                .virusScanEnabled(true)
                .skipVirusScanForLargeFile(false)
                .thumbnailEnabled(true)
                .encryptionEnabled(false)
                .clientCacheEnabled(false)
                .contentBridgeEnabled(false)
                .aiEnabled(false)
                .hashAlgorithms("SHA-256")
                .changeLogDuration(24)
                .build();
            
            System.out.println("Creating internal repository...");
            String createResponse = client.createRepository(internalRepoJson);
            System.out.println("Response: " + createResponse);
            
            // Extract repository ID from response
            String repoId = client.extractField(createResponse, "id");
            System.out.println("Created repository ID: " + repoId);
            
            // Example 2: Create an external repository (e.g., SAP S/4HANA)
            String externalRepoJson = RepositoryBuilder.create()
                .displayName("SAP S/4HANA Repository")
                .description("External CMIS repository")
                .repositoryType("external")
                .repositoryId("cmis-repo-id-123")
                .externalId("s4hana-repo")
                .contentServer("CONTENT_SERVER_DEST")
                .useContentServerDownload(true)
                .connection("MY_DESTINATION")
                .connectionDisplayName("S/4HANA Connection")
                .connectionDescription("Connection to S/4HANA system")
                .build();
            
            System.out.println("\nCreating external repository...");
            String externalResponse = client.createRepository(externalRepoJson);
            System.out.println("Response: " + externalResponse);
            
            // Example 3: Create a favorites repository
            String favoritesJson = RepositoryBuilder.create()
                .displayName("Favorites")
                .repositoryType("internal")
                .repositoryCategory("favorites")
                .build();
            
            System.out.println("\nCreating favorites repository...");
            String favoritesResponse = client.createRepository(favoritesJson);
            System.out.println("Response: " + favoritesResponse);
            
            // Example 4: List all repositories
            System.out.println("\nRetrieving all repositories...");
            String allRepos = client.getAllRepositories();
            System.out.println("All repositories: " + allRepos);
            
            // Example 5: Get a specific repository
            if (repoId != null) {
                System.out.println("\nRetrieving repository: " + repoId);
                String repo = client.getRepository(repoId);
                System.out.println("Repository details: " + repo);
            }
            
            // Example 6: Update a repository
            if (repoId != null) {
                String updateJson = RepositoryBuilder.update()
                    .description("Updated description")
                    .virusScanEnabled(true)
                    .skipVirusScanForLargeFile(true)
                    .thumbnailEnabled(true)
                    .clientCacheEnabled(true)
                    .aiEnabled(true)
                    .changeLogDuration(168)
                    .buildUpdate();
                
                System.out.println("\nUpdating repository: " + repoId);
                String updateResponse = client.updateRepository(repoId, updateJson);
                System.out.println("Update response: " + updateResponse);
            }
            
            // Example 7: Count repositories
            System.out.println("\nCounting repositories...");
            String count = client.getRepositoryCount();
            System.out.println("Repository count: " + count);
            
            // Example 8: Sync all repositories
            System.out.println("\nSyncing all repositories...");
            String syncResponse = client.syncAllRepositories();
            System.out.println("Sync response: " + syncResponse);
            
            // Example 9: Sync a specific repository
            if (repoId != null) {
                System.out.println("\nSyncing repository: " + repoId);
                String syncRepoResponse = client.syncRepository(repoId);
                System.out.println("Sync response: " + syncRepoResponse);
            }
            
            // ==================== CONFIGURATION EXAMPLES ====================
            
            // Example 10: Create configurations
            String configJson = ConfigurationBuilder.create()
                .blockedFileExtensions("bat,dmg,txt")
                .tempspaceMaxContentSize(1024)
                .crossDomainMappingAllowed(true)
                .build();
            
            System.out.println("\nCreating configurations...");
            String configResponse = client.createConfiguration(configJson);
            System.out.println("Config response: " + configResponse);
            
            // Example 11: Get all configurations
            System.out.println("\nRetrieving all configurations...");
            String allConfigs = client.getConfigurations();
            System.out.println("All configurations: " + allConfigs);
            
            // Example 12: Update a configuration (need config ID)
            // String configId = "config-id-here";
            // String updateConfigJson = new ConfigurationBuilder()
            //     .buildSingle("tempspaceMaxContentSize", "8000");
            // String updateConfigResponse = client.updateConfiguration(configId, updateConfigJson);
            // System.out.println("Update config response: " + updateConfigResponse);
            
            // ==================== EXPORT EXAMPLES ====================
            
            // Example 13: Export a repository
            if (repoId != null) {
                System.out.println("\nInitiating repository export: " + repoId);
                String exportResponse = client.exportRepository(repoId);
                System.out.println("Export response: " + exportResponse);
                
                // Wait a bit for export to process
                Thread.sleep(5000);
                
                // Check export status
                System.out.println("\nChecking export status...");
                String exportStatus = client.getExportStatus(repoId);
                System.out.println("Export status: " + exportStatus);
                
                // Extract package ID if export is complete
                // String packageId = client.extractField(exportStatus, "packages[0].packageId");
                // if (packageId != null) {
                //     System.out.println("\nDownloading export...");
                //     InputStream exportStream = client.downloadExport(repoId, packageId);
                //     client.saveToFile(exportStream, "repository-export.zip");
                //     System.out.println("Export saved to repository-export.zip");
                // }
            }
            
            // ==================== USAGE STATISTICS EXAMPLES ====================
            
            // Example 14: Get API usage statistics
            System.out.println("\nRetrieving API usage statistics...");
            String apiUsage = client.getApiUsage();
            System.out.println("API usage: " + apiUsage);
            
            // Example 15: Get storage usage statistics
            System.out.println("\nRetrieving storage usage statistics...");
            String storageUsage = client.getStorageUsage();
            System.out.println("Storage usage: " + storageUsage);
            
            // Example 16: Get storage usage with specific parameters
            System.out.println("\nRetrieving storage usage in MB for May 2023...");
            String customStorageUsage = client.getStorageUsage("MB", "05", "2023");
            System.out.println("Storage usage: " + customStorageUsage);
            
            // ==================== SERVICE RESTORE EXAMPLES ====================
            
            // Example 17: Get deleted repositories
            System.out.println("\nRetrieving deleted repositories...");
            String deletedRepos = client.getDeletedRepositories();
            System.out.println("Deleted repositories: " + deletedRepos);
            
            // Example 18: Restore a deleted repository
            // String deletedRepoId = "deleted-repo-id-here";
            // System.out.println("\nRestoring repository: " + deletedRepoId);
            // String restoreResponse = client.restoreRepository(deletedRepoId);
            // System.out.println("Restore response: " + restoreResponse);
            
            // Example 19: Restore a deleted service instance
            // String deletedInstanceId = "deleted-instance-id-here";
            // System.out.println("\nRestoring service instance: " + deletedInstanceId);
            // String restoreInstanceResponse = client.restoreServiceInstance(deletedInstanceId);
            // System.out.println("Restore instance response: " + restoreInstanceResponse);
            
            // ==================== DELETE EXAMPLES ====================
            
            // Example 20: Delete a specific repository
            if (repoId != null) {
                System.out.println("\nDeleting repository: " + repoId);
                String deleteResponse = client.deleteRepository(repoId);
                System.out.println("Delete response: " + deleteResponse);
            }
            
            // Example 21: Delete all repositories (USE WITH CAUTION!)
            // System.out.println("\nDeleting all repositories...");
            // String deleteAllResponse = client.deleteAllRepositories();
            // System.out.println("Delete all response: " + deleteAllResponse);
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Example: Working with file extensions configuration
     */
    public static void fileExtensionsExample(SAPDocumentManagerClient client, String repoId) 
            throws Exception {
        // Allow only specific file types
        String allowJson = RepositoryBuilder.update()
            .fileExtensions("allow", Arrays.asList("pdf", "txt", "png", "jpeg", "docx"))
            .buildUpdate();
        
        String response = client.updateRepository(repoId, allowJson);
        System.out.println("File extensions updated: " + response);
    }
    
    /**
     * Example: Download exported repository
     */
    public static void downloadExportExample(SAPDocumentManagerClient client, 
                                            String repoId, String packageId) 
            throws Exception {
        System.out.println("Downloading export package " + packageId + " for repository " + repoId);
        
        InputStream exportStream = client.downloadExport(repoId, packageId);
        client.saveToFile(exportStream, "repository-export-" + repoId + ".zip");
        
        System.out.println("Export saved successfully");
    }
    
    /**
     * Example: Complete repository lifecycle
     */
    public static void repositoryLifecycleExample(SAPDocumentManagerClient client) 
            throws Exception {
        
        // 1. Create repository
        String createJson = RepositoryBuilder.create()
            .displayName("Lifecycle Test Repository")
            .repositoryType("internal")
            .externalId("lifecycle-test")
            .versionEnabled(true)
            .virusScanEnabled(true)
            .build();
        
        String createResponse = client.createRepository(createJson);
        String repoId = client.extractField(createResponse, "id");
        System.out.println("Created repository: " + repoId);
        
        // 2. Update repository
        String updateJson = RepositoryBuilder.update()
            .description("Updated via lifecycle example")
            .thumbnailEnabled(true)
            .buildUpdate();
        
        client.updateRepository(repoId, updateJson);
        System.out.println("Updated repository: " + repoId);
        
        // 3. Sync repository
        client.syncRepository(repoId);
        System.out.println("Synced repository: " + repoId);
        
        // 4. Export repository
        client.exportRepository(repoId);
        System.out.println("Initiated export for repository: " + repoId);
        
        // 5. Delete repository
        client.deleteRepository(repoId);
        System.out.println("Deleted repository: " + repoId);
        
        // 6. Restore repository
        Thread.sleep(2000); // Wait for deletion to process
        client.restoreRepository(repoId);
        System.out.println("Restored repository: " + repoId);
        
        // 7. Final cleanup
        client.deleteRepository(repoId);
        System.out.println("Final cleanup - deleted repository: " + repoId);
    }
}
