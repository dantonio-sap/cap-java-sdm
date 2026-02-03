package sample.cap.java.sdm.handlers;

import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.sap.cds.services.EventContext;
import com.sap.cds.services.draft.DraftService;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.Before;
import com.sap.cds.services.handler.annotations.ServiceName;
import cds.gen.adminservice.AdminService_;
import cds.gen.adminservice.BooksAttachments;
import cds.gen.adminservice.BooksAttachments_;

@Component
@ServiceName(AdminService_.CDS_NAME)
public class AdminServiceHandler implements EventHandler {
	private static final Logger logger = LoggerFactory.getLogger(AdminServiceHandler.class);

	private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
			"application/pdf");

	@Before(event = "*", entity = "*")
	public void beforeAnyEvent(EventContext evt) {
		logger.info("Global handler triggered for event: {} for {}", evt.getEvent(), evt.getTarget());
	}

	@Before(event = { DraftService.EVENT_DRAFT_NEW }, entity = BooksAttachments_.CDS_NAME)
	public void beforeCreateDraftAttachment(final List<BooksAttachments> attachments, EventContext context) {
		attachments.forEach(attachment -> {
			attachment.setFolderName("dan");
		});
	}

	@Before(event = { DraftService.EVENT_DRAFT_PATCH }, entity = BooksAttachments_.CDS_NAME)
	public void beforeUpdateDraftAttachment(final List<BooksAttachments> attachments, EventContext context) {
		attachments.forEach(attachment -> {
			String mimeType = attachment.getMimeType();
			if (mimeType != null && !ALLOWED_MIME_TYPES.contains(mimeType)) {
				// Raise an error to stop the transaction
				throw new RuntimeException(
						"Unsupported file type: " + mimeType + ". Only JPEG, PNG, and PDF are allowed.");
			}
		});
	}
}
