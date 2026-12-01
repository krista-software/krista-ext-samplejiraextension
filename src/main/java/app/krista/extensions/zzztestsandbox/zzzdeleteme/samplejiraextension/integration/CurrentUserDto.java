package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension.integration;

/**
 * Plain projection of Jira Cloud's GET /rest/api/3/myself response — only the fields this
 * extension's connectivity check actually reads. Field names match the JSON verbatim so Gson can
 * populate them by reflection with no annotations.
 */
public final class CurrentUserDto {
    public String accountId;
    public String displayName;
    public String emailAddress;
    public boolean active;
}
