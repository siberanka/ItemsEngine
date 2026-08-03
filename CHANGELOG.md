# Changelog

All notable changes follow [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and this project uses [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-08-03

### Added

- ItemsAdder-compatible `%img_*%` and inline font-image resolution backed by CraftEngine.
- Positive and negative pixel offsets in PlaceholderAPI and ItemsAdder inline syntax.
- `%iaplayerstat_*%` fail-closed PDC reads plus bounded registry, item, image, newline, space, and hand information placeholders under `%itemsadder_*%`.
- PlaceholderAPI-optional integration tests across the Paper/Folia lower and upper runtime matrix.

### Changed

- PlaceholderAPI 2.12.3 is the verified 26.2-compatible baseline for placeholder-enabled installations.
- Font-image components now retain CraftEngine font metadata, dimensions, and raw glyph semantics.

## [1.0.0] - 2026-08-03

### Added

- Initial ItemsAdder-compatible API facade backed by CraftEngine.
- Paper and Folia-aware lifecycle and synchronous event forwarding.
- Reproducible Gradle build, static analysis, API ABI checks, SBOM generation and release automation.
- Checksum-verified Paper/Folia consumer smoke matrix and dependency locking with a clean OSV scan.
