# Huzma — Documentation

Architecture notes, conventions, and contribution guidance for the Huzma ecosystem.

## API references

- [`sndr-api.md`](sndr-api.md) — full SNDR HTTP API reference (endpoints, errors, webhooks).

## Architecture convention

Each provider is a multi-module Maven project:

```text
<provider>-core                          # DTOs, client, exceptions — no Spring Boot
<provider>-spring-boot-autoconfigure     # @ConfigurationProperties, auto-config, conditional beans
<provider>-spring-boot-starter           # dependencies only, no logic
<provider>-example                       # minimal runnable demo app
```

## Conventions

| Concern | Value |
| --- | --- |
| Group ID | `io.github.khalidalnowaiser.huzma` |
| Base package | `com.huzma.<provider>` |
| Config prefix | `huzma.<provider>` |
| Java | 21 |
| Spring Boot | 3.x |

## Contributing

1. Keep changes small and reviewable.
2. Add unit, HTTP-mock, configuration, and failure-path tests with behavior changes.
3. Update the relevant README when a public API changes.
4. Prefer boring, explicit code over clever abstractions.
