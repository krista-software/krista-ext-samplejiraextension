# Release Notes

- **Krista Service APIs Java** : 1.0.126

## Version 1.0.0

Initial release — authentication-only Jira extension.

### New Features
* Authentication tab (`krista-atlassian-sdk`) supporting Basic (API token), Your Own Credentials
  (OAuth 2.0 3-legged), and Service Account (OAuth 2.0 2-legged / client credentials).
* Jira Audit dashboard tab recording connection and Test Connection / Health Check activity.
* Setup area with **Test Connection** and **Health Check** requests.

### Resolved Bugs
Not Available.

### Dependency Updates
Not Available.

### Known Issues
Not Available.

### Limitations and Caveats
* No Jira business catalog requests are implemented (no issue, project, or user operations) — this
  release is authentication-only, by design.
* Krista Managed (Quick Setup) credentials are not provisioned for this deployment; use Basic,
  Your Own Credentials, or Service Account instead.
