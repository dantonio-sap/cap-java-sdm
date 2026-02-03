package sample.cap.java.sdm.configuration;

import sample.cap.java.sdm.handlers.AttachmentsServiceHandler;

import com.sap.cds.services.environment.CdsEnvironment;
import com.sap.cds.services.persistence.PersistenceService;
import com.sap.cds.services.runtime.CdsRuntimeConfiguration;
import com.sap.cds.services.runtime.CdsRuntimeConfigurer;
import com.sap.cloud.environment.servicebinding.api.ServiceBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The class registers the event handlers for the attachments feature based on
 * filesystem.
 */
public class Registration implements CdsRuntimeConfiguration {
    private static final Logger logger = LoggerFactory.getLogger(Registration.class);

    @Override
    public void eventHandlers(CdsRuntimeConfigurer configurer) {
        var persistenceService = configurer
                .getCdsRuntime()
                .getServiceCatalog()
                .getService(PersistenceService.class, PersistenceService.DEFAULT_NAME);

        Optional<ServiceBinding> bindingOpt = getSapDocMgrBinding(configurer.getCdsRuntime().getEnvironment());
        if (bindingOpt.isPresent()) {
            ExecutorService executor = Executors.newCachedThreadPool();
            configurer.eventHandler(
                    new AttachmentsServiceHandler(bindingOpt.get(), persistenceService, executor));
            logger.info("Registered SDM Attachments Service Handler.");
        } else {
            logger.warn(
                    "No service binding to SAP Document Manager (sdm) Service found, hence the Attachments Service Handler is not connected!");
        }

    }

    /**
     * Retrieves the {@link ServiceBinding} for the SAP Doc Mgmt (sdm) service from
     * the
     * given {@link CdsEnvironment}.
     *
     * @param environment the {@link CdsEnvironment} to retrieve the service binding
     *                    from
     * @return an {@link Optional} containing the {@link ServiceBinding} for
     *         "sdm" if available, or {@link Optional#empty()} if not found
     */
    private static Optional<ServiceBinding> getSapDocMgrBinding(CdsEnvironment environment) {
        return environment
                .getServiceBindings()
                .filter(b -> b.getServiceName().map(name -> name.equals("sdm")).orElse(false))
                .findFirst();
    }
}