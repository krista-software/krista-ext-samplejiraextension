package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.api;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SessionManager;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.audit.SampleJiraextensionAuditService;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.audit.AbstractAuditResource;
import app.krista.sdk.atlassian.audit.AuditData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.ws.rs.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Serves the Audit Dashboard tab. Shares the ONE KeyValueAuditStore the auth-UI resource also uses
 * (Trap 5) so sign-in events and catalog-request events land in the same dashboard.
 */
@Path("/sdk/audit")
public final class SampleJiraextensionAuditResource extends AbstractAuditResource {

    private static final Logger LOG = LoggerFactory.getLogger(SampleJiraextensionAuditResource.class);

    private final SampleJiraextensionAttributes attributes;
    private final SampleJiraextensionAuditService auditService;

    @Inject
    public SampleJiraextensionAuditResource(SampleJiraextensionAuditService auditService, RequestContext requestContext,
                                             SampleJiraextensionAttributes attributes, SessionManager sessionManager) {
        super(requestContext.getInvokerId());
        this.auditService = auditService;
        this.attributes = attributes;
    }

    @Override
    protected AuditData getAuditData(String invokerId, Long from, Long to, String type, String status) {
        return auditService.getAuditStore().getData(invokerId, from, to, type, status);
    }

    @Override
    protected void clearAuditRecords(String invokerId, Long from, Long to) {
        auditService.getAuditStore().clearRecords(invokerId, from, to);
    }

    @Override
    protected Map<String, Object> getGlobalCounter() {
        return auditService.getAuditStore().getGlobalCounter();
    }

    @Override
    protected Map<String, Object> buildHealthResponse() {
        Map<String, Object> health = new LinkedHashMap<>();
        try {
            String authMethod = "not configured";
            if (attributes.areOAuthCredentialsPresent()) {
                authMethod = attributes.isServiceAccountModeEnabled() ? "OAUTH2_CLIENT_CREDENTIALS" : "OAUTH2";
            } else if (attributes.areBasicCredentialsPresent()) {
                authMethod = "BASIC";
            }
            health.put("authMethod", authMethod);
            health.put("host", attributes.getHostUrl());
            health.put("username", attributes.getUserName());
            health.put("clientId", mask(attributes.getClientId()));
            // Client secret is never exposed, not even masked.
        } catch (Exception e) {
            LOG.debug("Health panel build failed", e);
            health.put("error", "health panel unavailable");
        }
        return health;
    }
}
