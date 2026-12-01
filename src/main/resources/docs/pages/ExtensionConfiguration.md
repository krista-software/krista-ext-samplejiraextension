# Configuration

The extension is configured through the **Setup** tab in Krista. Configuration is stored
per-invoker — each invoker keeps its own independent connection.

## Setup tab fields

| Field | Required | Default | Description |
|-------|----------|---------|-------------|
| Jira Site URL | No | -- | Your Jira Cloud site, e.g. `https://your-domain.atlassian.net`. Required for Basic auth; not used for OAuth. |
| Account Email | No | -- | The Atlassian account email to pair with the API Token for Basic auth. |
| API Token | No | -- | An Atlassian API token (secured). Used with Account Email for Basic auth. |
| OAuth Client ID | No | -- | Your own Atlassian Developer Console app's Client ID, for "Your Own Credentials" OAuth. |
| OAuth Client Secret | No | -- | Your own Atlassian Developer Console app's Client Secret (secured). |

None of these five fields is individually required — fill in **either** the Basic pair (Account
Email + API Token, plus Jira Site URL) **or** the OAuth pair (OAuth Client ID + OAuth Client
Secret), depending on which authentication mode you use. See [Authentication](pages/Authentication.md)
for the full set of options, including the 2-legged service-account mode and Krista Managed
(Quick Setup), both of which are configured from the **Authentication** tab rather than here.

## Notes

- The **Credentials Mode** and **Service Account** toggles, and the OAuth sign-in flow itself, live
  on the **Authentication** tab, not the Setup tab — see [Authentication](pages/Authentication.md).
- After saving the Setup tab, run **Test Connection** (Setup area, or the Setup tab's own
  Test Connection button) to confirm the saved credentials work.
