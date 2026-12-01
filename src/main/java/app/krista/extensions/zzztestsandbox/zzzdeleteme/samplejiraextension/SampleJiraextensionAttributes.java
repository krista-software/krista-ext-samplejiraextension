package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration.JiraClient;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration.JiraConnectionVerifier;
import app.krista.ksdk.context.AuthorizationContext;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.attributes.BaseAtlassianAttributes;
import app.krista.sdk.atlassian.attributes.CredentialFieldNames;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Map;

/**
 * Connection/credential model for SampleJiraextension. The five credential @Field.Text
 * declarations themselves live on {@link SampleJiraextensionExtension} (the Setup tab); this class
 * only resolves/validates them, with a fallback to Authentication-tab-only snapshots (Trap 3a).
 */
@Service
public class SampleJiraextensionAttributes extends BaseAtlassianAttributes {

    private static final Logger LOG = LoggerFactory.getLogger(SampleJiraextensionAttributes.class);

    public static final String HOST_URL = "Jira Site URL";
    public static final String USER_NAME = "Account Email";
    public static final String AUTH_TOKEN = "API Token";
    public static final String CLIENT_ID = "OAuth Client ID";
    public static final String CLIENT_SECRET = "OAuth Client Secret";
    public static final String CREDENTIALS_MODE = "Credentials Mode";
    public static final String SERVICE_ACCOUNT = "Service Account";

    private final Invoker invoker;
    private final RequestContext requestContext;
    private final SessionManager sessionManager;
    private final AuthorizationContext authorizationContext;

    @Inject
    public SampleJiraextensionAttributes(Invoker invoker, RequestContext requestContext,
                                          SessionManager sessionManager, AuthorizationContext authorizationContext) {
        super(invoker, new CredentialFieldNames(HOST_URL, USER_NAME, AUTH_TOKEN, CLIENT_ID, CLIENT_SECRET));
        this.invoker = invoker;
        this.requestContext = requestContext;
        this.sessionManager = sessionManager;
        this.authorizationContext = authorizationContext;
    }

    @Override
    protected String getCredentialsModeFieldName() {
        return CREDENTIALS_MODE;
    }

    @Override
    protected String getExtensionType() {
        return SampleJiraextensionConstants.EXTENSION_TYPE;
    }

    @Override
    protected String getServiceAccountFieldName() {
        return SERVICE_ACCOUNT;
    }

    private String credSnap(String field) {
        if (sessionManager == null || requestContext == null) {
            return null;
        }
        return sessionManager.get("cred." + requestContext.getInvokerId() + "." + field);
    }

    @Override
    public String getClientId() {
        String v = super.getClientId();
        return (v != null && !v.isBlank()) ? v : credSnap("clientId");
    }

    @Override
    public String getClientSecret() {
        String v = super.getClientSecret();
        return (v != null && !v.isBlank()) ? v : credSnap("clientSecret");
    }

    @Override
    public String getHostUrl() {
        String v = super.getHostUrl();
        return (v != null && !v.isBlank()) ? v : credSnap("hostUrl");
    }

    @Override
    public String getUserName() {
        String v = super.getUserName();
        return (v != null && !v.isBlank()) ? v : credSnap("userName");
    }

    @Override
    public String getAuthToken() {
        String v = super.getAuthToken();
        return (v != null && !v.isBlank()) ? v : credSnap("authToken");
    }

    @Override
    public boolean isManagedCredentialsEnabled() {
        String snapshotMode = credSnap("credentialsMode");
        if (snapshotMode != null && !snapshotMode.isBlank()) {
            return "managed".equalsIgnoreCase(snapshotMode);
        }
        return super.isManagedCredentialsEnabled();
    }

    /**
     * Backs both the Setup-tab's own TEST_CONNECTION hook and the Authentication tab's Test
     * Connection button (AbstractAtlassianAuthResource delegates here) — reject partial
     * credentials, then fetch "myself" to prove the saved credentials actually work.
     */
    @Override
    protected void testConnection(Map<String, Object> rawAttributes) {
        if (!areBasicCredentialsPresent() && !areOAuthCredentialsPresent() && !isManagedCredentialsEnabled()) {
            throw new IllegalStateException("No complete Jira credentials saved — configure Basic "
                    + "(Jira Site URL + Account Email + API Token), your own OAuth app "
                    + "(OAuth Client ID + OAuth Client Secret), or enable Krista Managed first.");
        }
        try {
            SampleJiraextensionService service = new SampleJiraextensionService(
                    requestContext, sessionManager, invoker, authorizationContext, this);
            service.setCalledFromSetup(true);
            new JiraConnectionVerifier(new JiraClient()).verify(this, service);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
