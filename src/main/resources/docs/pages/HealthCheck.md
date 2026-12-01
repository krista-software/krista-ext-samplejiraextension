# Health Check

## Overview
Reports the extension's own JVM health (heap usage) — a lightweight liveness check independent of
Jira connectivity. This is callable by Krista's AI agent (Ask Agent / MCP).

## Request Details
- **Area**: Setup
- **Type**: CHANGE_SYSTEM
- **External API**: none — this is a local JVM check only, it does not call Jira.
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
This request takes no inputs.

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Is Healthy | Boolean | `true` if the health check completed without error. |
| Heap Used MB | Number | Current JVM heap usage, in megabytes. |
| Details | Text | `"OK"` on success, or the error message on failure. |

## Example
**Input**: (none)
**Output**: `Is Healthy=true`, `Heap Used MB=128`, `Details="OK"`

## Error Handling
- This request does not call Jira, so it cannot fail due to credentials or connectivity — only an
  unexpected JVM error would report `Is Healthy=false`.
