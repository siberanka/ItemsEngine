# Architecture

## Data flow

```text
ItemsAdder-dependent plugin
        │  dev.lone.itemsadder.api.*
        ▼
clean-room compatibility facade
        │  validated domain calls
        ▼
CraftEngineBridge
        │  narrow reflection over stable Bukkit API names
        ▼
CraftEngine registries and world services
```

Placeholder flow is parallel: PlaceholderAPI calls one of the persistent internal `img`, `iaplayerstat`, or `itemsadder` expansions; `PlaceholderResolver` performs bounded parsing and reads CraftEngine through the same bridge. Inline `:image:` and `:offset_N:` text passes through `ItemsAdderText`. For third-party plugins that never call the facade, `PacketEventsRuntime` observes outbound raw buffers and `CraftEngineNetworkTextSupport` applies CraftEngine's version-aware component codecs to a fixed packet allowlist. At refresh, CraftEngine's rendered emoji glyphs are matched once against its bounded image/sprite cells; the resulting immutable aliases keep placeholder calls off reflection-heavy scans. Registry/item/image metadata is snapshotted after CraftEngine load events so hot placeholder calls do not rebuild items.

Paper's provider alias handles plugin identity and load ordering. `ItemsEngineProvider` publishes one volatile bridge instance. The public facade contains no CraftEngine implementation objects, preventing foreign classloader types from leaking to consumers.

## Why reflection is bounded

CraftEngine changed `CraftEngineItems.byId(...)` return types while retaining method names. JVM method descriptors contain return types, so directly compiled calls can fail with `NoSuchMethodError` across those versions. The adapter therefore resolves a small allowlist of known public method spellings at runtime and validates every returned Bukkit type.

Reflection is not used to scan arbitrary internals. The packet bridge validates the PacketEvents listener-registration contract and a fixed allowlist of 12 packet IDs. Unknown APIs, methods, packet IDs, invalid namespaced IDs, invalid locations, malformed fields, or unexpected return types produce a rate-limited warning and leave the original packet untouched. Registry snapshots are bounded and immutable.

## Lifecycle

1. Paper loads CraftEngine because it is a hard dependency.
2. ItemsEngine validates configuration and constructs the CraftEngine bridge.
3. Event adapters are registered by runtime class name, allowing optional event types to vary by CraftEngine generation; a PacketEvents listener is registered at `HIGHEST` priority.
4. One global-region delayed task refreshes registries after dependent plugins have enabled.
5. If PlaceholderAPI is present, three internal expansions register and refresh immutable metadata snapshots.
6. ItemsAdder first-load/load-data events are emitted. CraftEngine reloads refresh registry and placeholder snapshots, then emit load-data again.
7. Disable unregisters the packet listener, terminates only an owned built-in PacketEvents instance, unregisters expansions, and clears the provider reference.

## Invariants

- Unknown IDs never produce vanilla fallback items.
- Exact namespaced IDs and unique bare IDs resolve to one canonical CraftEngine identity; ambiguous bare IDs fail closed.
- Each item build returns independent mutable state.
- No mutable CraftEngine object is stored in a public registry collection.
- Cancellation is copied into a translated event before dispatch and propagated back monotonically; an already-cancelled source event cannot be reopened.
- Unsupported features do not mutate the world.
- World access is performed on the caller's owning thread; no cross-region scheduling is hidden inside the API.
- Unknown or ambiguous image names remain unresolved; offset input/output and registry list sizes are bounded.
- Emoji aliases always point to an already loaded CraftEngine image cell; no glyph or codepoint is invented.
- Player placeholders access inventory/PDC only for an online player owned by the current Paper/Folia region.
- Anti-xray-style block detection is a read-through to CraftEngine's already-placed block state; no parallel block index or stale cache is maintained.
- Packet text parsing is capped at 32,768 characters and 256 replacements; unknown/ambiguous colon tokens and foreign angle tags remain literal.
- Only passive formatting tags are eligible for whole-component MiniMessage parsing. Interactive click/hover/insertion, selector, and NBT tags are never enabled by the compatibility layer.

## Release gates

The release workflow requires compilation, Checkstyle, JUnit, a complete reference-JAR class/method ASM ABI comparison, reproducible JAR settings, CycloneDX SBOM generation, eight Paper/Folia startup jobs (built-in and external PacketEvents), and the external consumer probe. The probe verifies unchanged short `%img_NAME%`/`:NAME:` syntax, emoji aliases and their direct sprite cells, pixel offsets, provider identity, exact system-chat output (image + negative shift + `<!i>` + IA rainbow effect), successful rewrites across all 12 verified packet surfaces, and a region-owned CraftEngine placed-block round trip through the ItemsAdder API. CodeQL runs independently on pushes, pull requests, and a schedule. Byte-for-byte reproducibility is also checked before a release candidate is tagged.
