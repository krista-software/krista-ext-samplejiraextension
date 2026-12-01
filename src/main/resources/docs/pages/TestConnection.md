# Test Connection

## Overview
Validates that the credentials saved on the Setup tab can actually reach your Jira Cloud site —
makes one lightweight authenticated call and reports whether it succeeded. This is callable by
Krista's AI agent (Ask Agent / MCP).

## Request Details
- **Area**: Setup
- **Type**: QUERY_SYSTEM
- **External API**: `GET /rest/api/3/myself` (Basic / Service Account) or `GET https://api.atlassian.com/ex/jira/{cloudId}/rest/api/3/myself` (Your Own Credentials, 3-legged)
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
This request takes no inputs — it uses whichever credentials are currently saved.

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Success | Boolean | `true` if the authenticated call to Jira succeeded. |
| Message | Text | A human-readable confirmation (including the signed-in user's display name) on success, or the error on failure. |

## Example
**Input**: (none)
**Output**: `Success=true`, `Message="Connected to Jira as Ada Lovelace (557058:abc-123)."`

## Error Handling
- **No credentials saved** — `Success=false` with a message pointing at the Setup/Authentication tab.
- **`401 Unauthorized` from Jira** — the saved token/credentials are invalid or expired; `Success=false` with Jira's error detail in `Message`.
- **OAuth sign-in required** — if Your Own Credentials is configured but not yet authorized, Krista prompts for sign-in instead of returning a failure.
