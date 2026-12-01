package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension;

import app.krista.ksdk.context.AuthorizationContext;
import app.krista.sdk.atlassian.authn.AbstractAtlassianRequestAuthenticator;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;

/**
 * Unlike the Microsoft-auth-SDK pattern, the Atlassian base class's constructor takes only
 * AuthorizationContext (a bindable HK2 type), so this can be a normal @Service/@Inject class — no
 * "build with new" workaround is needed here (adding-krista-atlassian-tabs skill, Trap 3b).
 */
@Service
public final class SampleJiraextensionRequestAuthenticator extends AbstractAtlassianRequestAuthenticator {

    private final SampleJiraextensionService service;

    @Inject
    public SampleJiraextensionRequestAuthenticator(SampleJiraextensionService service, AuthorizationContext authorizationContext) {
        super(authorizationContext);
        this.service = service;
    }

    @Override
    protected String buildAuthorizationUrl(String accountId) {
        return service.buildSecuredAuthorizationUrl(accountId);
    }
}
