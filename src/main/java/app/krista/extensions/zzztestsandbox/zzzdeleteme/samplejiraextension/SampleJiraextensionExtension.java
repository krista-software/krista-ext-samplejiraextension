package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension;

import app.krista.extension.authorization.RequestAuthenticator;
import app.krista.extension.impl.anno.ChangeLog;
import app.krista.extension.impl.anno.Extension;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.InvokerRequest;
import app.krista.extension.impl.anno.Java;
import app.krista.extension.impl.anno.StaticResource;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration.JiraConnectionVerifier;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Map;

/**
 * SampleJiraextension entry point. An auth-only Jira extension: no business catalog requests, just
 * the Setup area's Test Connection / Health Check plus the Authentication + Audit Dashboard tabs
 * the krista-atlassian-sdk ships (Pattern E — never hand-rolled, per the skill's AUTH DECISION
 * table, which overrides Microsoft-/non-Atlassian-pattern conventions for any Atlassian product).
 */
@Field.Text(value = SampleJiraextensionAttributes.HOST_URL, required = false)
@Field.Text(value = SampleJiraextensionAttributes.USER_NAME, required = false)
@Field.Text(value = SampleJiraextensionAttributes.AUTH_TOKEN, isSecured = true, required = false)
@Field.Text(value = SampleJiraextensionAttributes.CLIENT_ID, required = false)
@Field.Text(value = SampleJiraextensionAttributes.CLIENT_SECRET, isSecured = true, required = false)
@Extension(name = "SampleJiraextension", version = "1.0.0", jaxrsId = SampleJiraextensionConstants.JAXRS_ID,
        description = "Sample Jira extension demonstrating Krista-Atlassian authentication — no business catalog requests.")
@StaticResource(path = "docs", file = "docs")
@ChangeLog(file = "docs/pages/ReleaseNotes.md")
@Java(version = Java.Version.JAVA_21)
public final class SampleJiraextensionExtension {

    private final SampleJiraextensionAttributes attributes;
    private final SampleJiraextensionService service;
    private final JiraConnectionVerifier connectivityChecker;
    private final SampleJiraextensionRequestAuthenticator requestAuthenticator;

    @Inject
    public SampleJiraextensionExtension(SampleJiraextensionAttributes attributes,
                                         SampleJiraextensionService service, JiraConnectionVerifier connectivityChecker,
                                         SampleJiraextensionRequestAuthenticator requestAuthenticator) {
        this.attributes = attributes;
        this.service = service;
        this.connectivityChecker = connectivityChecker;
        this.requestAuthenticator = requestAuthenticator;
    }

    /** Setup-tab tabs: Documentation (bundled Docsify site) + the SDK's Authentication/Audit tabs. */
    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> customTabs() {
        return Map.of(
                "Documentation", "static/docs",
                "Authentication", SampleJiraextensionConstants.JAXRS_ID + "/sdk/auth/",
                "Jira Audit", SampleJiraextensionConstants.JAXRS_ID + "/sdk/audit/");
    }

    /** Validate configuration before it is saved. */
    @InvokerRequest(InvokerRequest.Type.VALIDATE_ATTRIBUTES)
    public void validateAttributes(Map<String, Object> connectionAttributes) {
        attributes.setAttributes(connectionAttributes);
        attributes.validateAttributes(connectionAttributes);
    }

    /**
     * Setup-tab "Test Connection" button — checks the already-saved attributes. Distinct from the
     * Authentication tab's own Test Connection, which the SDK's AbstractAtlassianAuthResource
     * handles against the not-yet-saved candidate form data.
     */
    @InvokerRequest(InvokerRequest.Type.TEST_CONNECTION)
    public void testConnection() throws IOException {
        connectivityChecker.verify(attributes, service);
    }

    /** Register the request authenticator for interactive-auth catalog-request authorization. */
    @InvokerRequest(InvokerRequest.Type.AUTHENTICATOR)
    public RequestAuthenticator getRequestAuthenticator() {
        return requestAuthenticator;
    }
}
