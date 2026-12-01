# Supported Requests

SampleJiraextension exposes **2 catalog requests** across **1 area**. Each links to its detailed page.

## Setup
| Request | Type | Description |
|---|---|---|
| [Test Connection](pages/TestConnection.md) | QUERY_SYSTEM | Validates the saved credentials can reach Jira Cloud. |
| [Health Check](pages/HealthCheck.md) | CHANGE_SYSTEM | Reports the extension's own JVM health. |

No other requests are implemented — this extension is authentication-only and exposes no Jira
business operations (issues, projects, users, etc.).
