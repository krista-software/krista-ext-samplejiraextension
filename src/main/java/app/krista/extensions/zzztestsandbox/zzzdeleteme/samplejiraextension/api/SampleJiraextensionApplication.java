package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.api;

import app.krista.sdk.atlassian.extension.authentication.AtlassianManagedCallbackResource;
import org.jvnet.hk2.annotations.ContractsProvided;
import org.jvnet.hk2.annotations.Service;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.Set;

/**
 * JAX-RS host for the Authentication tab, the Audit Dashboard tab, and the own-credentials OAuth
 * callback. The callback resource is easy to forget here (Trap 0 / Trap 11) — without it,
 * own-credentials OAuth 404s after consent.
 */
@Service
@ApplicationPath("/")
@ContractsProvided(Application.class)
public final class SampleJiraextensionApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                SampleJiraextensionAuthUiResource.class,
                SampleJiraextensionAuditResource.class,
                SampleJiraextensionOAuthCallbackResource.class,
                AtlassianManagedCallbackResource.class);
    }
}
