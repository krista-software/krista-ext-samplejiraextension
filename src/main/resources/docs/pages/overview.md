# Overview

SampleJiraextension connects Krista to Atlassian Jira via Jira Cloud's REST API v3. Use it to prove
out and verify a Jira connection from Krista — it does not expose any Jira business operations
(no issue search, no ticket creation, no project lookups).

## Use cases

- **Verify a Jira connection** — confirm saved credentials (Basic, your own OAuth app, or a
  service account) can reach a Jira Cloud site before building workflows against it.
- **Demonstrate the Authentication + Audit Dashboard tabs** — a minimal reference for how a Krista
  Atlassian extension wires up `krista-atlassian-sdk`.

## What you can do

The extension exposes **2 catalog requests** in a single **Setup** area — see
[Supported Requests](pages/supported-requests.md) for the full list, or the sidebar for each
request's detailed page.

## Before you start

1. Obtain credentials — see [Authentication](pages/Authentication.md).
2. Configure the Setup tab — see [Configuration](pages/ExtensionConfiguration.md).
3. Run **Test Connection** (Setup area) to verify connectivity.
