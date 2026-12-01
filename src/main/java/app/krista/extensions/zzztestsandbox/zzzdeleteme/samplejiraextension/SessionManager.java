package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension;

import app.krista.extensions.util.KeyValueStore;
import app.krista.sdk.atlassian.oauth.KeyValueRefreshTokenStore;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;

/**
 * Single KeyValueStore-backed refresh-token store, shared by the OAuth service, the auth-UI
 * resource, and the OAuth callback resource.
 */
@Service
public final class SessionManager extends KeyValueRefreshTokenStore {

    @Inject
    public SessionManager(KeyValueStore keyValueStore) {
        super(keyValueStore);
    }
}
