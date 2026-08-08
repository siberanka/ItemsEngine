# Changelog

All notable changes follow [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and this project uses [Semantic Versioning](https://semver.org/).

## [1.5.0] - 2026-08-08

### Added

- PacketEvents 2.13.0 as an isolated built-in packet provider when no server PacketEvents plugin is installed.
- Reflective use of a server-installed PacketEvents 2.x API, with fail-closed validation and no second injector when an incompatible external provider is detected.
- Eight-cell Paper/Folia smoke coverage for both built-in and external PacketEvents providers on Minecraft 1.21.11 and 26.2.
- Release-JAR checks for relocated PacketEvents packages, absent bundled Netty classes, preserved external lookup names, and embedded license notices.

### Changed

- Outbound text rewriting now listens to PacketEvents send events instead of replacing CraftEngine's private listener holders.
- `/itemsengine status` reports the selected packet provider and whether it is active.
- The project license is now GPL-3.0 to satisfy the bundled PacketEvents license.
- Gradle was updated to 9.6.1 and Shadow to 9.6.1 for the isolated runtime artifact.

## [1.4.0] - 2026-08-08

### Added

- Packet-wide ItemsAdder inline text compatibility for CraftEngine-intercepted system/player chat, actionbar, title/subtitle, bossbar, GUI title, TAB header/footer and player display names, score/objective, and team prefix/suffix surfaces.
- Safe rendering for the documented ItemsAdder `<noshadow ...>`, `<r ...>`, `<w ...>`, `<j ...>`, `<rw ...>`, `<rj ...>`, and `<b ...>` shader-effect forms.
- Passive MiniMessage decoration handling for pure text components, including the common `<!i>`/`<i>` forms, without enabling click, hover, insertion, selector, or NBT tags.
- Real CraftEngine packet rewrites for all 12 supported text surfaces in the Paper/Folia integration probe.

### Changed

- Inline image and offset tokens are normalized to CraftEngine's authoritative `<image:...>` and bounded `<shift:...>` packet tags before CraftEngine performs its version-specific encoding.
- `/itemsengine status` now reports the number of installed inline packet surfaces.

## [1.3.0] - 2026-08-04

### Added

- CraftEngine `emoji:` IDs are exposed as ItemsAdder font images, including exact and unique bare `%img_*%` and inline `:name:` forms.
- Direct CraftEngine sprite cells can be addressed as `%img_namespace:sheet:row:column%` or `:namespace:sheet:row:column:` without expanding the registry.
- Bounded parser tests cover valid, malformed, negative, oversized, and over-segmented sprite references.

### Changed

- Runtime placeholder coverage now proves that the emoji alias, namespaced/bare ItemsAdder placeholder, direct sprite cell, and both inline forms resolve to the same CraftEngine asset on all four Paper/Folia cells.
- The font-image registry now includes both CraftEngine images and emoji aliases; current default-pack runtime count changes from 55 to 71.

## [1.2.0] - 2026-08-04

### Added

- Runtime consumer coverage for the ItemsAdder custom-block lookup contract used by anti-cheat and anti-xray integrations.
- Exact same-asset checks for `%img_NAME%`, `:NAME:`, and the documented `%img_offset_-500%` scoreboard form.

### Changed

- Item, block, and furniture entry points now accept either an exact `namespace:id` or a unique bare ID, matching documented ItemsAdder usage while failing closed on ambiguity.
- The Paper/Folia runtime matrix now places a real CraftEngine custom block, identifies it through `CustomBlock.byAlreadyPlaced` and `ItemsAdder.isCustomBlock`, removes it, and restores the original test block.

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
