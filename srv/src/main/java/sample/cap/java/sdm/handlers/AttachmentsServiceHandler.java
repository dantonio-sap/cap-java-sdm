package sample.cap.java.sdm.handlers;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sap.cds.Result;
import com.sap.cds.Row;
import com.sap.cds.feature.attachments.generated.cds4j.sap.attachments.Attachments;
import com.sap.cds.feature.attachments.generated.cds4j.sap.attachments.MediaData;
import com.sap.cds.feature.attachments.generated.cds4j.sap.attachments.StatusCode;
import com.sap.cds.feature.attachments.service.AttachmentService;
import com.sap.cds.feature.attachments.service.model.servicehandler.AttachmentCreateEventContext;
import com.sap.cds.feature.attachments.service.model.servicehandler.AttachmentMarkAsDeletedEventContext;
import com.sap.cds.feature.attachments.service.model.servicehandler.AttachmentReadEventContext;
import com.sap.cds.ql.Select;
import com.sap.cds.ql.cqn.CqnSelect;
import com.sap.cds.services.ServiceException;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.On;
import com.sap.cds.services.handler.annotations.ServiceName;
import com.sap.cds.services.persistence.PersistenceService;
import com.sap.cloud.environment.servicebinding.api.ServiceBinding;
import com.sap.documentmanager.client.SAPDocumentManagerClient;

import cds.gen.adminservice.BooksAttachments_;

/**
 * This class is an event handler that is called when an attachment is created,
 * marked as deleted, restored or read.
 */
@ServiceName(value = "*", type = AttachmentService.class)
public class AttachmentsServiceHandler implements EventHandler {
    private static final Logger logger = LoggerFactory.getLogger(AttachmentsServiceHandler.class);
    private final SAPDocumentManagerClient sdmClient;
    private final String repositoryId;

    private PersistenceService ps;

    /**
     * Creates a new AttachmentsServiceHandler using the provided
     * {@link ServiceBinding}.
     *
     * @param binding the {@link ServiceBinding} containing credentials for the sdm
     *                service
     * @throws SdmServiceException if no valid sdm service binding is found
     */
    public AttachmentsServiceHandler(ServiceBinding binding, PersistenceService persistenceService,
            ExecutorService executor) {
        final Map uaa = (Map) binding.getCredentials().get("uaa");
        final Map ecmService = (Map) ((Map) binding.getCredentials().get("endpoints")).get("ecmservice");

        // Use the service binding credentials to initialize client
        this.sdmClient = new SAPDocumentManagerClient(ecmService.get("url").toString(), uaa.get("url").toString(),
                uaa.get("clientid").toString(),
                uaa.get("clientsecret").toString());

        ps = persistenceService;

        repositoryId = System.getenv("REPOSITORY_ID");
        if (repositoryId == null) {
            throw new SdmServiceException("REPOSITORY_ID env variable not set.");
        }
    }

    @On
    void createAttachment(AttachmentCreateEventContext context) {
        logger.info(
                "Attachment Service handler called for creating attachment for entity {}",
                context.getAttachmentEntity().getQualifiedName());

        String attachmentId = (String) context.getAttachmentIds().get(Attachments.ID);
        MediaData data = context.getData();
        String fileName = data.getFileName();

        try {
            String folderName = getFolderNameById(attachmentId);
            String path = generatePath(folderName);

            String objectId = sdmClient.createDocument(repositoryId, path, attachmentId,
                    data.getContent().readAllBytes(),
                    "cmis:document");
            logger.info("Uploaded file to objectId {}", objectId);
            context.getData().setStatus(StatusCode.SCANNING);
            context.setIsInternalStored(false);
            context.setContentId(objectId);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServiceException("Failed to upload file {}", fileName, ex);
        } catch (SdmServiceException | IOException ex) {
            throw new ServiceException("Failed to upload file {}", fileName, ex);
        } finally {
            context.setCompleted();
        }
    }

    @On
    void markAttachmentAsDeleted(AttachmentMarkAsDeletedEventContext context) {
        logger.info("OS Attachment Service handler called for marking attachment as deleted with document id {}",
                context.getContentId());

        try {
            sdmClient.deleteObject(repositoryId, context.getContentId());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServiceException(
                    "Failed to delete file with document id {}", context.getContentId(), ex);
        } catch (SdmServiceException | IOException ex) {
            throw new ServiceException(
                    "Failed to delete file with document id {}", context.getContentId(), ex);
        } finally {
            context.setCompleted();
        }
    }

    @On
    void readAttachment(AttachmentReadEventContext context) {
        logger.info(
                "Attachment Service handler called for reading attachment with document id: {}",
                context.getContentId());
        try {
            String contentId = context.getContentId();

            String folderName = "root/" + getFolderNameByContentId(contentId);

            HttpResponse<InputStream> inputStream = sdmClient.downloadFile(repositoryId, contentId,
                    folderName, context.getData().getFileName());
            if (inputStream != null) {
                context.getData().setContent(inputStream.body());
            } else {
                logger.error("Document not found for id {}", context.getContentId());
                throw new ServiceException(
                        "Document not found for id " + context.getContentId(),
                        context.getContentId());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServiceException(
                    "Failed to read file with document id {}", context.getContentId(), ex);
        } catch (SdmServiceException | IOException ex) {
            throw new ServiceException(
                    "Failed to read file with document id {}", context.getContentId(), ex);
        } finally {
            context.setCompleted();
        }
    }

    // Utility Methods
    private String getFolderNameById(String attachmentId) {
        CqnSelect objectQueryDraft = Select.from(BooksAttachments_.CDS_NAME + "_drafts")
                .where(o -> o.get("ID").eq(attachmentId));
        Result attachmentResult = ps.run(objectQueryDraft);
        if (attachmentResult.rowCount() < 1) {
            // Try non draft table
            CqnSelect objectQuery = Select.from(BooksAttachments_.CDS_NAME)
                    .where(o -> o.get("ID").eq(attachmentId));
            attachmentResult = ps.run(objectQuery);
        }
        Row row = attachmentResult.single();
        return row.get("folderName") != null ? row.get("folderName").toString() : "";
    }

    private String getFolderNameByContentId(String contentId) {
        CqnSelect objectQueryDraft = Select.from(BooksAttachments_.CDS_NAME + "_drafts")
                .where(o -> o.get("contentId").eq(contentId));
        Result attachmentResult = ps.run(objectQueryDraft);
        if (attachmentResult.rowCount() < 1) {
            // Try non draft table
            CqnSelect objectQuery = Select.from(BooksAttachments_.CDS_NAME)
                    .where(o -> o.get("contentId").eq(contentId));
            attachmentResult = ps.run(objectQuery);
        }
        Row row = attachmentResult.single();
        return row.get("folderName") != null ? row.get("folderName").toString() : "";
    }

    private String generatePath(String folderName) {
        // Check and create folder if doesn't exist
        try {
            sdmClient.createFolder(repositoryId, "root", folderName);
        } catch (IOException e) {
            logger.error(e.getMessage());
        } catch (InterruptedException e) {
            logger.error(e.getMessage());
        }
        return "root/" + folderName;
    }

}
