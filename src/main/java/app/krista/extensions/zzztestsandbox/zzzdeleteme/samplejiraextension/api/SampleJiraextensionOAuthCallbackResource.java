package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.api;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SampleJiraextensionService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.SessionManager;
import app.krista.ksdk.authentication.AuthorizationListener;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.extension.authentication.AbstractAtlassianAuthResource;
import app.krista.sdk.atlassian.oauth.OAuthStateManager;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.oauth.OAuth20Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

/**
 * The SDK's own-credentials redirect_uri is "{jaxrsId}/callback" — NOT "{jaxrsId}/sdk/auth/callback"
 * — so nothing served under /sdk handles it. This root resource is required, or own-credentials
 * OAuth 404s right after the user grants consent (Trap 11).
 */
@Path("/")
public final class SampleJiraextensionOAuthCallbackResource {

    private static final Logger LOG = LoggerFactory.getLogger(SampleJiraextensionOAuthCallbackResource.class);

    private final SessionManager sessionManager;
    private final SampleJiraextensionService jiraService;
    private final SampleJiraextensionAttributes attributes;
    private final RequestContext requestContext;
    private final AuthorizationListener authorizationListener;

    @Inject
    public SampleJiraextensionOAuthCallbackResource(SessionManager sessionManager, SampleJiraextensionService jiraService,
                                                     SampleJiraextensionAttributes attributes, RequestContext requestContext,
                                                     AuthorizationListener authorizationListener) {
        this.sessionManager = sessionManager;
        this.jiraService = jiraService;
        this.attributes = attributes;
        this.requestContext = requestContext;
        this.authorizationListener = authorizationListener;
    }

    @GET
    @Path("/callback")
    @Produces(MediaType.TEXT_HTML)
    public String callback(@QueryParam("code") String code, @QueryParam("state") String state) {
        if (code == null || code.isBlank()) {
            return AbstractAtlassianAuthResource.callbackErrorHtml("No authorization code received.");
        }
        String accountId = (state == null || state.isBlank())
                ? null
                : new OAuthStateManager(sessionManager).validateAndConsume(state);
        if (accountId == null) {
            accountId = state;
        }
        // This endpoint is own-credentials only — force "own" on both the service and attributes so
        // isManagedCredentialsEnabled() can't flip to managed mid-round-trip.
        jiraService.forceCredentialsMode("own");
        attributes.setCredentialsMode("own");
        try {
            OAuth20Service oauth = jiraService.getOauthService();
            OAuth2AccessToken token = oauth.getAccessToken(code);
            String invokerId = requestContext.getInvokerId();
            String appKey = oauth.getApiKey() + "#" + oauth.getApiSecret() + "#" + invokerId;
            sessionManager.store((accountId != null && !accountId.isBlank())
                    ? accountId + "#" + invokerId
                    : appKey, token.getRefreshToken());
            try {
                authorizationListener.authorized();
            } catch (Exception e) {
                LOG.debug("authorizationListener.authorized() failed after token store", e);
            }
            return AbstractAtlassianAuthResource.CALLBACK_SUCCESS_HTML;
        } catch (Exception e) {
            LOG.error("OAuth callback token exchange failed for invoker {}", requestContext.getInvokerId(), e);
            return AbstractAtlassianAuthResource.callbackErrorHtml("Could not complete sign-in: " + e.getMessage());
        }
    }
}
