package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension;

import app.krista.extension.executor.Invoker;
import app.krista.ksdk.context.AuthorizationContext;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.oauth.AbstractAtlassianOAuthService;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import java.util.List;

/**
 * OAuth lifecycle for SampleJiraextension: ScribeJava service build, CSRF-protected state,
 * refresh-token rotation, and cloudId resolution are all handled by the SDK base class.
 */
@Service
public final class SampleJiraextensionService extends AbstractAtlassianOAuthService {

    public static final List<String> SCOPES = List.of("read:jira-user", "offline_access");

    @Inject
    public SampleJiraextensionService(RequestContext requestContext, SessionManager sessionManager, Invoker invoker,
                                       AuthorizationContext authorizationContext, SampleJiraextensionAttributes attributes) {
        super(requestContext, sessionManager, invoker, authorizationContext, attributes);
    }

    @Override
    protected List<String> getScopes() {
        return SCOPES;
    }

    @Override
    protected String getJaxrsId() {
        return SampleJiraextensionConstants.JAXRS_ID;
    }

    @Override
    protected String getAuthorizationPrompt() {
        return SampleJiraextensionConstants.AUTHORIZATION_PROMPT;
    }
}
