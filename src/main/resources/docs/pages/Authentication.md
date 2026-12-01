# Authentication

SampleJiraextension authenticates with **`krista-atlassian-sdk`**, which bundles three
interchangeable ways to connect to Jira Cloud into one **Authentication** tab, plus a companion
**Jira Audit** dashboard tab. Pick whichever mode matches how your organization manages Jira
access — all three call the same Jira REST API v3 underneath.

## Modes

| Mode | What it needs | When to use it |
|---|---|---|
| **Basic** (API token) | Account Email + an Atlassian API Token | Simplest option — a single Jira user's own credentials. |
| **Your Own Credentials** (OAuth 2.0, 3-legged) | An Atlassian Developer Console app's Client ID + Client Secret, then an interactive sign-in | A named user signs in once; the extension keeps a refresh token. |
| **Service Account** (OAuth 2.0, 2-legged / client credentials) | The same Client ID + Client Secret, with "Service Account" enabled | Server-to-server access with no interactive sign-in. |
| **Krista Managed** (Quick Setup) | Nothing from you — only available if Krista Ops has provisioned a shared Atlassian app for this deployment | Lowest-friction option when available; otherwise this option is hidden and you should use "Your Own Credentials" instead. |

## Obtaining credentials

### Basic (API token)
1. In Atlassian, go to **Account Settings → Security → Create and manage API tokens** and create a token.
2. Open the extension's **Authentication** tab in Krista, choose **Basic**, and enter your Jira
   account email and the token (or fill the **Account Email** / **API Token** Setup-tab fields directly).
3. Enter your Jira site URL (e.g. `https://your-domain.atlassian.net`).

### Your Own Credentials (OAuth 2.0, 3-legged)
1. Create an OAuth 2.0 (3LO) app at [developer.atlassian.com](https://developer.atlassian.com/console/myapps/).
2. Add the callback URL shown on the extension's **Authentication** tab to the app's
   **Authorization → OAuth 2.0 (3LO) → Callback URL** — copy it from the tab rather than
   constructing it yourself; it is per-invoker.
3. Grant the app the scopes listed below.
4. Enter the Client ID / Client Secret on the **Authentication** tab and complete the sign-in popup.

### Service Account (OAuth 2.0, 2-legged)
1. Use the same Developer Console app as above (or a dedicated one), with client-credentials access enabled.
2. On the **Authentication** tab, enable **Service Account** and enter the Client ID / Client Secret.
   No interactive sign-in is required.

## Required scopes / permissions

| Scope | Why it's needed |
|---|---|
| `read:jira-user` | Reads the authenticated user's Jira profile — this is what **Test Connection** calls (`GET /rest/api/3/myself`) to prove the connection works. |
| `offline_access` | Lets the extension refresh its access token for Your Own Credentials (3-legged) sign-ins, so the connection stays signed in without repeating the popup. |

These two scopes are the only ones requested, because this extension exposes no Jira business
catalog requests — only the Setup area's Test Connection and Health Check.

## Audit Dashboard

The **Jira Audit** tab records Test Connection / Health Check activity (triggered, success,
failure) and sign-in events, so you can see connection health history without checking logs.

## Verifying

Run **Test Connection** — either the Setup area's catalog request or the Setup tab's own
button. A successful result confirms the credentials and connectivity; a failure returns an
actionable message (e.g. missing/expired credentials, a `401` from Jira).
