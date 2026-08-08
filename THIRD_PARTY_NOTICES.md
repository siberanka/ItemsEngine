# Third-Party Notices

ItemsEngine 1.5.0 contains a relocated copy of PacketEvents 2.13.0.

- Project: PacketEvents
- Source: https://github.com/retrooper/packetevents/tree/v2.13.0
- License: GNU General Public License v3.0 or later
- Copyright: retrooper and PacketEvents contributors
- Local modification: package names are relocated during the ItemsEngine build to isolate the
  built-in provider. No PacketEvents source files are maintained as a fork in this repository.

The complete corresponding ItemsEngine source and reproducible Gradle build instructions are
available at https://github.com/siberanka/ItemsEngine. The full GPL-3.0 license text is included in
`LICENSE` and in the release JAR.

The built-in provider also contains the following runtime libraries:

- Gson 2.11.0, copyright Google Inc., licensed under Apache License 2.0.
  Source: https://github.com/google/gson/tree/gson-parent-2.11.0
- Adventure API, Key and NBT 4.26.1 plus Examination 1.3.0, copyright KyoriPowered,
  licensed under the MIT License. Sources: https://github.com/KyoriPowered/adventure/tree/v4.26.1
  and https://github.com/KyoriPowered/examination

Copies of these licenses are stored under `META-INF/licenses/` in the release JAR and in the
repository's `licenses/` directory.
