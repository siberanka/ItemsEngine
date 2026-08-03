[![CI](https://github.com/siberanka/ItemsEngine/actions/workflows/ci.yml/badge.svg)](https://github.com/siberanka/ItemsEngine/actions/workflows/ci.yml)
[![CodeQL](https://github.com/siberanka/ItemsEngine/actions/workflows/codeql.yml/badge.svg)](https://github.com/siberanka/ItemsEngine/actions/workflows/codeql.yml)
[![Release](https://img.shields.io/github/v/release/siberanka/ItemsEngine?sort=semver&style=flat-square)](https://github.com/siberanka/ItemsEngine/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg?style=flat-square)](LICENSE)
[![Java 21+](https://img.shields.io/badge/Java-21%2B-orange.svg?style=flat-square)](https://docs.papermc.io/paper/getting-started/)
[![Paper & Folia](https://img.shields.io/badge/Paper%20%7C%20Folia-1.21.x%E2%80%9326.x-2ea44f?style=flat-square)](docs/COMPATIBILITY.md)

# ItemsEngine

**Türkçe**

ItemsEngine, sunucuda ItemsAdder kuruluymuş gibi görünen ve desteklediği ItemsAdder API çağrılarını CraftEngine verilerine yönlendiren açık kaynak bir Paper/Folia uyumluluk köprüsüdür. Plugin adı `ItemsEngine`, ana paket adı `com.siberanka.itemsengine`'dir.

> ItemsEngine, ItemsAdder'ın kendisi değildir; resource-pack üreticisi veya tüm özelliklerinin yeniden uygulaması da değildir. Desteklenmeyen bir çağrıda veri uydurmak yerine güvenli biçimde `null`, `false` veya boş koleksiyon döndürür.

## Ne sağlar?

- Paper'ın `provides: [ItemsAdder]` mekanizmasıyla `depend: [ItemsAdder]` kullanan pluginlerin yüklenmesini ve `getPlugin("ItemsAdder")` çağrısının ItemsEngine'e çözülmesini sağlar.
- CraftEngine item, blok, mobilya ve görsel kayıtlarını ItemsAdder'ın güncel API adlarıyla sunar.
- Item üretme/tanıma, blok yerleştirme/kaldırma, mobilya yerleştirme/kaldırma ve font görseli metin/component erişimini köprüler.
- CraftEngine yeniden yüklemesini ItemsAdder yükleme olaylarına; temel blok ve mobilya olaylarını iptal durumu korunarak ItemsAdder olaylarına çevirir.
- CraftEngine'in eski ve güncel kararlı API şekilleri arasındaki dönüş tipi değişikliklerinden etkilenmemek için dar, doğrulanan bir reflection adaptörü kullanır.
- Güncel ItemsAdder API JAR'ındaki tüm sınıf ve public/protected method descriptor'larını build sırasında bytecode düzeyinde doğrular; davranışsal karşılığı olmayan yüzeyler açıkça tarafsız kalır.

## Kurulum

1. Desteklenen sunucunuza [CraftEngine](https://modrinth.com/plugin/craftengine) kurun.
2. Son sürüm `ItemsEngine-*.jar` dosyasını [Releases](https://github.com/siberanka/ItemsEngine/releases/latest) sayfasından indirip `plugins/` klasörüne koyun.
3. ItemsAdder JAR'ını aynı sunucuya kurmayın; iki sağlayıcının birlikte çalışması desteklenmez.
4. Sunucuyu tamamen yeniden başlatın ve `/itemsengine status` çıktısını kontrol edin.

Paper 1.21.x için Java 21; Paper 26.1 ve sonrası için Java 25 gerekir. `/reload` desteklenmez.

## Doğrulanmış uyumluluk

| Platform | Minecraft | Java | CraftEngine | Sonuç |
|---|---:|---:|---:|---|
| Paper stable | 1.21.11 build 132 | 21 | 26.7.4 | Gerçek sunucu + tüketici probe geçti |
| Folia stable | 1.21.11 build 14 | 21 | 26.7.4 | Gerçek sunucu + registry açılışı geçti |
| Paper stable | 26.2 build 92 | 25 | 26.7.4 | Gerçek sunucu + registry açılışı geçti |
| Folia beta | 26.2 build 1 | 25 | 26.7.4 | Gerçek sunucu + tüketici probe geçti |

Kaynak kod Java 21 bytecode üretir. Böylece 1.21.x alt sınırı korunurken Java 25 üzerinde çalışan 26.x sunucularında da aynı JAR kullanılabilir. Ayrıntılı ve dürüst özellik matrisi için [Uyumluluk belgesine](docs/COMPATIBILITY.md) bakın.

## Geliştiriciler için

ItemsAdder API bağımlılığınızı değiştirmek zorunda değilsiniz. Plugininiz normal şekilde `depend`, `softdepend` veya `loadbefore` ile `ItemsAdder` adını kullanabilir. Verilerin hazır olduğunu anlamak için ItemsAdder yükleme olayını dinlemeye devam edin; `onEnable` sırasında kayıtların hazır olduğunu varsaymayın.

```java
CustomStack stack = CustomStack.getInstance("namespace:item");
if (stack != null) {
    player.getInventory().addItem(stack.getItemStack());
}
```

Yerel doğrulama:

```bash
./gradlew clean build cyclonedxBom integrationProbeJar
```

Mimari, tehdit modeli ve kaynak kayıtları sırasıyla [ARCHITECTURE](docs/ARCHITECTURE.md), [SECURITY](SECURITY.md) ve [RESEARCH](docs/RESEARCH.md) belgelerindedir. Hata bildirirken [issue formlarını](https://github.com/siberanka/ItemsEngine/issues/new/choose) kullanın.

---

**English**

ItemsEngine is an open-source Paper/Folia compatibility bridge that presents itself as an ItemsAdder provider and routes supported ItemsAdder API calls to CraftEngine data. Its plugin name is `ItemsEngine` and its root package is `com.siberanka.itemsengine`.

> ItemsEngine is not ItemsAdder, a resource-pack generator, or a reimplementation of every ItemsAdder feature. Unsupported calls fail closed with `null`, `false`, or an empty collection instead of fabricated data.

## What does it provide?

- Uses Paper's `provides: [ItemsAdder]` mechanism so plugins declaring `depend: [ItemsAdder]` load and `getPlugin("ItemsAdder")` resolves to ItemsEngine.
- Exposes CraftEngine item, block, furniture, and image registries through current ItemsAdder API names.
- Bridges item building/identification, block placement/removal, furniture placement/removal, and font-image text/components.
- Translates CraftEngine reloads into ItemsAdder load events and maps core block/furniture events while propagating cancellation back to CraftEngine.
- Uses a narrow, validated reflection adapter to survive return-type changes between older and current stable CraftEngine API generations.
- Bytecode-checks every class and public/protected method descriptor in the current ItemsAdder API JAR; surfaces without a behavioral equivalent remain explicitly neutral.

## Installation

1. Install [CraftEngine](https://modrinth.com/plugin/craftengine) on a supported server.
2. Download the latest `ItemsEngine-*.jar` from [Releases](https://github.com/siberanka/ItemsEngine/releases/latest) and place it in `plugins/`.
3. Do not install the ItemsAdder JAR on the same server; dual providers are unsupported.
4. Fully restart the server and inspect `/itemsengine status`.

Paper 1.21.x requires Java 21; Paper 26.1+ requires Java 25. `/reload` is unsupported.

## Verified compatibility

| Platform | Minecraft | Java | CraftEngine | Result |
|---|---:|---:|---:|---|
| Paper stable | 1.21.11 build 132 | 21 | 26.7.4 | Real server + consumer probe passed |
| Folia stable | 1.21.11 build 14 | 21 | 26.7.4 | Real server + registry startup passed |
| Paper stable | 26.2 build 92 | 25 | 26.7.4 | Real server + registry startup passed |
| Folia beta | 26.2 build 1 | 25 | 26.7.4 | Real server + consumer probe passed |

The project emits Java 21 bytecode, preserving the 1.21.x lower bound while allowing the same JAR to run on Java 25-based 26.x servers. See [Compatibility](docs/COMPATIBILITY.md) for the detailed, conservative feature matrix.

## For plugin developers

You do not need to change your ItemsAdder API dependency. Continue declaring `ItemsAdder` in `depend`, `softdepend`, or `loadbefore`. Continue listening for the ItemsAdder load event; do not assume registry data is ready during `onEnable`.

```java
CustomStack stack = CustomStack.getInstance("namespace:item");
if (stack != null) {
    player.getInventory().addItem(stack.getItemStack());
}
```

Local verification:

```bash
./gradlew clean build cyclonedxBom integrationProbeJar
```

See [Architecture](docs/ARCHITECTURE.md), [Security](SECURITY.md), and [Research](docs/RESEARCH.md). Please use the structured [issue forms](https://github.com/siberanka/ItemsEngine/issues/new/choose) when reporting a problem.
