package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.api;

import app.krista.extensions.util.KeyValueStore;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SessionManager;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.audit.SampleJiraextensionAuditService;
import app.krista.ksdk.authentication.AuthorizationListener;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.extension.authentication.AbstractAtlassianAuthResource;

import javax.inject.Inject;
import javax.ws.rs.Path;

/**
 * Serves the Authentication tab (auth/index.html, extracted from the SDK jar at build time). Two
 * traps this class must get right: share the ONE audit store with the audit resource (Trap 5), and
 * mark the account from the OAuth state on callback success, not the no-arg account (Trap 6).
 */
@Path("/sdk")
public final class SampleJiraextensionAuthUiResource extends AbstractAtlassianAuthResource<SampleJiraextensionAttributes> {

    private final SampleJiraextensionAttributes attributes;
    private final KeyValueStore keyValueStore;
    private final AuthorizationListener authorizationListener;

    @Inject
    public SampleJiraextensionAuthUiResource(SampleJiraextensionAttributes attributes, SampleJiraextensionService service,
                                              SessionManager sessionManager, RequestContext requestContext,
                                              KeyValueStore keyValueStore, AuthorizationListener authorizationListener,
                                              SampleJiraextensionAuditService auditService) {
        super("jira", requestContext.getInvokerId(), sessionManager, service, auditService.getAuditStore());
        this.attributes = attributes;
        this.keyValueStore = keyValueStore;
        this.authorizationListener = authorizationListener;
    }

    @Override
    protected SampleJiraextensionAttributes loadAttributes(String key) {
        return attributes;
    }

    @Override
    protected boolean saveAttributes(SampleJiraextensionAttributes attributes, String key) {
        // The Krista Setup-tab attribute screen is the system of record; the candidate attrs are
        // already applied in-memory by the base class.
        return true;
    }

    @Override
    protected void onOAuthCallbackSuccess(String refreshTokenKey, String accountId) {
        if (accountId != null && !accountId.isBlank()) {
            authorizationListener.authorized(accountId);
        } else {
            authorizationListener.authorized();
        }
    }

    @Override
    protected void removeTokens(SampleJiraextensionAttributes attributes) {
        restoreCredentialsModeFromSnapshot(attributes);
        if (attributes.areOAuthCredentialsPresent() || attributes.isManagedCredentialsEnabled()) {
            keyValueStore.remove(appWideTokenKey(attributes));
        }
    }
}
