# Contributing

Thank you for improving ItemsEngine. Open an issue before a broad compatibility change so the public ItemsAdder surface and authoritative CraftEngine mapping can be agreed first.

## Development requirements

- JDK 21
- Git
- A network connection to Maven Central, PaperMC, Mojang, and the Gradle Plugin Portal

Run the complete local gate before submitting:

```bash
./gradlew clean build cyclonedxBom integrationProbeJar
```

Runtime changes must also pass `scripts/smoke-test.sh` on the affected Paper/Folia bounds. Pull requests should include a minimal test, update the compatibility matrix, and preserve fail-closed behavior. Public API additions require an ABI fixture update.

Use Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `ci:`, `chore:`). Keep commits focused. Do not copy ItemsAdder implementation code or depend on its non-public internals; API declarations must be independently implemented from public signatures and documentation.

By participating, you agree to the [Code of Conduct](CODE_OF_CONDUCT.md) and license your contribution under the repository's GPL-3.0 license.
