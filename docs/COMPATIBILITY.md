# Compatibility contract

Last verified: 2026-08-08 (Europe/Istanbul)

ItemsEngine targets ItemsAdder API `4.0.18-beta-10` at the binary boundary and compiles against Paper API `1.21.11-R0.1-SNAPSHOT` with Java 21 bytecode. The same artifact is tested on Java 21 and Java 25.

## Feature matrix

| Surface | State | Contract |
|---|---|---|
| Provider identity | Supported | `provides: [ItemsAdder]`; dependent plugins and `getPlugin("ItemsAdder")` resolve to ItemsEngine |
| Item registry/build/identify | Supported | CraftEngine IDs and cloned Bukkit `ItemStack` values; exact or unique bare IDs resolve, ambiguous/unknown IDs return `null` |
| Block registry/data/place/remove | Supported | Delegated to CraftEngine with exact or unique bare IDs; calls must obey the owning Paper/Folia region thread |
| Block loot | Partial | No speculative CraftEngine loot execution; optional self item only where safe |
| Furniture registry/place/remove/identify | Supported | Delegated to CraftEngine Bukkit furniture APIs |
| Font images and emoji aliases | Supported | CraftEngine image glyph text/components plus `emoji:` IDs mapped back to their authoritative image/sprite cell |
| `%img_*%` placeholders | Supported | Namespaced/unique short image or emoji IDs, bounded direct sprite cells, and `offset_-8192..8192`; exact PlaceholderAPI and inline ItemsAdder spellings |
| Packet-wide inline text | Supported | `:image:`, `:offset_N:`, `<image:...>`, `<shift:N>`, passive `<!i>`/`<i>` formatting, and documented IA text effects in 12 PacketEvents-backed chat, actionbar, title, bossbar, GUI, TAB, score/objective, and team surfaces |
| `%itemsadder_*%` information | Supported | Bounded immutable registry/item/image snapshots, newline/space, and region-owned hand reads |
| `%iaplayerstat_*%` | Partial | Reads existing numeric `itemsadder:<stat>` or `itemsengine:iaplayerstat_<stat>` player PDC data; CraftEngine has no authoritative ItemsAdder stat store |
| Load/reload events | Supported | First-load and load-data events follow CraftEngine readiness/reload |
| Block events | Supported | Place, break, and interact; cancellation propagates back |
| Anti-xray/anti-cheat public hook | Supported | Provider identity, load events, `byAlreadyPlaced`, legacy custom-block predicate, item identification, and block events; tested with a real CraftEngine placed-block round trip |
| Furniture events | Supported | Attempt-place, placed, break, and interact; cancellation propagates back |
| HUD mutable state | ABI only | Local compatibility state; it does not render an ItemsAdder HUD |
| Recipes, liquids, resource-pack hosting | Unsupported | Fail closed; CraftEngine remains authoritative |
| Custom mobs/entities/emotes | ABI only | CraftEngine 26.7.4 has no equivalent registry; no entities are fabricated |
| Scripting internals | ABI + safe subset | All reference methods link; item/entity PDC and basic caller-thread helpers work, unsafe scripted scheduling/effects fail closed |

“ABI only” means the published class/method can be linked by a consumer, but the operation returns a documented neutral result. It does not mean feature parity.

## Version policy

- Minecraft: intended range `1.21.x` through `26.x`.
- Paper/Folia: no Bukkit scheduler calls are used for delayed startup; global-region scheduling is used.
- CraftEngine: 26.7.4 is runtime verified. Reflection spellings cover known API transitions from the late `0.0.x` line (`buildItemStack`, key-based lookup) through the `26.x` line (`buildBukkitItem`, string lookup). Older versions are best effort until present in the CI runtime matrix.
- ItemsAdder: every class and every public/protected method in `beer.devs:itemsadder-api:4.0.18-beta-10` is ASM-compared during every build. Binary compatibility does not imply behavioral parity; neutral stubs remain explicit for features CraftEngine cannot represent.
- PlaceholderAPI: optional. 2.12.3 is the tested baseline because it fixes Paper 26.2 version parsing; no eCloud expansion is required.
- PacketEvents: a compatible installed 2.x plugin is preferred. If absent, the relocated built-in 2.13.0 API is loaded during `onLoad`, initialized during `onEnable`, and terminated on disable. An incompatible installed API fails closed without starting a second injector. External 2.13.0 is runtime-tested on every matrix cell; external 2.12.2 is additionally verified on Paper 1.21.11.
- Packet text: does not require CraftEngine's `network.intercept-packets` switches. The fixed allowlist covers 12 outbound packet types and uses CraftEngine's version-aware component codecs; unknown future packets remain untouched.
- Lands theme tags: `<t:decoration>...</t>` and related `<t:...>` forms belong to Lands, not ItemsAdder. They remain under the Lands/scoreboard formatter's ownership.
- RayTraceAntiXray: the inspected public upstream and PacketEvents fork do not call ItemsAdder. ItemsEngine supports consumers that use ItemsAdder's public block/item API, but cannot guarantee unpublished proprietary reflection or NMS hooks.

## Threading contract

ItemsEngine never moves a caller's block/entity operation to another region. Calls that read or mutate a location must already run on that location's owning thread, exactly as required by Paper/Folia. Registry and placeholder metadata snapshots are immutable and safe to read concurrently. Network text processing uses method-local state on PacketEvents' Netty thread and never reads Bukkit world/entity state. Player placeholders read inventory/PDC data only when the current Folia region owns that online player. Item results are cloned so consumers never share mutable authoritative state.

## Explicit non-goals

- Running ItemsAdder and ItemsEngine together.
- Pretending unsupported data exists.
- Reproducing ItemsAdder's proprietary internals or resource-pack pipeline.
- Guaranteeing compatibility with plugins that reflect into non-public ItemsAdder implementation classes.
