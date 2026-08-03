# Compatibility contract

Last verified: 2026-08-03 (Europe/Istanbul)

ItemsEngine targets ItemsAdder API `4.0.18-beta-10` at the binary boundary and compiles against Paper API `1.21.11-R0.1-SNAPSHOT` with Java 21 bytecode. The same artifact is tested on Java 21 and Java 25.

## Feature matrix

| Surface | State | Contract |
|---|---|---|
| Provider identity | Supported | `provides: [ItemsAdder]`; dependent plugins and `getPlugin("ItemsAdder")` resolve to ItemsEngine |
| Item registry/build/identify | Supported | CraftEngine IDs and cloned Bukkit `ItemStack` values; unknown IDs return `null` |
| Block registry/data/place/remove | Supported | Delegated to CraftEngine; calls must obey the owning Paper/Folia region thread |
| Block loot | Partial | No speculative CraftEngine loot execution; optional self item only where safe |
| Furniture registry/place/remove/identify | Supported | Delegated to CraftEngine Bukkit furniture APIs |
| Font images | Supported | CraftEngine image glyph text and Adventure components |
| Load/reload events | Supported | First-load and load-data events follow CraftEngine readiness/reload |
| Block events | Supported | Place, break, and interact; cancellation propagates back |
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

## Threading contract

ItemsEngine never moves a caller's block/entity operation to another region. Calls that read or mutate a location must already run on that location's owning thread, exactly as required by Paper/Folia. Registry snapshots are immutable and safe to read concurrently. Item results are cloned so consumers never share mutable authoritative state.

## Explicit non-goals

- Running ItemsAdder and ItemsEngine together.
- Pretending unsupported data exists.
- Reproducing ItemsAdder's proprietary internals or resource-pack pipeline.
- Guaranteeing compatibility with plugins that reflect into non-public ItemsAdder implementation classes.
