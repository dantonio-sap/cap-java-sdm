# SAP BTP Document Management Service Java Client

A comprehensive Java wrapper for the SAP BTP Document Management Service, Integration Option Admin APIs. This client provides a fluent, easy-to-use interface for managing repositories, configurations, exports, and usage statistics.

## Features

- **OAuth2 Authentication**: Automatic token management with refresh handling
- **Complete API Coverage**: All administrative operations from the OpenAPI specification
- **Fluent Builders**: Easy-to-use builder pattern for creating complex JSON payloads
- **Type Safety**: Strongly-typed method parameters with clear documentation
- **Error Handling**: Comprehensive exception handling for all API calls

## Dependencies

Add these dependencies to your `pom.xml`:

```xml
<dependencies>
    <!-- Jackson for JSON processing -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.15.2</version>
    </dependency>
    
    <!-- Java HTTP Client (included in JDK 11+) -->
    <!-- No additional dependency needed if using JDK 11 or higher -->
</dependencies>
```

Or for Gradle (`build.gradle`):

```gradle
dependencies {
    implementation 'com.fasterxml.jackson.core:jackson-databind:2.15.2'
}
```

## Requirements

- Java 11 or higher (for HttpClient)
- Jackson 2.x for JSON processing
- SAP BTP Document Management Service instance with Admin credentials

## Quick Start

### 1. Initialize the Client

```java
SAPDocumentManagerClient client = new SAPDocumentManagerClient(
    "your-subdomain",        // Your SAP BTP subdomain
    "eu10",                  // Region (e.g., eu10, us10, ap10)
    "your-identity-zone",    // Identity zone for authentication
    "your-client-id",        // OAuth2 client ID
    "your-client-secret"     // OAuth2 client secret
);
```

### 2. Create a Repository

```java
// Create an internal repository
String repositoryJson = RepositoryBuilder.create()
    .displayName("My Document Repository")
    .description("Repository for storing documents")
    .repositoryType("internal")
    .externalId("my-repo-001")
    .versionEnabled(true)
    .virusScanEnabled(true)
    .thumbnailEnabled(true)
    .hashAlgorithms("SHA-256")
    .build();

String response = client.createRepository(repositoryJson);
String repoId = client.extractField(response, "id");
System.out.println("Created repository: " + repoId);
```

### 3. Update a Repository

```java
String updateJson = RepositoryBuilder.update()
    .description("Updated description")
    .thumbnailEnabled(true)
    .aiEnabled(true)
    .changeLogDuration(168)
    .buildUpdate();

client.updateRepository(repoId, updateJson);
```

### 4. List All Repositories

```java
String allRepositories = client.getAllRepositories();
System.out.println(allRepositories);
```

## API Coverage

### Repository Management

| Operation | Method | Description |
|-----------|--------|-------------|
| List All | `getAllRepositories()` | Retrieve all repositories |
| Get One | `getRepository(id)` | Get specific repository details |
| Create | `createRepository(json)` | Onboard a new repository |
| Update | `updateRepository(id, json)` | Update repository metadata |
| Delete | `deleteRepository(id)` | Delete a repository |
| Delete All | `deleteAllRepositories()` | Delete all repositories |
| Count | `getRepositoryCount()` | Count repositories |
| Sync All | `syncAllRepositories()` | Sync all repository metadata |
| Sync One | `syncRepository(id)` | Sync specific repository |

### Repository Configuration

| Operation | Method | Description |
|-----------|--------|-------------|
| List | `getConfigurations()` | Get all configurations |
| Create | `createConfiguration(json)` | Create new configuration |
| Update | `updateConfiguration(id, json)` | Update configuration |
| Delete | `deleteConfiguration(id)` | Delete configuration |

### Repository Export

| Operation | Method | Description |
|-----------|--------|-------------|
| Export | `exportRepository(id)` | Initiate repository export |
| Status | `getExportStatus(id)` | Check export status |
| Download | `downloadExport(id, packageId)` | Download exported data |

### Usage Statistics

| Operation | Method | Description |
|-----------|--------|-------------|
| API Usage | `getApiUsage()` | Get API call statistics |
| Storage Usage | `getStorageUsage()` | Get storage usage |
| Storage (Custom) | `getStorageUsage(unit, month, year)` | Get custom storage stats |

### Service Restore

| Operation | Method | Description |
|-----------|--------|-------------|
| List Deleted | `getDeletedRepositories()` | List deleted repositories |
| Restore Repo | `restoreRepository(id)` | Restore a deleted repository |
| Restore Instance | `restoreServiceInstance(id)` | Restore service instance |

## Advanced Examples

### Creating an External Repository (SAP S/4HANA)

```java
String externalRepoJson = RepositoryBuilder.create()
    .displayName("SAP S/4HANA Repository")
    .description("External CMIS repository")
    .repositoryType("external")
    .repositoryId("cmis-repo-id-123")
    .externalId("s4hana-repo")
    .contentServer("CONTENT_SERVER_DEST")
    .useContentServerDownload(true)
    .connection("MY_S4_DESTINATION")
    .connectionDisplayName("S/4HANA Connection")
    .build();

String response = client.createRepository(externalRepoJson);
```

### Creating a Favorites Repository

```java
String favoritesJson = RepositoryBuilder.create()
    .displayName("Favorites")
    .repositoryType("internal")
    .repositoryCategory("favorites")
    .build();

client.createRepository(favoritesJson);
```

### Configuring File Extensions

```java
import java.util.Arrays;

String updateJson = RepositoryBuilder.update()
    .fileExtensions("allow", Arrays.asList("pdf", "txt", "png", "jpeg", "docx"))
    .buildUpdate();

client.updateRepository(repoId, updateJson);
```

### Setting up Repository Configurations

```java
// Block certain file extensions
String configJson = ConfigurationBuilder.create()
    .blockedFileExtensions("bat,exe,dmg,sh")
    .tempspaceMaxContentSize(2048)  // 2GB in MB
    .crossDomainMappingAllowed(true)
    .build();

String response = client.createConfiguration(configJson);
```

### Exporting and Downloading Repository Data

```java
// 1. Initiate export
client.exportRepository(repoId);

// 2. Wait and check status
Thread.sleep(5000);
String status = client.getExportStatus(repoId);
String packageId = client.extractField(status, "packages[0].packageId");
String exportStatus = client.extractField(status, "packages[0].status");

// 3. Download when ready
if ("COMPLETED".equals(exportStatus)) {
    InputStream exportStream = client.downloadExport(repoId, packageId);
    client.saveToFile(exportStream, "repository-export.zip");
}
```

### Getting Usage Statistics

```java
// API usage for current month
String apiUsage = client.getApiUsage();
System.out.println("API calls this month: " + apiUsage);

// Storage usage in GB for specific month
String storageUsage = client.getStorageUsage("GB", "05", "2023");
System.out.println("Storage used in May 2023: " + storageUsage);
```

### Repository Lifecycle Management

```java
// Create
String createJson = RepositoryBuilder.create()
    .displayName("Test Repository")
    .repositoryType("internal")
    .externalId("test-repo")
    .versionEnabled(true)
    .build();

String response = client.createRepository(createJson);
String repoId = client.extractField(response, "id");

// Update
String updateJson = RepositoryBuilder.update()
    .description("Updated description")
    .thumbnailEnabled(true)
    .buildUpdate();
client.updateRepository(repoId, updateJson);

// Sync
client.syncRepository(repoId);

// Delete
client.deleteRepository(repoId);

// Restore if needed
Thread.sleep(2000);
client.restoreRepository(repoId);
```

## Repository Builder Reference

### Common Properties

```java
RepositoryBuilder.create()
    .displayName(String)                    // Required: Repository name
    .description(String)                    // Optional: Description
    .repositoryType(String)                 // Required: "internal" or "external"
    .repositoryCategory(String)             // Optional: "favorites", "collaboration", "instant"
    .externalId(String)                     // Unique identifier
```

### Internal Repository Features

```java
    .versionEnabled(boolean)                // Enable versioning
    .virusScanEnabled(boolean)              // Enable virus scanning
    .skipVirusScanForLargeFile(boolean)     // Skip scan for files >400MB
    .thumbnailEnabled(boolean)              // Enable thumbnail generation
    .encryptionEnabled(boolean)             // Enable encryption
    .clientCacheEnabled(boolean)            // Enable client caching
    .contentBridgeEnabled(boolean)          // For S/4HANA attachment service
    .aiEnabled(boolean)                     // Enable AI features
    .hashAlgorithms(String)                 // e.g., "SHA-256"
```

### External Repository Features

```java
    .repositoryId(String)                   // CMIS repository ID
    .contentServer(String)                  // Content server destination
    .useContentServerDownload(boolean)      // Use content server for downloads
    .connection(String)                     // Destination name
    .connectionDisplayName(String)          // Connection display name
    .connectionDescription(String)          // Connection description
```

### Repository Parameters

```java
    .changeLogDuration(int)                 // Hours (e.g., 24, 168)
    .classificationEnabled(boolean)         // Enable document classification
    .fileExtensions(String, List<String>)   // "allow" or "block", list of extensions
```

## Configuration Builder Reference

```java
ConfigurationBuilder.create()
    .blockedFileExtensions(String)          // Comma-separated: "bat,exe,dmg"
    .tempspaceMaxContentSize(int)           // Size in MB
    .crossDomainMappingAllowed(boolean)     // For Google Workspace
    .addConfig(String, String)              // Custom config name/value
    .build()
```

## Error Handling

```java
try {
    String response = client.createRepository(json);
    // Handle success
} catch (IOException e) {
    // Handle network or API errors
    System.err.println("API error: " + e.getMessage());
} catch (InterruptedException e) {
    // Handle interruption
    Thread.currentThread().interrupt();
}
```

## Authentication Details

The client uses OAuth2 Client Credentials flow:

1. **Token URL**: `https://{identityzone}.authentication.{region}.hana.ondemand.com/oauth/token`
2. **Required Scope**: `SDM_Admin`
3. **Grant Type**: `client_credentials`

Tokens are automatically refreshed 60 seconds before expiration.

### Getting Credentials

1. Access your SAP BTP Cockpit
2. Navigate to your subaccount
3. Go to Services → Instances and Subscriptions
4. Create or open your Document Management Service instance
5. Create a service key with the `SDM_Admin` scope
6. Extract `clientid`, `clientsecret`, and `url` from the service key

## Best Practices

1. **Reuse Client Instance**: Create one client instance and reuse it for multiple operations
2. **Handle Pagination**: Some list operations may return paginated results
3. **Error Handling**: Always wrap API calls in try-catch blocks
4. **Resource Cleanup**: Close InputStreams after downloading files
5. **Testing**: Use test repositories for development and testing
6. **Rate Limiting**: Be mindful of API rate limits in production

## Limitations

- Requires Java 11+ for HttpClient
- JSON responses are returned as strings (parse with Jackson if needed)
- No built-in retry logic (implement as needed)
- Synchronous operations only (no async support)

## Troubleshooting

### 401 Unauthorized
- Check your client credentials
- Verify the identity zone and region are correct
- Ensure the service key has `SDM_Admin` scope

### 404 Not Found
- Verify the repository ID exists
- Check that the base URL is correct

### 500 Internal Server Error
- Check the request JSON format
- Verify required fields are present
- Review SAP BTP logs for details

## Complete Example

See `ExampleUsage.java` for a comprehensive example demonstrating all features.

## License

This wrapper is provided as-is for use with SAP BTP Document Management Service.

## Support

For issues with:
- **This wrapper**: Review the code and adapt as needed
- **SAP BTP Document Management Service**: Contact SAP Support
- **API specification**: Refer to SAP API Business Hub

## Version History

- **1.0.0** - Initial release with full API coverage based on OpenAPI spec version 3.0.0
