# Huzma

Huzma is an open-source ecosystem of **Spring Boot starters and Java SDKs** for Saudi and regional developer platforms.

The goal is to make integrations feel native to Spring Boot — typed clients, auto-configuration, sensible defaults, and great documentation — instead of hand-wiring HTTP clients, callbacks, retries, authentication, and DTOs.


## Modules

| Module | Description |
| --- | --- |
| [`huzma-bom`](huzma-bom) | Bill of Materials — import to align versions of all Huzma artifacts. |
| [`huzma-commons`](huzma-commons) | Shared utilities and HTTP abstractions reused across providers. |
| [`huzma-sndr`](integrations/huzma-sndr) | SNDR transactional email starter |


## Conventions

- **Java:** 21 · **Spring Boot:** 3.x · **Build:** Maven (multi-module)
- **Group ID:** `io.github.khalidalnowaiser.huzma`
- **Base package:** `com.huzma.<provider>`
- **Config prefix:** `huzma.<provider>`
- **Module layout per provider:** `*-core`, `*-spring-boot-autoconfigure`, `*-spring-boot-starter`, `*-example`

## Building

This repo ships the Maven Wrapper, so no global Maven install is required:

```bash
./mvnw clean verify
```

Run the SNDR example app:

```bash
SNDR_API_KEY=your-key ./mvnw -pl integrations/huzma-sndr/sndr-example spring-boot:run
```

## Contributing

See [`docs/`](docs) for architecture and contribution notes. Keep changes small, boring, well-tested, and Spring-native.

## License

Released under the [MIT License](LICENSE).
