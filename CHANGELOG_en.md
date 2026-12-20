# V1.6.1-beta.1

- Modonomicon now translates the text inside book pages while keeping link actions, formatting and spacing intact. Pages update as translations arrive.
- On Forge 1.20.1, Ice and Fire: New Dragons now follows Minecraft's language when generic translation is enabled. Resource packs take priority. English works offline.
- Pages are translated on demand. Repeated text on a page is batched once, and unchanged pages reuse their translated components.

# V1.6.0 (Priority multi-threading, multi-language detection and modpack stability)

- NeoForge 26.1.2 / early mod construction: fixed target language staying stuck at `"en_us"` (writing `"l": "en_us"` to `translations.jsonl` and leaving FTB Quests untranslated) when the mod was constructed before `Minecraft` initialized (`ensureLanguageSynced` + `"en_us"` guard).
- Multi-language detection and language-file indexing: disabled the default Turkish hint regex for non-Turkish languages (`fr_fr`, `de_de`, `es_es`, `pt_br`, `it_it`, Cyrillic, CJK, Arabic, etc.); `1.16.5`–`26.1.2` now index vanilla and mod language files in the background to skip already-localized keys and populate `GameLanguageIndex` glossary hints.
- Modpack start-up stability (NeoForge 1.21.1, etc.): generic hooks stay dormant while `LoadingOverlay` is active so parallel resource-reload worker threads are untouched; fixed an $O(N^2)$ key lookup during `1.20.1` language loading.
- Printf `%` protection: `TextSupport.sanitizePrintf` escapes accidental format specifiers introduced by translations (such as `"%50..."` or French `"50 % de..."`) so `I18n.get` / `String.format` never throws `IllegalFormatException`.
- 3-lane priority queue and parallel workers (`workerThreads = 4`): FTB Quests, Patchouli and active screen text (`HIGH`) jump ahead of generic language keys (`NORMAL`) and background pre-translation (`LOW`), evicting lower-priority queued jobs when full.
- Added asynchronous batched cache writes (`AutoTranslation-Cache`), live component refresh via `TranslatableContentsMixin`, and FancyModLoader 11.x (`FMLLoader.getCurrent()`) support on NeoForge 26.1.2.

# V1.5.0 (Fabric support)

- Fabric builds for 1.16.5, 1.18.2, 1.19.2, 1.20.1, 1.21.1 and 26.1.2. The code is shared with the Forge/NeoForge build of the same version, including the FTB Quests and Patchouli integrations (FTB Quests only on 26.1.2).
- Fabric builds other than 1.20.1 need Fabric API (Fabric Loader alone does not load the mod's language files). 1.20.1 Fabric needs Fabric API, Architectury API and Cloth Config; its settings screen opens from Mod Menu.
- 1.20.1 Fabric: the Mod Menu build dependency moved from 8.0.0 (made for 1.20.2) to 7.2.2, which matches 1.20.1 (with 8.0.0 the development run did not start).
- Patchouli: the page text hook moved from the `BookTextRenderer` constructor to `BookTextParser.parse`. In a real Fabric install the old hook silently did nothing, so landing, category and page text stayed in English (only names were translated). The smoke test now checks that the hook actually runs.
- 1.20.1 Fabric: the screen icon hook uses `@ModifyArg` instead of `@ModifyArgs`. `@ModifyArgs` broke the local variable analysis of Fabric API's injector in the same method and logged a mixin error.
- `ClientInit` in the Forge/NeoForge modules is now loader neutral; behaviour is unchanged.

# V1.4.0 (FTB Quests parsing fallback)

- Minecraft 26.1.2 / NeoForge: malformed cached or corrected quest translations fall back to the original title, subtitle or complete description instead of letting a text-parsing exception crash the quest book.
- The complete original description is retained on parsing failure, preserving blank lines and page indices.
- Added smoke regressions for malformed Russian Unicode escapes, valid Cyrillic translations and description page breaks.

# V1.3.0 (Turkish translation pipeline)

- Targets Minecraft 1.20.1 / Forge 47 (dependency versions verified by a real CI build).
- OpenAI compatible provider with configurable endpoint, model and API key; the key is never written to the config or logs.
- FTB Quests: chapter/quest titles, subtitles, descriptions, task and reward titles are translated at display time; game data is untouched.
- Patchouli: book/category/entry titles, page text and page titles are translated before layout.
- Placeholders, colour codes, URLs, ids and Patchouli commands are masked before translation and verified afterwards; on failure the original text is shown.
- Editable glossary, local corrections, persistent offline cache, bounded queue/rate limit/timeout/retries.
- Turkish settings screen; Turkish/English detection no longer relies on special characters alone.
- 1.12.2: the language files of all mods are translated in the background (`pretranslateLanguageFiles`), so most texts are already Turkish the first time they are shown. The queue is kept short, so text on screen never waits long.
- 1.12.2: the lines of a wrapped long text (tooltips) are no longer sent to the translator one by one; the text is translated as a whole.
- Shared translation packs (`sharedPacks`, `sharedPackUrl`): the translations one player made of mod texts can be shared as static files; the game uses the pack before it asks a provider. Download only, nothing is sent; shards are checked against a SHA-256 and every translation against its original. See `docs/ORTAK_PAKET.md`.

> The following is a machine translation. Welcome to correct grammatical errors.

# V1.2.1

2023-12-30

## Fixed

1. Fixed the issue where translation still cannot be performed after automatically selecting DNS.

# V1.2.0

2023-11-19

## Changed

1. Refactor the resource package translation, and now the translation should not easily report errors.

# V1.1.1

2023-10-26

## Changed

1. HttpClientUtil ignores SSL certificates. In theory, no sensitive information is transmitted, and there should be no
   security issues;
2. Optimize the resource package packaging logic. By default, the AutoTranslation resource package will be placed at the
   bottom.

## Fixed

1. Fix the bug that some keys are still translated even if they have been localized.

# V1.1.0

2023-10-12

## Add

1. Set license.
2. Add commands for packaging resource:

```
/auto_translation confirm                   Confirm execution of commands
/auto_translation pack_resource full        Fully packaging resource
/auto_translation pack_resource increment   Incremental packaging resource
```

## Fixed

1. Fix module conflicts caused by using `@Redirect`.
2. Fix the forge loop call caused by irregular code.
3. Fix code logic errors.

# V1.0.5

2023-10-09

## Fixed

1. Fix the BUG in the 1.0.4 version code that caused the screen translation to fail (sorry for releasing without strict
   testing)

# V1.0.4

2023-10-09

## Changed

1. Ignore all capitalized English words in translation.
2. Add Forge ModListScreen to the screen translation blacklist.
3. Corrected the screen translation warning description. Screen translation may cause the game to crash. Try not to
   enable it.

## Fixed

1. Fixed the bug where the icon can still be clicked after being hidden.

# V1.0.3

2023-10-09

## New

1. Add icon to always display configuration items.
2. The content of the original input box is added to the blacklist and will no longer be translated.
3. Add ClothConfigScreen to the blacklist and no longer translate it.

## Fixed

1. Fix the tooltip not rendering on the screen caused by the 1.0.2 code error.

# V1.0.2

2023-10-07

## New

1. Refactor the icon rendering code to support 1.20.2

# V1.0.1

2023-10-06

## Fixed

1. Fixed the problem of incorrect translation of chat content during screen translation in multiplayer games.

# V1.0.0-beta.8

2023-10-04

## New

1. Compatible with tooltip repair Mods such as Adaptive Tooltips.
2. Fix Forge startup crash due to Mixin failure.
3. Fix the null pointer exception caused by calling getInstance() before Minecraft.instance has been assigned a value.

   Forge doesn’t know what the problem is. The instance is assigned so late.

# V1.0.0-beta.7

2023-10-04

## New

1. FTB compatible.
2. Optimize screen translation rendering performance.

# V1.0.0-beta.6

2023-10-04

## Fixed

1. Fix the null pointer problem caused by Mixin loading options.txt earlier than Minecraft.
2. Fixed the problem of ignoring the original screen not taking effect.

# V1.0.0-beta.4

2023-10-03

## New

1. Add reloaded AutoTranslation resource command /auto_translation reload
2. Add screen translation icon configuration item.
3. Supplementary translation of Patchouli.
4. Add English feature configuration items, and those that do not meet the features will not be translated.
5. Optimize code logic.

## Fixed

1. Fixed a mixin that could cause the game to fail to launch

# V1.0.0-alpha.3

2023-09-27

## New

1. Turn off translation of text rendered in the game world (such as Title, F3, chat bar).
2. Add screen translation to ignore the original screen switch.
3. Add screen translation icon.

## Fixed

1. Compatibility with other mixins that load resources or call ClientLanguage.loadFrom Mods.
2. When translating the language file, the (.\*) part in the content format (.\*): was mistakenly replaced.
3. String.format placeholder formatting exception when adding original text.

# V1.0.0-alpha.2

2023-09-07

## New

1. Translate all untranslated text when resources are loaded.
2. Press the shortcut key on the specified screen to translate.
