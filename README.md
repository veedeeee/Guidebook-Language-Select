# Guidebook Language Select

A client-side Minecraft mod for choosing the language of Patchouli and GuideME books independently of the game language. Both integrations are optional.

Open **Mods → Guidebook Language Select → Config**, select a language from the list, and choose **Apply**. The list includes languages available in at least one installed guide and updates when client resources reload. Select **Follow Minecraft language** to use the game language. A restart is not required. The setting is stored as `guidebookLanguage` in `config/guidebook_language_select.properties`.

After applying an explicit language, a results screen lists the mods with guides available in that language and the mods whose guides fall back to their original language. Partial translations are marked. If a guide cannot be matched to a mod, the screen shows its guide ID.

The mod selects translations already supplied by a guide or resource pack; it does not translate text. Untranslated pages fall back to the guide's default. Minecraft UI and item names stay in the Minecraft language, as do Patchouli pages that use its `i18n` translation-key mode. GuideME's own option to ignore translations still takes precedence.

| Module | Minecraft | Java |
| --- | --- | --- |
| `forge` | 1.20.1 | 17 |
| `neoforge` | 1.21.1 | 21 |
| `common` | Loader-independent shared code | 17 |

Build both loader JARs with `.\gradlew.bat build --console=plain`. Run a development client with `.\gradlew.bat :forge:runClient` or `.\gradlew.bat :neoforge:runClient`.

## License

Guidebook Language Select is licensed under the GNU Lesser General Public License, version 3 or (at your option) any later version (`LGPL-3.0-or-later`). See [LICENSE](LICENSE) for the LGPL and [COPYING](COPYING) for the GPL terms it incorporates.

The Gradle Wrapper is licensed separately under [Apache-2.0](LICENSE-Gradle-Wrapper).
