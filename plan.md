# Implementation Plan — SampleJiraextension

## Extension summary

| | |
|---|---|
| Title | SampleJiraextension |
| Module name | `samplejiraextension` |
| Version | 1.0.0 |
| Package | `app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension` |
| Ecosystem | ZZZ Test Sandbox |
| Domain | ZZZ Delete Me |
| Provider | Atlassian Jira (Jira Cloud REST API v3) |

This is an **authentication-only** Jira extension. It proves that Krista can connect to a Jira Cloud
site and verifies the connection via the standard Setup-tab checks — it ships **no business catalog
requests** (no issue/project/user operations) and **no entities**, per the explicit requirement.

## Authentication

**Pattern E — `krista-atlassian-sdk`** (not hand-rolled A/B/C).

Jira is an Atlassian product. The Krista skill set's AUTH DECISION table makes this
**non-negotiable, the same way Pattern D is non-negotiable for Microsoft products**: *"Product rows
(D, E) OVERRIDE the mechanism rows (A/B/C) — and override the wizard's auth-type answer... Do NOT
hand-roll Pattern A/B/C even if the user selected 'API token', 'server-to-server', and/or 'OAuth 2.0'
on that screen."* Hand-rolling auth here is called out in the skill set as the exact mistake that
ships a Jira extension with no Authentication/Audit tab.

> **Note on the `authPattern` contract field:** this plan sets it to `"E"`, which is outside the
> `"A"|"B"|"C"|"D"|"NONE"` literal set documented for `implementation-plan.json`. That enum appears to
> predate the Atlassian-SDK pattern (the same gap exists in `api-model.json`'s schema, which also only
> lists A–D). `E` is used anyway because it is what the ground-truth skill files
> (`krista-extension-builder/SKILL.md`, `authentication-patterns.md`, `adding-krista-atlassian-tabs`)
> require for any Atlassian product — flagging this explicitly rather than silently misreporting the
> pattern as A/B/C/D.

The wizard's confirmed `authentication` answer was `api-key,oauth2-client-credentials,oauth2-interactive`.
Per the skill, this is treated as **informational only** for an Atlassian product — but it's worth
noting the three selections map one-to-one onto the three modes `krista-atlassian-sdk` already bundles
into one Authentication tab, so nothing the user asked for is lost:

| Wizard selection | Delivered by Pattern E as |
|---|---|
| `api-key` | HTTP Basic (Jira account email + API token) |
| `oauth2-client-credentials` | OAuth 2.0 2-legged (service-account / client-credentials) |
| `oauth2-interactive` | OAuth 2.0 3-legged (interactive sign-in, refresh-token-backed) |

The extension will subclass the SDK's six extension points (`BaseAtlassianAttributes`,
`AbstractAtlassianOAuthService`, `AbstractAtlassianRequestAuthenticator`, `KeyValueRefreshTokenStore`,
`AbstractAtlassianAuthResource`, `AbstractAuditResource`), add the required root `/callback` resource
for own-credentials OAuth, and ship the **Authentication** and **Jira Audit** custom tabs — per
`adding-krista-atlassian-tabs/SKILL.md`. No credential fields, token manager, or OAuth flow will be
hand-rolled.

## Areas and catalog requests

### Setup

| Request | Type | Inputs | Output | External endpoint | Reused / New |
|---|---|---|---|---|---|
| Test Connection | QUERY_SYSTEM | — | Success (Boolean), Message (Text) — scalar, no entity | `GET /rest/api/3/myself` (Basic/2LO) or `GET https://api.atlassian.com/ex/jira/{cloudId}/rest/api/3/myself` (OAuth 3LO) | New |
| Health Check | CHANGE_SYSTEM | — | Is Healthy (Boolean), Heap Used MB (Number), Details (Text) — scalar, no entity | none — local JVM heap/memory check only | New |

These are the two standard Setup-tab requests every Krista extension carries (framework-mandatory, not
business operations) — they exist solely to let an operator confirm the saved Jira credentials work.
Both are `tool = true` per the standard `SetupArea` template, so they are also agent-callable.

No other Area, request, or entity is in scope — per the requirement, no issue/project/user/board
operations are implemented.

## Entities

None. Test Connection and Health Check return scalar status fields only; there is no Jira domain
object (Issue, Project, User, …) being modeled or returned.

## Capabilities

| Capability | Enabled | Notes |
|---|---|---|
| Entity search | No | No entities exist to search |
| Webhooks / WAIT_FOR_EVENT | No | Not in scope |
| MCP (`tool = true`) | Yes | Inherited from the standard SetupArea template on Test Connection / Health Check only |
| Solutions tab | No | Requires existing business catalog requests to generate conversations from; none exist here |
| File handling | No | No upload/download operations |

## Domain reuse

`domain-catalog.json` reported **`found: false`** — "ZZZ Test Sandbox" / "ZZZ Delete Me" is a brand-new
ecosystem/domain with nothing published in it yet. There is nothing to reuse, so no
`domain-reuse-review` clarification was needed and both Setup requests are built fresh ("new").
Per the skill's generalization rule, their shape already matches the vendor-agnostic style used by
every other extension's Setup area (plain "Test Connection" / "Health Check", not
"Jira Test Connection"), so a future extension landing in this same domain can reuse them unchanged.

## Placeholder IDs — must replace before deploy

"ZZZ Test Sandbox" / "ZZZ Delete Me" are not yet registered in Krista Studio (consistent with
`domain-catalog.json`'s `found: false`), so the following are **minted placeholders**, flagged per
`krista-extension-builder/references/placeholders.md` — they compile fine but **will not bind** to the
real platform catalog until swapped for the registered values:

| Placeholder | Value (placeholder) |
|---|---|
| `ecosystemId` | `catEntryEcosystem_7f3a9c2e-5b1d-4e6f-8a2c-1d9e4f6b8a3c` |
| `domainId` | `catEntryDomain_2b6e8f1a-4c3d-4a7b-9e5f-6a8c1d3e5f7b` |
| `ecosystemVersion` | `d4e5f6a7-b8c9-4a1b-9d2e-3f4a5b6c7d8e` |

Replace all three with the real registered values (or copy them from a sibling extension already
living in "ZZZ Test Sandbox" / "ZZZ Delete Me", if one is registered by the time this ships) before
binding/deploying this extension in Krista.
