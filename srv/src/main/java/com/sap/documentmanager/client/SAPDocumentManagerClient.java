package com.sap.documentmanager.client;

import com.fasterxml.jackson.databind.ObjectMapper;

import sample.cap.java.sdm.handlers.SdmServiceException;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Java wrapper for SAP BTP Document Management Service, Integration Option
 * Admin APIs.
 * 
 * This client handles OAuth2 authentication and provides methods to interact
 * with
 * all administrative operations including repository management, configuration,
 * export, usage statistics, and service restore operations.
 */
public class SAPDocumentManagerClient {

    private final String baseUrl;
    private final String tokenUrl;
    private final String clientId;
    private final String clientSecret;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private String accessToken;
    private long tokenExpiresAt;

    /**
     * Initialize the SAP Document Manager Client.
     * 
     * @param baseurl      The Base URL API of the SDM Service
     * @param authurl      The Authentication Base URL for the SDM Service
     * @param clientId     OAuth2 client ID
     * @param clientSecret OAuth2 client secret
     */
    public SAPDocumentManagerClient(String baseurl, String authurl,
            String clientId, String clientSecret) {
        this.baseUrl = baseurl;
        this.tokenUrl = String.format("%s/oauth/token", authurl);
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Authenticate and obtain an OAuth2 access token.
     * 
     * @throws IOException          if authentication fails
     * @throws InterruptedException if the request is interrupted
     */
    private void authenticate() throws IOException, InterruptedException {
        if (accessToken != null && System.currentTimeMillis() < tokenExpiresAt) {
            return; // Token is still valid
        }

        String auth = Base64.getEncoder().encodeToString(
                (clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));

        String body = "grant_type=client_credentials";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(tokenUrl))
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Authentication failed: " + response.body());
        }

        JsonNode tokenResponse = objectMapper.readTree(response.body());
        this.accessToken = tokenResponse.get("access_token").asText();
        int expiresIn = tokenResponse.get("expires_in").asInt();
        this.tokenExpiresAt = System.currentTimeMillis() + (expiresIn - 60) * 1000L; // Refresh 60s early
    }

    /**
     * Execute an HTTP request with automatic authentication.
     */
    private HttpResponse<String> executeRequest(HttpRequest.Builder requestBuilder)
            throws IOException, InterruptedException {
        authenticate();

        HttpRequest request = requestBuilder
                .header("Authorization", "Bearer " + accessToken)
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Execute an HTTP request that returns binary data.
     */
    private HttpResponse<InputStream> executeDownloadRequest(HttpRequest.Builder requestBuilder)
            throws IOException, InterruptedException {
        authenticate();

        HttpRequest request = requestBuilder
                .header("Authorization", "Bearer " + accessToken)
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
    }

    // ==================== REPOSITORY MANAGEMENT ====================

    /**
     * Retrieve all added repositories.
     * 
     * @return JSON response containing all repositories
     */
    public String getAllRepositories() throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories"))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Retrieve a specific repository by ID.
     * 
     * @param repositoryId The repository ID
     * @return JSON response containing repository details
     */
    public String getRepository(String repositoryId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories/" + repositoryId))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Create a new repository (onboard).
     * 
     * @param repositoryJson JSON payload for repository creation
     * @return JSON response containing created repository details
     */
    public String createRepository(String repositoryJson) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(repositoryJson));

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Update a repository's metadata parameters.
     * 
     * @param repositoryId The repository ID
     * @param updateJson   JSON payload with update parameters
     * @return JSON response containing updated repository details
     */
    public String updateRepository(String repositoryId, String updateJson)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories/" + repositoryId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(updateJson));

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Delete a specific repository.
     * 
     * @param repositoryId The repository ID
     * @return JSON response confirming deletion
     */
    public String deleteRepository(String repositoryId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories/" + repositoryId))
                .DELETE();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Delete all repositories.
     * 
     * @return JSON response confirming deletion
     */
    public String deleteAllRepositories() throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories"))
                .DELETE();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Count all added repositories.
     * 
     * @return JSON response containing repository count
     */
    public String getRepositoryCount() throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories/count"))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Sync metadata of all repositories.
     * 
     * @return JSON response confirming synchronization
     */
    public String syncAllRepositories() throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories/sync"))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Sync metadata of a specific repository.
     * 
     * @param repositoryId The repository ID
     * @return JSON response confirming synchronization
     */
    public String syncRepository(String repositoryId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositories/sync/" + repositoryId))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    // ==================== REPOSITORY CONFIGURATION ====================

    /**
     * Retrieve all repository configurations.
     * 
     * @return JSON response containing all configurations
     */
    public String getConfigurations() throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/configs"))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Create a new repository configuration.
     * 
     * @param configJson JSON payload for configuration creation
     * @return JSON response containing created configuration
     */
    public String createConfiguration(String configJson) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/configs"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(configJson));

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Update a repository configuration.
     * 
     * @param configId   The configuration ID
     * @param updateJson JSON payload with update parameters
     * @return JSON response containing updated configuration
     */
    public String updateConfiguration(String configId, String updateJson)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/configs/" + configId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(updateJson));

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Delete a repository configuration.
     * 
     * @param configId The configuration ID
     * @return JSON response confirming deletion
     */
    public String deleteConfiguration(String configId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/configs/" + configId))
                .DELETE();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    // ==================== REPOSITORY EXPORT ====================

    /**
     * Initiate repository metadata export.
     * 
     * @param repositoryId The repository ID
     * @return JSON response confirming export initiation
     */
    public String exportRepository(String repositoryId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v3/repositories/export/" + repositoryId))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody());

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Get status of repository metadata export.
     * 
     * @param repositoryId The repository ID
     * @return JSON response containing export status
     */
    public String getExportStatus(String repositoryId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v3/repositories/export/status/" + repositoryId))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Download exported metadata of the repository.
     * 
     * @param repositoryId The repository ID
     * @param packageId    The package ID from export status
     * @return InputStream containing the exported zip file
     */
    public InputStream downloadExport(String repositoryId, String packageId)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v3/repositories/export/download/" +
                        repositoryId + "/" + packageId))
                .GET();

        HttpResponse<InputStream> response = executeDownloadRequest(request);
        return response.body();
    }

    // ==================== USAGE STATISTICS ====================

    /**
     * Check API usage of service instance.
     * 
     * @return JSON response containing API usage statistics
     */
    public String getApiUsage() throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/usage/api"))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Check storage usage of service instance.
     * 
     * @param unit      Storage unit (KB, MB, GB, TB) - optional
     * @param fromMonth Month number (e.g., "05") - optional
     * @param fromYear  Year (e.g., "2023") - optional
     * @return JSON response containing storage usage statistics
     */
    public String getStorageUsage(String unit, String fromMonth, String fromYear)
            throws IOException, InterruptedException {
        StringBuilder url = new StringBuilder(baseUrl + "/rest/v2/usage/storage");
        Map<String, String> params = new HashMap<>();

        if (unit != null && !unit.isEmpty()) {
            params.put("unit", unit);
        }
        if (fromMonth != null && !fromMonth.isEmpty()) {
            params.put("fromMonth", fromMonth);
        }
        if (fromYear != null && !fromYear.isEmpty()) {
            params.put("fromYear", fromYear);
        }

        if (!params.isEmpty()) {
            url.append("?");
            params.forEach((key, value) -> {
                try {
                    url.append(key).append("=")
                            .append(URLEncoder.encode(value, StandardCharsets.UTF_8))
                            .append("&");
                } catch (Exception e) {
                    // Should not happen with StandardCharsets.UTF_8
                }
            });
            url.setLength(url.length() - 1); // Remove trailing &
        }

        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(url.toString()))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Check storage usage with default parameters.
     * 
     * @return JSON response containing storage usage statistics
     */
    public String getStorageUsage() throws IOException, InterruptedException {
        return getStorageUsage(null, null, null);
    }

    // ==================== SERVICE RESTORE ====================

    /**
     * Retrieve all deleted repositories.
     * 
     * @return JSON response containing all deleted repositories
     */
    public String getDeletedRepositories() throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/deleted/repositories"))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Restore a deleted repository.
     * 
     * @param repositoryId The repository ID to restore
     * @return JSON response containing restored repository details
     */
    public String restoreRepository(String repositoryId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/deleted/repositories/" + repositoryId + "/restore"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody());

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Restore a deleted service instance.
     * 
     * @param instanceId The service instance ID to restore
     * @return JSON response confirming restoration
     */
    public String restoreServiceInstance(String instanceId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/deleted/instances/" + instanceId + "/restore"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody());

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    // ==================== DEPRECATED REPOSITORY OFFBOARD ====================

    /**
     * Offboard a repository (Deprecated - use deleteRepository instead).
     * 
     * @param repositoryId The repository ID
     * @return Response confirming offboard request
     */
    @Deprecated
    public String offboardRepository(String repositoryId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositoryOffBoard/" + repositoryId +
                        "?cmisaction=repositoryOffBoard"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody());

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Get offboard status (Deprecated).
     * 
     * @param repositoryId The repository ID
     * @return JSON response containing offboard status
     */
    @Deprecated
    public String getOffboardStatus(String repositoryId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositoryOffBoard/" + repositoryId +
                        "?cmisselector=repositoryStatus"))
                .GET();

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    /**
     * Download offboarded repository (Deprecated).
     * 
     * @param repositoryId The repository ID
     * @return InputStream containing the offboarded repository
     */
    @Deprecated
    public InputStream downloadOffboardedRepository(String repositoryId)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v2/repositoryOffBoard/" + repositoryId +
                        "?cmisaction=getRepositoryDocument"))
                .GET();

        HttpResponse<InputStream> response = executeDownloadRequest(request);
        return response.body();
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Parse JSON response to extract a specific field.
     * 
     * @param jsonResponse The JSON response string
     * @param fieldPath    Dot-separated path to the field (e.g., "repository.id")
     * @return The field value as a string, or null if not found
     */
    public String extractField(String jsonResponse, String fieldPath) throws IOException {
        JsonNode root = objectMapper.readTree(jsonResponse);
        String[] parts = fieldPath.split("\\.");

        JsonNode current = root;
        for (String part : parts) {
            if (current == null)
                return null;
            current = current.get(part);
        }

        return current != null ? current.asText() : null;
    }

    /**
     * Save an InputStream to a file.
     * 
     * @param inputStream The input stream to save
     * @param outputFile  The output file path
     */
    public void saveToFile(InputStream inputStream, String outputFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }

    // ==================== CMIS METHODS ====================
    /**
     * Create a document in a specified folder within a repository.
     * 
     * @param repositoryId  The repository ID
     * @param directoryPath The folder path (e.g., "folder1/subfolder")
     * @param fileName      The name of the document
     * @param fileContent   The file content as bytes
     * @param objectTypeId  The CMIS object type (default: "cmis:document")
     * @return JSON response containing created document details
     */
    public String createDocument(String repositoryId, String directoryPath, String fileName, byte[] fileContent,
            String objectTypeId)
            throws IOException, InterruptedException {

        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("browser/")
                .append(repositoryId + "/")
                .append(directoryPath);

        String boundary = "----FormBoundary" + System.currentTimeMillis();
        java.util.List<MultipartField> fields = new java.util.ArrayList<>();
        fields.add(MultipartField.textField("cmisaction", "createDocument"));
        fields.add(MultipartField.textField("propertyId[0]", "cmis:name"));
        fields.add(MultipartField.textField("propertyValue[0]", fileName));
        fields.add(MultipartField.textField("propertyId[1]", "cmis:objectTypeId"));
        fields.add(MultipartField.textField("propertyValue[1]", "cmis:document"));
        fields.add(MultipartField.textField("_charset_", "UTF-8"));
        fields.add(MultipartField.fileField("media", fileName, fileContent, "application/octet-stream"));
        fields.add(MultipartField.textField("succint", "true"));
        byte[] body = buildMultipartBody(boundary, fields);

        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString()))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body));

        HttpResponse<String> response = executeRequest(request);

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            JsonNode createResponse = objectMapper.readTree(response.body());
            String objectId = createResponse.path("properties").path("cmis:objectId").path("value").asText();
            return objectId;
        } else {
            throw new SdmServiceException(response.body());
        }
    }

    /**
     * Build multipart form data body from a list of fields.
     * Supports both text and binary fields.
     * 
     * @param boundary The boundary string for multipart data
     * @param fields   List of MultipartField objects to include in the body
     * @return Byte array containing the complete multipart body
     */
    private byte[] buildMultipartBody(String boundary, java.util.List<MultipartField> fields) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        String CRLF = "\r\n";

        for (MultipartField field : fields) {
            baos.write(("--" + boundary + CRLF).getBytes(StandardCharsets.UTF_8));

            if (field.isFile()) {
                // Binary field with filename
                String contentDisposition = String.format(
                        "Content-Disposition: form-data; name=\"%s\"; filename=\"%s\"\r\n",
                        field.getName(), field.getFilename());
                baos.write(contentDisposition.getBytes(StandardCharsets.UTF_8));
                baos.write(("Content-Type: " + field.getContentType() + "\r\n\r\n")
                        .getBytes(StandardCharsets.UTF_8));
                baos.write(field.getContent());
            } else {
                // Text field
                String contentDisposition = String.format("Content-Disposition: form-data; name=\"%s\"\r\n\r\n",
                        field.getName());
                baos.write(contentDisposition.getBytes(StandardCharsets.UTF_8));
                baos.write(field.getContent());
            }
            baos.write(CRLF.getBytes(StandardCharsets.UTF_8));
        }

        // closing boundary
        baos.write(("--" + boundary + "--" + CRLF).getBytes(StandardCharsets.UTF_8));

        return baos.toByteArray();
    }

    /**
     * Helper method to build multipart body for document creation.
     * This method maintains backward compatibility with the previous API.
     * 
     * @deprecated Use buildMultipartBody(String, List&lt;MultipartField&gt;)
     *             instead
     */
    @Deprecated
    private byte[] buildMultipartBodyForDocument(String boundary, String fileName, byte[] fileContent,
            String objectTypeId) throws IOException {
        java.util.List<MultipartField> fields = new java.util.ArrayList<>();
        fields.add(MultipartField.textField("cmisaction", "createDocument"));
        fields.add(MultipartField.textField("propertyId[0]", "cmis:name"));
        fields.add(MultipartField.textField("propertyValue[0]", fileName));
        fields.add(MultipartField.textField("propertyId[1]", "cmis:objectTypeId"));
        fields.add(MultipartField.textField("propertyValue[1]",
                objectTypeId != null ? objectTypeId : "cmis:document"));
        fields.add(MultipartField.textField("_charset_", "UTF-8"));
        fields.add(MultipartField.fileField("media", fileName, fileContent, "application/octet-stream"));

        return buildMultipartBody(boundary, fields);
    }

    // ==================== DOCUMENT DOWNLOAD ====================

    /**
     * Download a file from a repository by object ID.
     * 
     * @param repositoryId The repository ID
     * @param objectId     The unique object identifier of the document
     * @param fileName     The name of the file (optional, used for the download
     *                     filename)
     * @return InputStream containing the file content
     */
    public HttpResponse<InputStream> downloadFile(String repositoryId, String objectId, String path, String fileName)
            throws IOException, InterruptedException {
        return downloadFile(repositoryId, objectId, path, fileName, "attachment");
    }

    /**
     * Download a file from a repository by object ID with specified download type.
     * 
     * @param repositoryId The repository ID
     * @param objectId     The unique object identifier of the document
     * @param fileName     The name of the file (optional, used for the download
     *                     filename)
     * @param downloadType Download type: "attachment" or "inline"
     * @return InputStream containing the file content
     */
    public HttpResponse<InputStream> downloadFile(String repositoryId, String objectId, String path, String fileName,
            String downloadType)
            throws IOException, InterruptedException {

        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("browser/")
                .append(repositoryId)
                .append("/" + path + "?cmisselector=content");

        if (objectId != null && !objectId.isEmpty()) {
            urlBuilder.append("&objectId=").append(URLEncoder.encode(objectId,
                    StandardCharsets.UTF_8));
        }

        if (downloadType != null && !downloadType.isEmpty()) {
            urlBuilder.append("&download=").append(URLEncoder.encode(downloadType,
                    StandardCharsets.UTF_8));
        }

        if (fileName != null && !fileName.isEmpty()) {
            urlBuilder.append("&filename=").append(URLEncoder.encode(fileName,
                    StandardCharsets.UTF_8));
        }

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString()))
                .GET();

        return executeDownloadRequest(requestBuilder);
    }

    public String createFolder(String repositoryId, String parentFolder, String folderName)
            throws IOException, InterruptedException {

        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("browser/")
                .append(repositoryId + "/")
                .append(parentFolder);

        String boundary = "----FormBoundary" + System.currentTimeMillis();
        java.util.List<MultipartField> fields = new java.util.ArrayList<>();
        fields.add(MultipartField.textField("cmisaction", "createFolder"));
        fields.add(MultipartField.textField("propertyId[0]", "cmis:name"));
        fields.add(MultipartField.textField("propertyValue[0]", folderName));
        fields.add(MultipartField.textField("propertyId[1]", "cmis:objectTypeId"));
        fields.add(MultipartField.textField("propertyValue[1]", "cmis:folder"));
        fields.add(MultipartField.textField("succint", "true"));

        byte[] body = buildMultipartBody(boundary, fields);

        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString()))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body));

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }

    public String deleteObject(String repositoryId, String objectId)
            throws IOException, InterruptedException {

        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("browser/")
                .append(repositoryId + "/root");

        String boundary = "----FormBoundary" + System.currentTimeMillis();
        java.util.List<MultipartField> fields = new java.util.ArrayList<>();
        fields.add(MultipartField.textField("cmisaction", "delete"));
        fields.add(MultipartField.textField("objectId", objectId));
        fields.add(MultipartField.textField("allVersions", "true"));
        byte[] body = buildMultipartBody(boundary, fields);

        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString()))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body));

        HttpResponse<String> response = executeRequest(request);
        return response.body();
    }
}

/**
 * Represents a single field in a multipart form data request.
 * Can be either a text field or a binary/file field.
 */
class MultipartField {
    private final String name;
    private final byte[] content;
    private final boolean isFile;
    private final String filename;
    private final String contentType;

    /**
     * Private constructor for MultipartField.
     */
    private MultipartField(String name, byte[] content, boolean isFile, String filename, String contentType) {
        this.name = name;
        this.content = content;
        this.isFile = isFile;
        this.filename = filename;
        this.contentType = contentType;
    }

    /**
     * Create a text field.
     * 
     * @param name  Field name
     * @param value Field value (text)
     * @return MultipartField instance
     */
    public static MultipartField textField(String name, String value) {
        return new MultipartField(name, value.getBytes(java.nio.charset.StandardCharsets.UTF_8), false, null,
                null);
    }

    /**
     * Create a file/binary field.
     * 
     * @param name        Field name
     * @param filename    The filename to include in the Content-Disposition header
     * @param content     The binary content
     * @param contentType The MIME type of the content (e.g.,
     *                    "application/octet-stream")
     * @return MultipartField instance
     */
    public static MultipartField fileField(String name, String filename, byte[] content, String contentType) {
        return new MultipartField(name, content, true, filename, contentType);
    }

    public String getName() {
        return name;
    }

    public byte[] getContent() {
        return content;
    }

    public boolean isFile() {
        return isFile;
    }

    public String getFilename() {
        return filename;
    }

    public String getContentType() {
        return contentType;
    }
}
