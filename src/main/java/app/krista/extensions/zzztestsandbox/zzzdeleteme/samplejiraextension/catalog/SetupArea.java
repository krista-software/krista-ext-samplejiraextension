package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.catalog;

import app.krista.extension.authorization.MustAuthorizeException;
import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.ExtensionResponseBuilder;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.audit.SampleJiraextensionAuditService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration.CurrentUserDto;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration.JiraConnectionVerifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Setup area — the only Area this extension ships. No business (Jira issue/project/user) catalog
 * requests are implemented, per the requirement; these two standard requests exist solely to let
 * an operator verify the saved Jira credentials work.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "50d95e1e-1d1a-402e-8354-f6ee5b292977")
public class SetupArea {

    private static final Logger LOG = LoggerFactory.getLogger(SetupArea.class);

    private final SampleJiraextensionAttributes attributes;
    private final SampleJiraextensionService service;
    private final JiraConnectionVerifier connectivityChecker;
    private final SampleJiraextensionAuditService auditService;
    private final String invokerId;

    @Inject
    public SetupArea(SampleJiraextensionAttributes attributes, SampleJiraextensionService service,
                      JiraConnectionVerifier connectivityChecker, SampleJiraextensionAuditService auditService,
                      Invoker invoker) {
        this.attributes = attributes;
        this.service = service;
        this.connectivityChecker = connectivityChecker;
        this.auditService = auditService;
        this.invokerId = invoker.getInvokerId();
    }

    @CatalogRequest(
            id = "localDomainRequest_6a1f8e2c-9b3d-4f5a-8c7e-2d4b6a8c1e3f",
            name = "Test Connection",
            description = "Validate connectivity and authentication against the configured Jira site",
            area = "SetUp",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Success", required = false)
    @Field.Text(name = "Message", required = false)
    public ExtensionResponse testConnection() {
        Map<String, Object> out = new LinkedHashMap<>();
        CurrentUserDto[] result = new CurrentUserDto[1];
        try {
            auditService.executeCatalog(invokerId, "Test Connection",
                    () -> result[0] = connectivityChecker.verify(attributes, service));
            out.put("Success", true);
            out.put("Message", "Connected to Jira as " + result[0].displayName + " (" + result[0].accountId + ").");
        } catch (MustAuthorizeException e) {
            // Let the platform prompt the user to sign in — do not convert to a normal failure.
            auditService.authFailure(invokerId, "Test Connection", e);
            throw e;
        } catch (Exception e) {
            LOG.error("Test Connection failed for invoker {}", invokerId, e);
            out.put("Success", false);
            out.put("Message", e.getMessage());
        }
        return new ExtensionResponseBuilder().success(out).build();
    }

    @CatalogRequest(
            id = "localDomainRequest_9d2e4f6a-1b3c-4d5e-9f7a-3c5e7a9c1b2d",
            name = "Health Check",
            description = "Check the extension's own JVM health (heap usage)",
            area = "SetUp",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Is Healthy", required = false)
    @Field(name = "Heap Used MB", type = "Number", required = false)
    @Field.Text(name = "Details", required = false)
    public ExtensionResponse healthCheck() {
        Map<String, Object> out = new LinkedHashMap<>();
        long[] heapUsedMb = new long[1];
        try {
            auditService.executeCatalog(invokerId, "Health Check", () -> {
                MemoryMXBean memBean = ManagementFactory.getMemoryMXBean();
                heapUsedMb[0] = memBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
            });
            out.put("Is Healthy", true);
            out.put("Heap Used MB", (double) heapUsedMb[0]);
            out.put("Details", "OK");
        } catch (Exception e) {
            LOG.error("Health Check failed for invoker {}", invokerId, e);
            out.put("Is Healthy", false);
            out.put("Heap Used MB", 0.0);
            out.put("Details", e.getMessage());
        }
        return new ExtensionResponseBuilder().success(out).build();
    }
}
