# Research log

Research date: 2026-08-08 (Europe/Istanbul). Primary sources were preferred; search results were used only to locate them.

| Topic | Primary source | Finding used by the design |
|---|---|---|
| ItemsAdder API | [LoneDev6/API-ItemsAdder](https://github.com/LoneDev6/API-ItemsAdder), [Maven Central artifact](https://central.sonatype.com/artifact/beer.devs/itemsadder-api/4.0.18-beta-10) | Current reference is `4.0.18-beta-10`; release ABI is compared from bytecode rather than copied implementation code |
| ItemsAdder font placeholders | [Official font-image guide](https://itemsadder.devs.beer/adding-content/font-images/font-images) | Documents `:image:`, `:offset_N:`, `%img_NAME%`, and `%img_offset_N%`; ItemsEngine preserves these spellings |
| ItemsAdder text effects | [Official text-effects guide](https://itemsadder.devs.beer/plugin-usage/plugin-configuration/text-effects-1.17%2B) | Documents seven angle forms and their special HEX shader colors; ItemsEngine emits the same color signals without interpreting nested interactive markup |
| ItemsAdder image command | [Official `/iaimage` guide](https://itemsadder.devs.beer/plugin-usage/commands/iaimage) | `/iaimage` lists available font images; `/img` is not a documented ItemsAdder command and `%img_*%` must be parsed by PlaceholderAPI |
| ItemsAdder block API usage | [Official Java API examples](https://wiki.itemsadder.com/developers/java-api/examples/) | Documents lookup by ID or `namespace:id` and already-placed block recognition through `CustomBlock.byAlreadyPlaced` |
| Public anti-cheat consumer | [Spartan ItemsAdder integration](https://github.com/CheatSolutions/Spartan-AntiCheat/blob/a6dcd8cd17f84067791c900783d93a92318a7e1a/src/main/java/ai/idealistic/spartan/compatibility/manual/abilities/ItemsAdder.java) | Uses `CustomBlock.byAlreadyPlaced`, `CustomStack.byItemStack`, block events, and the public ItemsAdder API rather than private implementation state |
| RayTraceAntiXray | [Upstream](https://github.com/stonar96/RayTraceAntiXray), [PacketEvents fork](https://github.com/Alexteens24/RayTraceAntiXray) | Neither inspected public source tree contains ItemsAdder integration; compatibility claims are therefore limited to public ItemsAdder API consumers |
| ItemsAdder player stats | [Official custom-player-stat guide](https://itemsadder.devs.beer/other/custom-player-stats) | IA stats are an ItemsAdder-owned store; ItemsEngine only returns an actually present compatible PDC value and never invents one |
| CraftEngine API | [Xiao-MoMi/craft-engine](https://github.com/Xiao-MoMi/craft-engine) | Stable Bukkit API lives under `net.momirealms.craftengine.bukkit.api`; old/new item builders and lookup descriptors differ |
| CraftEngine images and emojis | [Image guide](https://xiao-momi.github.io/craft-engine-wiki/configuration/image/), [emoji guide](https://xiao-momi.github.io/craft-engine-wiki/configuration/emoji/) | Images support sprite cells; emojis are named aliases backed by image cells. Current runtime stores the rendered MiniMessage image in `Emoji.emojiImage()`, so aliases are matched to loaded cells during refresh |
| CraftEngine packet text | [Official image compatibility section](https://xiao-momi.github.io/craft-engine-wiki/configuration/image/#packet-interception), [official source](https://github.com/Xiao-MoMi/craft-engine/blob/main/core/src/main/java/net/momirealms/craftengine/core/plugin/network/AbstractNetworkManager.java) | `<image>`, `<shift>`, and related tags are supported by CraftEngine's component context. ItemsEngine normalizes IA syntax and reuses those version-aware component codecs on PacketEvents buffers |
| PacketEvents release | [PacketEvents 2.13.0](https://github.com/retrooper/packetevents/releases/tag/v2.13.0) | Latest stable release on the verification date; explicitly adds Minecraft 26.2 support |
| PacketEvents bundling | [Official bundling guide](https://docs.packetevents.com/setup-when-bundling/a-beginners-guide-to-bundling/), [lifecycle guide](https://docs.packetevents.com/setup-when-bundling/master/) | Requires API/implementation relocation, soft dependencies, `load()` during plugin load, listener registration before `init()`, and `terminate()` on shutdown |
| PacketEvents license | [GPL-3.0 license at v2.13.0](https://github.com/retrooper/packetevents/blob/v2.13.0/LICENSE) | Bundling requires GPL-compatible distribution; ItemsEngine therefore moved from MIT to GPL-3.0 and ships the license plus third-party notice in its JAR |
| Lands theme tags | [Public Lands locale examples](https://github.com/YKDZ/Lands-Simplified-Chinese-Translation) | `<t:decoration>...</t>` is Lands-owned translation/theme markup, not an ItemsAdder placeholder; global rewriting would cross plugin ownership boundaries |
| CraftEngine distribution | [Modrinth 26.7.4](https://modrinth.com/plugin/craftengine/version/26.7.4) | 26.7.4 declares Paper and Folia support across 1.21.x and 26.2 |
| Paper provider alias | [Paper plugin.yml documentation](https://docs.papermc.io/paper/dev/plugin-yml/) | `provides` supplies an alternative dependency/plugin name |
| Paper/Folia threading | [Supporting Paper and Folia](https://docs.papermc.io/paper/dev/folia-support/) | `folia-supported: true` plus region-safe scheduling/ownership is required |
| Runtime Java versions | [Paper getting started](https://docs.papermc.io/paper/getting-started/) | 1.20–1.21.11 use Java 21; 26.1+ uses Java 25 |
| Server artifacts | [Paper downloads service](https://docs.papermc.io/misc/downloads-service/) | CI resolves official channels and verifies supplied SHA-256 before execution |
| SBOM | [CycloneDX Gradle plugin](https://github.com/CycloneDX/cyclonedx-gradle-plugin) | Release produces CycloneDX 1.6 JSON/XML from compile dependencies |
| Dependency advisories | [OSV-Scanner](https://github.com/google/osv-scanner) | Checkstyle was raised to 13.8.0 and vulnerable build-only transitive versions were constrained; v2.4.0 then reported no known issues in the lockfile |
| PlaceholderAPI | [Internal expansion guide](https://wiki.placeholderapi.com/developers/creating-a-placeholderexpansion/), [2.12.3 release](https://github.com/PlaceholderAPI/PlaceholderAPI/releases/tag/2.12.3) | Persistent internal expansions avoid a separate eCloud download; 2.12.3 fixes Paper 26.2 version parsing and is checksum-pinned as `fde03259...a437` in smoke tests |

## Runtime evidence

Clean isolated servers were created from checksum-addressed PaperMC artifacts. CraftEngine 26.7.4 was downloaded from its Modrinth version record and verified against the record's SHA-512. ItemsEngine enabled and read 109 items, 40 blocks, 6 furniture definitions, 55 images, and 16 image-backed emoji aliases (71 ItemsAdder-visible font images) in every tested environment.

| Server | Channel/build | Java | PacketEvents providers | Result |
|---|---|---:|---|---|
| Paper 1.21.11 | stable 132 | Temurin 21.0.11 | built-in 2.13.0 + external 2.13.0 | PASS / PASS |
| Folia 1.21.11 | stable 14 | Temurin 21.0.11 | built-in 2.13.0 + external 2.13.0 | PASS / PASS |
| Paper 26.2 | stable 92 | Temurin 25.0.4 | built-in 2.13.0 + external 2.13.0 | PASS / PASS |
| Folia 26.2 | beta 1 (no stable build existed) | Temurin 25.0.4 | built-in 2.13.0 + external 2.13.0 | PASS / PASS |

An independently packaged test plugin declared `depend: [ItemsAdder]`. In all eight runtime/provider cells it resolved `getPlugin("ItemsAdder")` to ItemsEngine, required the expected `builtin@2.13.0` or `external@2.13.0` provider to be active, observed all four non-empty registries, built a non-air sample item, and emitted `ITEMSENGINE_PROBE_OK`. With PlaceholderAPI 2.12.3 it asserted registration of `img`, `iaplayerstat`, and `itemsadder`, exact glyph equality for the unchanged short `%img_NAME%` form, matching `:NAME:` inline output, positive/negative offsets including the documented `-500` scoreboard shift, registry counts, image Unicode/codepoint metadata, and newline output. It additionally proved that `default:emoji_smiley`, its unique short name, `%img_default:emojis:0:0%`, and both inline forms return the same glyph. Genuine outbound buffers then passed through the PacketEvents-backed transformer for all 12 supported surfaces: system/player chat, actionbar, title/subtitle, bossbar, GUI title, TAB header/footer and player display names, score/objective, and team components. The exact system-chat assertion proves that `<!i>`, an emoji alias, a negative offset, and `<r ...>` render without literal tokens. Finally, the probe placed a real CraftEngine custom block on the location-owning region, recovered the identical ID through `CustomBlock.byAlreadyPlaced` and `ItemsAdder.isCustomBlock`, removed it, and restored the original block data.

The same external-provider probe also passed with the previous PacketEvents 2.12.2 release on Paper 1.21.11. This verifies the reflective 2.x registration path across two stable API generations; it does not imply that 2.12.2 supports Minecraft 26.2.

## Confidence and open edges

- High confidence: provider identity, built-in/external PacketEvents selection, current CraftEngine registries, item build/identity, unchanged image placeholders, public custom-block detection, startup on tested bounds.
- Medium confidence: old CraftEngine `0.0.x` runtime behavior; method variants are deliberately covered but those binaries are not in the current server matrix.
- Explicitly unsupported: proprietary ItemsAdder/RayTraceAntiXray implementation internals, resource-pack hosting, custom entities/mobs, and recipe/liquid systems with no safe CraftEngine equivalent.
