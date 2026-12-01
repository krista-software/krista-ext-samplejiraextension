package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionService;
import app.krista.sdk.atlassian.oauth.AtlassianTokenSource;
import app.krista.sdk.atlassian.oauth.ClientCredentialsTokenProvider;
import okhttp3.Credentials;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import java.io.IOException;

/**
 * Resolves which of the three Atlassian auth modes is active (Basic / 2LO service-account / 3LO)
 * and builds the base URL + Authorization header for it (adding-krista-atlassian-tabs skill,
 * Trap 8), then delegates the actual HTTP call to the framework-free {@link JiraClient}. Shared by
 * both Test-Connection surfaces: the Setup-tab's own TEST_CONNECTION hook and the Setup area's
 * "Test Connection" catalog request.
 */
@Service
public class JiraConnectionVerifier {

    private final JiraClient client;

    @Inject
    public JiraConnectionVerifier(JiraClient client) {
        this.client = client;
    }

    public CurrentUserDto verify(SampleJiraextensionAttributes attributes, SampleJiraextensionService service) throws IOException {
        if (!attributes.areBasicCredentialsPresent()
                && !attributes.areOAuthCredentialsPresent()
                && !attributes.isManagedCredentialsEnabled()) {
            throw new IllegalStateException("No complete Jira credentials saved — configure Basic "
                    + "(Jira Site URL + Account Email + API Token), your own OAuth app "
                    + "(OAuth Client ID + OAuth Client Secret), or enable Krista Managed before "
                    + "testing the connection.");
        }

        String baseUrl;
        String authHeader;
        if (attributes.areBasicCredentialsPresent()) {
            baseUrl = attributes.getHostUrl() + "/rest/api/3";
            authHeader = Credentials.basic(attributes.getUserName(), attributes.getAuthToken());
        } else {
            service.setCalledFromSetup(true);
            AtlassianTokenSource tokenSource = attributes.isServiceAccountModeEnabled()
                    ? new ClientCredentialsTokenProvider(attributes)
                    : service;
            baseUrl = "https://api.atlassian.com/ex/jira/" + tokenSource.getAccessibleResources().getId() + "/rest/api/3";
            authHeader = "Bearer " + tokenSource.getToken();
        }
        return client.getCurrentUser(baseUrl, authHeader);
    }
}
