package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension;

import app.krista.sdk.atlassian.config.AtlassianProduct;
import app.krista.sdk.atlassian.registry.annotations.AtlassianExtension;
import app.krista.sdk.atlassian.registry.annotations.OAuthScope;

/**
 * Registry metadata for the krista-atlassian-sdk: announces this extension's product, jaxrsId,
 * display name, and the OAuth scopes it needs. The declared scopes here MUST mirror
 * {@link SampleJiraextensionService#SCOPES} exactly (Trap 2 / Trap 3).
 */
@AtlassianExtension(extensionType = SampleJiraextensionConstants.EXTENSION_TYPE,
        product = AtlassianProduct.JIRA,
        jaxrsId = SampleJiraextensionConstants.JAXRS_ID,
        displayName = "SampleJiraextension")
@OAuthScope(value = "read:jira-user",
        description = "Read the authenticated user's Jira profile, used to verify the connection",
        catalogRequests = {"Test Connection"})
@OAuthScope(value = "offline_access",
        description = "Refresh the access token so the connection stays signed in",
        catalogRequests = {"Test Connection"})
public final class SampleJiraextensionExtensionConfig {
    private SampleJiraextensionExtensionConfig() {
    }
}
