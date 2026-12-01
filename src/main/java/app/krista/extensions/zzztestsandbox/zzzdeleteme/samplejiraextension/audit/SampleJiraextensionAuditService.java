package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.audit;

import app.krista.extensions.util.KeyValueStore;
import app.krista.sdk.atlassian.audit.CatalogAuditExecutor;
import app.krista.sdk.atlassian.audit.KeyValueAuditStore;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

/**
 * Single owner of the one KeyValueAuditStore shared by the auth-UI resource and the audit
 * resource (Trap 5) — constructing a second store in either place would split the audit data.
 */
@Service
public final class SampleJiraextensionAuditService {

    private static final Logger LOG = LoggerFactory.getLogger(SampleJiraextensionAuditService.class);

    private final KeyValueAuditStore auditStore;

    @Inject
    public SampleJiraextensionAuditService(KeyValueStore keyValueStore) {
        this.auditStore = new KeyValueAuditStore(keyValueStore, "jira");
    }

    public KeyValueAuditStore getAuditStore() {
        return auditStore;
    }

    /** Runs a catalog request body, recording CATALOG_REQUEST_SUCCESS/FAILURE around it. */
    public void executeCatalog(String invokerId, String catalogName, CatalogAuditExecutor.CatalogAction action) throws Exception {
        CatalogAuditExecutor.execute(auditStore, invokerId, catalogName, action);
    }

    /** Safe wrapper: audit recording must never throw into catalog execution. */
    public void authFailure(String invokerId, String catalogName, Throwable cause) {
        try {
            auditStore.recordAuthError(invokerId, catalogName, cause);
        } catch (Exception e) {
            LOG.debug("Audit record (authFailure) failed for {}/{}", invokerId, catalogName, e);
        }
    }
}
