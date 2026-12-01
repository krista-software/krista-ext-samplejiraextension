# Entities

This extension does not define any entities. Both requests it exposes — [Test Connection](pages/TestConnection.md)
and [Health Check](pages/HealthCheck.md) — return scalar status fields only (`Success`/`Message`,
`Is Healthy`/`Heap Used MB`/`Details`), not a Jira domain object, so there is nothing to model as
an `@Entity`.
