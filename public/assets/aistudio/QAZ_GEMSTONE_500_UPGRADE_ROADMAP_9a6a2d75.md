# QAZ GEMSTONE - 500-Item Upgrade Checklist & Master Roadmap

**Document type:** Canonical upgrade roadmap / implementation checklist  
**Prepared:** 4 December 2026  
**Project:** QAZ GEMSTONE - Standalone Android cyberdeck desktop shell and terminal workspace  
**Reference build record:** Gradle `versionCode = 11`, `versionName = "11.0"`  
**Primary test device:** Samsung Galaxy A53 5G (physical-device acceptance still required)  
**Scope:** 500 proposed upgrades; each item remains unchecked until implemented and verified

> This plan is based on the supplied `qaz-gemstone (1).zip`, its source code and project records, plus the five visual references in this conversation. It does not claim that proposed upgrades are already implemented. The source archive contains no verified installable APK and does not independently prove that its latest version has built or run on the Galaxy A53 5G.

## Executive direction

QAZ GEMSTONE should evolve into a clean, adaptive mobile cyberdeck whose desktop is organized around a small number of translucent spherical folders, with smaller app medallions nested inside them. The visual identity combines the clear glass sphere and iridescent Fresnel edge from the bubble references, the collectible enamel-pin clarity of the circular badge reference, and the blue translucent application-group spheres of the PS Vita screen. Keep the artwork original to QAZ: the pin reference informs material and layout language only, not copied characters, logos or game art.

The icon motion must have two intentionally different stages. **Stage A - Load Reveal:** each bubble appears once when the desktop is first shown, catches a short specular/rainbow highlight, and settles into a still resting pose. **Stage B - Interaction Response:** only after a user tap, double tap, long press, folder open or drag does a different response play. The app must not run an endless idle shimmer. The current source already has interaction-only coin animation; the missing visual step is a per-icon intro/reveal and the folder-bubble desktop structure.

The highest functional gap is offline AI execution. Current source can import and inspect model files, register metadata, stage models into Tier 4, load JSON rules/persona data, and optionally query a loopback inference service. An imported GGUF file is not itself an inference engine. The roadmap explicitly requires a real linked on-device runtime, model/tokenizer compatibility checks, memory-aware loading and an airplane-mode generation test.

## How to use this checklist

- `[ ]` means proposed / not yet accepted. Mark an item complete only after code and relevant test evidence exist.
- `P0` means foundational or release-blocking; `P1` means high-value; `P2` means later polish.
- Preserve the source file path and add a test or acceptance record for code changes.
- A build passing is not the same as a physical-phone runtime test passing.
- Do not silently promote a prototype, scaffold, file inspector or deterministic fallback into a claim of production functionality.

## Supplied archive audit - what is actually present

### Project structure and configuration

- Android Gradle project using Kotlin and Jetpack Compose / Material 3.
- Current `app/build.gradle.kts`: `applicationId = com.aistudio.qazgemstone.kxmpzq`, `namespace = com.example`, `minSdk = 26`, `targetSdk = 36`, compile SDK 36 minor API 1, `versionCode = 11`, `versionName = 11.0`.
- The archive contains 87 Kotlin source files across `companion`, `core`, `data`, `engines`, `messenger`, `model`, `power`, `telemetry`, `terminal`, `ui` and `viewmodel`, plus native C++ PTY source.
- The supplied source tree has 21 test source files under unit and Android test folders. This count is not evidence that the tests passed for the exact archive.
- Native PTY sources include `qaz_pty_core.cpp`, `qaz_pty_core.h`, `qaz_pty_jni.cpp` and CMake build wiring. The Gradle script conditionally enables external native build when NDK and CMake are found.
- The ZIP contains source and assets, but no packaged APK was found in the archive listing.

### Confirmed modules and existing capabilities

- **Desktop/UI:** `DesktopShellScreen`, `AndroidPortraitModeLayout`, `LinuxDesktopModeLayout`, `FreeformWindowOverlay`, `QazDesktopRoot`, `WorkspaceManager`, Android app shortcut tray, and adaptive layout modes.
- **Desktop icons:** `QazCoinIcon` supports a single-tap 360-degree spin plus sheen sweep, double-tap 720-degree motion / floating-window callback, long-press options, pinning and move actions. The code explicitly avoids continuous idle animations.
- **Desktop organization:** the current `DesktopAppEntity` persists install state, pin state and `sortOrder`; the visible desktop is an adaptive grid. The entity does not currently include a folder ID or explicit x/y position, so PS Vita-style app-folder bubbles and free-position layout need a model/migration step.
- **Boot:** `StitchReaperBootOverlay` provides a gemstone/emblem optical boot presentation. This is separate from a one-shot reveal for each desktop app bubble.
- **Isolation/terminal:** four QAZ logical workspace tiers, QAZ-owned `/system/bin/sh` PTY route, C++20/JNI PTY source and Kotlin fallback, terminal tabs, Vim, terminal parser, Python container, Linux toolkit, X11 display host and defensive SecDev workbench.
- **Files:** dual private VFS / Android SAF browser, persistent user-selected mounts, nested paths, transfer helpers, search, sort, ZIP inspection and checksum-related utilities.
- **Power/device:** device telemetry probes, battery/thermal/storage/display/network information, HUD cards and app-local power profiles.
- **Audio/media:** `QazAudioEngine`, SkullGems media engine, synthesized sound effects, DSP/visualizers and codec inspection.
- **Emoticons:** a 24-item catalog across Mood, Dev, Media and System categories, with custom Canvas-drawn sticker artwork. The source includes message reactions; the sticker Canvas renderer itself is static and should gain event-driven animation states.
- **AI/LLM:** `LocalLlmBridge`, `OfflineModelInspector`, model registry, SAF/model staging, GGUF and other format metadata inspection, JSON persona/rule support, and optional loopback Ollama / OpenAI-compatible requests.

### Existing visual assets found inside the ZIP

- 20 QAZ app icon PNGs under `app/src/main/res/drawable-nodpi/`, each 256 x 256 RGBA: `ai_lab`, `app_library`, `browser`, `developer`, `devices`, `diagnostics`, `files`, `games`, `help`, `home`, `learning`, `media`, `network`, `power`, `rescue`, `settings`, `storage`, `system`, `terminal`, `updates`.
- Four wallpapers: `qaz_wallpaper_classic.webp` and `qaz_wallpaper_midnight.webp` at 1920 x 1080; `qaz_wallpaper_neon_fuji.webp` and `qaz_wallpaper_neon_cat.webp` at 1279 x 720.
- Companion avatar, cat mascot, StitchReaper OS artwork, launcher foreground and density-specific launcher assets are also present.
- The current 20 app icons are polished circular metallic medallions with dark inner lenses and luminous semantic glyphs. They are a strong inner-badge foundation, but they are not yet the full clear, spherical, refractive bubble material shown in the references.

### Project-history conflicts to resolve

- `public/assets/aistudio/00_READ_FIRST...` and earlier handoff notes describe a v0.3.2-preview / `org.qaz.gemstone` baseline.
- `docs/MASTER_PLAN.md` identifies itself as v7.0 / Phase 6.0, while `docs/CHANGELOG.md` has Phase 6.5 / version 10.0 as its newest record.
- The actual Gradle file in this ZIP declares version 11.0 and the `com.aistudio.qazgemstone.kxmpzq` application ID. Use the Gradle file as the exact archive configuration until a new release decision is made; do not blindly apply older package IDs or signing instructions.
- The old `docs/FUTURE_UPGRADES_500.md` actually contains 520 items and is tied to the earlier Phase 6.0 / v7.0 snapshot. This refreshed 500-item checklist is the current actionable plan; keep the older file as historical reference until its items are reconciled.
- `README.md` and project metadata still mention Gemini/server-side API setup while the Companion is described as offline. The declared INTERNET and ACCESS_NETWORK_STATE permissions and all network paths need a clear offline-first policy and UI disclosure.
- Historical documents report earlier build/test successes, but those reports do not prove the exact v11.0 archive has built or passed physical-device tests. The current archive has no APK artifact to inspect.

## Core visual specification - QAZ Nebula Glass / Vita Holo Bubble Deck

### One unified style, not a collection of unrelated effects

Imagine a clear, perfectly rounded glass sphere floating over a deep midnight-blue desktop. The sphere is mostly transparent, with a restrained dark-indigo lens behind its central symbol so the artwork stays readable. A thin multi-layer edge catches light through a Fresnel rim: icy cyan and teal around the upper and side arcs, violet and magenta in the lower dispersion, with an occasional restrained rainbow band. The upper-left edge carries a broad softbox reflection; a smaller white reflection sits on the opposite lower edge. Tiny internal sparkles or suspended particles are optional material variants, not an effect on every icon. The surface should feel like polished optical glass, not a flat circular button, soap-bubble cartoon or chrome coin.

Inside the sphere, use QAZ-owned semantic glyphs and the existing metallic coin artwork as the readable inner badge. Folder bubbles are larger translucent blue spheres containing a carefully spaced miniature cluster of smaller app badges, following the PS Vita folder-bubble idea. The outer sphere communicates “container”; the small medallions communicate the apps inside it. Use native labels below the sphere, not tiny text baked into the artwork. Folder categories may use a subtle rim tint, but all spheres share the same geometry, optical center and lighting direction.

The collectible pin reference contributes a second layer of visual language: crisp, original emblem artwork, enamel-like central color, metallic border details and simple recognizable symbols. It does not authorize copying TWEWY characters, logos, typography or exact pin artwork. QAZ needs its own icon glyphs, stickers and pin motifs.

### Material families

| Family | Appearance | Best use |
|---|---|---|
| Clear Lens | Nearly transparent body, deep navy center, white specular arcs, cool edge | Default system and utility icons |
| Holo Prism | Stronger cyan/teal/violet/magenta Fresnel dispersion | Desktop launch and folder bubbles |
| Pearl Frost | Soft milky translucence with a pink/violet rim | Companion, learning and social tools |
| Carbon Starfield | Dark smoke glass with restrained particles and silver highlights | Developer and advanced tools |
| Fluid Nebula | Subtle internal refractive cloud, blue core and fine light trails | AI and media |
| Amber Signal | Clear glass with warm gold/amber edge accents | Diagnostics, rescue and warnings |

### Two-stage animation contract

**Stage A - Load Reveal (one-shot):** after the desktop is ready, bubbles fade/scale into position in a restrained stagger. A single specular reflection sweeps across the shell; rim dispersion shifts subtly, then the effect resolves to a static image. The folder sphere can reveal miniature app coins as part of the same sequence. Do not repeat the intro on every recomposition, list refresh or minor navigation redraw. Provide a replay option.

**Resting state:** the sphere is completely still. No perpetual shimmer, rotation, pulsing particles or background animation. Preserve the same polished static highlights so it still looks premium when motion is disabled or battery saver is on.

**Stage B - Interaction Response (user-triggered):** tap produces a tactile compression/rebound, followed by a different highlight route or a short rim ripple and the existing icon spin. Double tap retains the floating-window behavior where enabled. Long press opens the contextual options menu. Folder tap expands the outer orb and reveals its miniature apps; closing reverses that transformation. Dragging uses a short magnetic snap, not the tap animation. Sound and haptic events are tied to the action type and can be muted independently.

### Desktop layout direction

Use a small top status/header strip, a concise workspace-tier pill, a central 3-5 column responsive desktop field (depending on available width), and a low-profile bottom dock. The visible field should primarily contain folder bubbles and a few high-priority standalone app bubbles. Open folders as focused overlays or panels rather than leaving every child app on the main page. Keep the Android app tray, workspace manager, diagnostics and rarely used controls collapsed until requested. Provide page indicators, a simple app-library/search path and a clear edit-layout mode. On the Galaxy A53 5G, prioritize a readable portrait layout and one-handed reach; allow a richer multi-window treatment only when screen width supports it.

### Visual reference files

- `QAZ_GEMSTONE_VISUAL_REFERENCE_BOARD.jpg` combines the five user-supplied references in one board.
- `QAZ_GEMSTONE_EXISTING_ICON_ASSETS.png` shows the 20 QAZ app icon images extracted from the ZIP.

## Recommended implementation order

1. **Baseline truth first:** reconcile v11.0 docs, verify a clean build, run the existing test suite and create a physical-device test record.
2. **Fix desktop structure:** add a persisted folder model and convert the flat icon field into Vita-style folder bubbles, pages and a compact dock. This solves clutter before investing in more effects.
3. **Build the glass asset system:** preserve current glyph artwork as inner badges; add the sphere material, theme manifest, asset validation and previews.
4. **Add the two-stage motion contract:** one-shot reveal, still resting state, tap/double/long-press/folder response, sound and haptics. Test reduced motion and power profiles early.
5. **Make offline AI real:** implement a linked on-device inference runtime, initially one supported GGUF model path, then add tokenizer/template checks and an airplane-mode generation test.
6. **Harden the development workspace:** validate native PTY on ARM64, clarify the Python interpreter boundary, strengthen terminal behavior and add a source mirror/patch workflow that does not mutate the installed APK.
7. **Finish reliability and release gates:** storage/SAF resilience, permissions/privacy, accessibility, thermal performance, device acceptance, signed APK and release documentation.

## Hard project rules

- Standalone QAZ product: no Termux or tmux bindings, dependencies, runtimes, services, daemons, adapters or fallbacks.
- Rootless Android app: no root, su or privileged device-control requirement.
- Keep private app storage, user-selected SAF documents and logical QAZ tiers as distinct boundaries.
- The four tiers are application-level workspaces and policies, not separate Android users or a hypervisor.
- `/system/bin/sh` is not GNU Bash. Do not advertise a complete GNU/Linux distribution unless a real Linux userland is delivered and tested.
- `PythonContainerEngine` should be described by its verified language subset; do not call it CPython unless CPython is actually bundled and tested.
- An imported model file is not an active inference engine. Distinguish file inspection, runtime availability, model load and token generation.
- Do not dynamically load arbitrary native or executable files from user storage. Link supported runtimes through a reviewed build dependency.
- A project mirror can let users edit source and produce patch bundles; the installed APK must not rewrite its own executable code.
- Do not claim a build, ABI, emulator or phone test passed without logs or artifacts tied to the exact source snapshot.

## 500-item checklist

### 01. Project truth, build foundation & device acceptance (001-050)

- [ ] **001 [P0]** Freeze the exact archive baseline with a dated source snapshot and SHA-256 manifest.
- [ ] **002 [P0]** Reconcile the conflicting version records: v7.0 master plan, v10.0 changelog and Gradle v11.0.
- [ ] **003 [P0]** Make one canonical version/status file the source of truth for app version, schema version and release stage.
- [ ] **004 [P0]** Separate implemented features, partial features, proposed features and unverified claims in all project documents.
- [ ] **005 [P0]** Update the master plan to identify the current application ID and namespace exactly as Gradle defines them.
- [ ] **006 [P0]** Record the Room database schema version and require an explicit migration for every schema change.
- [ ] **007 [P0]** Add a release branch and tag naming convention tied to the Gradle version code.
- [ ] **008 [P1]** Pin the Gradle wrapper and plugin versions and record their checksums in the build notes.
- [ ] **009 [P0]** Document one reproducible clean-build command for Windows, Linux and Android Studio.
- [ ] **010 [P0]** Make CI run unit tests and assemble the debug APK from a clean checkout.
- [ ] **011 [P1]** Add a second CI build lane with NDK/CMake available to exercise the native PTY path.
- [ ] **012 [P0]** Add a CI build lane without NDK/CMake to verify the documented Kotlin fallback.
- [ ] **013 [P1]** Build and verify arm64-v8a as the primary physical-phone ABI.
- [ ] **014 [P2]** Verify armeabi-v7a and x86_64 only when those ABIs remain in the release target matrix.
- [ ] **015 [P0]** Inspect the APK package ID, min/target SDK, version, manifest and packaged native libraries after each build.
- [ ] **016 [P0]** Add a physical-device acceptance profile for the user's Samsung Galaxy A53 5G.
- [ ] **017 [P0]** Capture device-reported Android version, ABI, RAM class, display size, refresh capability and thermal status at test start.
- [ ] **018 [P1]** Measure cold-start and warm-start time instead of relying on subjective impressions.
- [ ] **019 [P1]** Measure memory use and battery impact after a fixed 15-minute mixed-use session.
- [ ] **020 [P0]** Verify launch, navigation, terminal, files and settings with network connectivity disabled.
- [ ] **021 [P0]** Audit every declared permission and document why INTERNET and ACCESS_NETWORK_STATE are needed.
- [ ] **022 [P0]** Keep the absolute no-Termux and no-tmux rule in source policy, CI checks and contributor instructions.
- [ ] **023 [P0]** Keep root access, su, device-owner and privileged system-control requirements out of the product design.
- [ ] **024 [P0]** Add automated scans that fail the build if prohibited terminal bindings or dependency names appear.
- [ ] **025 [P0]** Add automated manifest checks against broad storage, package-query and package-install permissions.
- [ ] **026 [P1]** Add a Room migration test that opens an existing user database and preserves desktop layout data.
- [ ] **027 [P1]** Add a DataStore preference migration test for theme, icon style, sound and desktop layout options.
- [ ] **028 [P1]** Test workspace restore after ordinary app close, process death and device reboot.
- [ ] **029 [P1]** Add controlled error reporting with explicit user consent and sensitive-data redaction.
- [ ] **030 [P1]** Add a diagnostics export that bundles app version, device snapshot and test outcomes without chat contents by default.
- [ ] **031 [P0]** Test every primary screen after portrait-to-landscape rotation and back.
- [ ] **032 [P0]** Test app background/resume while a PTY, X11 window and media session are active.
- [ ] **033 [P1]** Test process recreation while a model file is registered but not loaded.
- [ ] **034 [P1]** Test startup and recovery when app-private storage is nearly full.
- [ ] **035 [P1]** Test graceful recovery from a corrupted preference or model registry file.
- [ ] **036 [P1]** Verify Samsung display scaling, font scaling and gesture navigation in the physical-device pass.
- [ ] **037 [P1]** Test touch targets and layouts at compact, medium and expanded window sizes.
- [ ] **038 [P1]** Test a physical keyboard and hardware pointer if available, without making them required for phone use.
- [ ] **039 [P1]** Add TalkBack smoke tests for desktop icons, folder bubbles, terminal controls and dialogs.
- [ ] **040 [P1]** Run Android Lint and Kotlin static analysis as mandatory CI gates.
- [ ] **041 [P1]** Generate a dependency inventory and review licenses before shipping bundled runtime libraries.
- [ ] **042 [P1]** Generate an SBOM for each release candidate.
- [ ] **043 [P1]** Add secret scanning for API keys, signing values and accidentally committed local config.
- [ ] **044 [P0]** Keep .env, keystores, local model files and private user workspaces out of source archives.
- [ ] **045 [P1]** Generate release notes from verified changes and completed acceptance gates only.
- [ ] **046 [P1]** Store build logs, APK hashes and device test notes beside each release tag.
- [ ] **047 [P1]** Add a regression evidence register so a passed test is tied to a specific source commit and device.
- [ ] **048 [P0]** Mark tests as NOT RUN until the exact command or physical-device test has evidence.
- [ ] **049 [P1]** Add a source-archive validator that confirms required docs, scripts, resources and tests are included.
- [ ] **050 [P2]** Create a clean handoff bundle for Gemini/Android Studio with one current master plan and no stale duplicate instructions.

### 02. PS Vita-inspired desktop organization & folder-bubble navigation (051-100)

- [ ] **051 [P0]** Add a persisted desktop-folder data model instead of representing every shortcut as a loose grid tile.
- [ ] **052 [P0]** Add a database migration for folder identity, title, icon style, page, position and child ordering.
- [ ] **053 [P0]** Support creating a folder bubble from a desktop context menu.
- [ ] **054 [P1]** Support dragging one app bubble onto another to create a folder bubble.
- [ ] **055 [P1]** Support dragging additional app bubbles into an existing folder bubble.
- [ ] **056 [P1]** Support removing a child from a folder without uninstalling or deleting its app record.
- [ ] **057 [P1]** Support renaming a folder with a short readable title below the bubble.
- [ ] **058 [P1]** Add a folder preview showing a small, balanced cluster of its child app coins inside one larger orb.
- [ ] **059 [P0]** Use a PS Vita-inspired translucent blue folder sphere as the primary folder container treatment.
- [ ] **060 [P1]** Keep child icons recognizable at miniature size and cap the preview count before showing a numeric overflow marker.
- [ ] **061 [P1]** Animate folder opening as a controlled zoom/expand transition, then show a clean inner grid.
- [ ] **062 [P1]** Animate folder closing back into its exact previous desktop position.
- [ ] **063 [P1]** Preserve folder and child ordering across app restart and database migration.
- [ ] **064 [P1]** Add a folder context menu for rename, recolor, move, duplicate shortcut and remove folder.
- [ ] **065 [P0]** Split the desktop into named pages or workspaces rather than extending one endless vertical icon list.
- [ ] **066 [P1]** Add page indicators and a predictable swipe/keyboard navigation model.
- [ ] **067 [P1]** Add a dock for a small set of always-available core modules.
- [ ] **068 [P1]** Let users choose which modules occupy the dock.
- [ ] **069 [P1]** Provide a categorized App Library so unpinned modules remain available without cluttering the desktop.
- [ ] **070 [P1]** Create sensible default folders such as Workbench, System, Media, Learning and Companion.
- [ ] **071 [P1]** Keep Android shortcut bubbles separate from QAZ-owned modules and label them clearly.
- [ ] **072 [P1]** Add a desktop search field that can find an app, command, file shortcut or settings page.
- [ ] **073 [P1]** Add a recently used strip that can be hidden when the desktop is in clean mode.
- [ ] **074 [P1]** Add favorites independent of desktop pinning.
- [ ] **075 [P1]** Add an option to hide subtitles while keeping TalkBack descriptions available.
- [ ] **076 [P1]** Allow users to change between compact, balanced and spacious icon density presets.
- [ ] **077 [P1]** Let users choose icon size without breaking folder preview geometry.
- [ ] **078 [P1]** Persist free-position grid coordinates for tablet/landscape mode.
- [ ] **079 [P1]** Retain a stable adaptive grid for compact portrait mode when free-position layout would be cramped.
- [ ] **080 [P1]** Add alignment guides and snap-to-grid feedback while moving icons.
- [ ] **081 [P1]** Add a visible drop target when dragging an icon over a folder.
- [ ] **082 [P1]** Add undo for accidental unpin, move, folder removal and reorder operations.
- [ ] **083 [P1]** Add a reset-layout action that restores the default organization without deleting user data.
- [ ] **084 [P1]** Separate system-required shortcuts from optional packages in the desktop display model.
- [ ] **085 [P1]** Allow package-installed icons to be added to a selected folder rather than always pinned to the desktop.
- [ ] **086 [P1]** Show small status dots only when they communicate actionable state such as an update or active session.
- [ ] **087 [P2]** Allow a folder to use a user-selected icon family while retaining a shared shell material.
- [ ] **088 [P2]** Add folder-level wallpaper tint or subtle ambient color derived from the folder theme.
- [ ] **089 [P1]** Reduce the desktop workspace-tier summary to one compact pill with a tap-to-expand detail panel.
- [ ] **090 [P1]** Keep the Android-app tray collapsed until explicitly opened.
- [ ] **091 [P1]** Provide a compact recent-windows tray for active terminal, Vim, X11 and media windows.
- [ ] **092 [P1]** Add window grouping so multiple related windows can be minimized together.
- [ ] **093 [P1]** Preserve window state separately from desktop folder and icon state.
- [ ] **094 [P1]** Add a clean desktop mode that hides optional status cards and secondary controls.
- [ ] **095 [P1]** Add a guided first-run layout that explains bubbles, folders, the dock and workspace tiers.
- [ ] **096 [P1]** Add a one-tap return-to-desktop action from every module.
- [ ] **097 [P1]** Add an explicit desktop edit mode so accidental drags do not rearrange the layout.
- [ ] **098 [P1]** Add pointer hover/focus visuals for tablets while preserving tap-first phone behavior.
- [ ] **099 [P1]** Ensure all layout controls remain reachable with one hand on a phone.
- [ ] **100 [P1]** Add snapshot tests for empty, default, heavily populated and folder-rich desktop layouts.

### 03. Holographic glass material, icon art & theme package system (101-150)

- [ ] **101 [P0]** Establish the unified visual name and specification: QAZ Nebula Glass / Vita Holo Bubble Deck.
- [ ] **102 [P0]** Define a spherical clear-glass outer shell distinct from the existing flatter metallic coin artwork.
- [ ] **103 [P0]** Use a deep indigo/navy inner lens so glyphs remain legible over bright wallpapers.
- [ ] **104 [P0]** Create a realistic Fresnel rim with cyan, teal, violet and restrained magenta iridescence.
- [ ] **105 [P1]** Add a white softbox reflection near the upper-left edge as the shared lighting signature.
- [ ] **106 [P1]** Add a softer secondary reflection on the opposite lower quadrant for believable spherical depth.
- [ ] **107 [P1]** Keep rainbow dispersion localized to the rim rather than flooding the entire icon face.
- [ ] **108 [P1]** Add subtle internal haze and controlled edge refraction without making the glyph muddy.
- [ ] **109 [P1]** Create distinct Clear Lens, Pearl Frost, Holo Prism, Carbon Starfield, Fluid Nebula and Amber Signal material presets.
- [ ] **110 [P1]** Keep the same sphere geometry, optical center and highlight direction across every icon family.
- [ ] **111 [P0]** Treat current QAZ metallic medallion glyphs as inner artwork that can sit inside the new glass shell.
- [ ] **112 [P1]** Create original QAZ pictograms and badge artwork rather than copying game logos, characters or trademarked pin designs.
- [ ] **113 [P1]** Preserve the current 20 semantic icon identities as the base icon catalog.
- [ ] **114 [P1]** Add missing app semantics only after the desktop information architecture is approved.
- [ ] **115 [P1]** Build layered source masters for rim, glass body, reflection, glyph and optional particles.
- [ ] **116 [P1]** Keep editable vector or layered source masters where practical and ship optimized raster derivatives.
- [ ] **117 [P0]** Validate transparent alpha and prevent checkerboard preview patterns from being baked into production assets.
- [ ] **118 [P1]** Export density-appropriate assets for phone and tablet without stretching the sphere.
- [ ] **119 [P1]** Generate a high-contrast low-glow version for bright screens and accessibility settings.
- [ ] **120 [P1]** Generate a reduced-detail icon treatment for small quick-action controls.
- [ ] **121 [P1]** Generate a monochrome fallback for system contrast modes.
- [ ] **122 [P1]** Keep labels outside the icon artwork as native text.
- [ ] **123 [P0]** Verify glyph recognition at 48 dp, 64 dp and 88 dp on the actual phone.
- [ ] **124 [P1]** Define a semantic palette map for terminal, files, system, power, media, learning, AI and rescue modules.
- [ ] **125 [P1]** Reserve amber/gold for diagnostics, warning and recovery meaning rather than applying it indiscriminately.
- [ ] **126 [P1]** Add a theme manifest schema with theme ID, version, palette, asset paths and semantic icon coverage.
- [ ] **127 [P1]** Add license/provenance fields and SHA-256 hashes to every external or user-imported art asset.
- [ ] **128 [P1]** Add package-size and decoded-bitmap memory limits to the theme manifest validator.
- [ ] **129 [P1]** Reject path traversal, duplicate IDs and invalid image formats in imported theme archives.
- [ ] **130 [P1]** Add a theme preview panel before applying an icon or wallpaper pack.
- [ ] **131 [P1]** Add atomic theme application so a partial import never leaves a mixed broken pack.
- [ ] **132 [P1]** Keep Core Glass Gemstone as a built-in always-available fallback.
- [ ] **133 [P1]** Build optional Neon District, Midnight Signal, Emerald Workshop and Amber Rescue variants.
- [ ] **134 [P2]** Add a Flat Glyph Companion set for tiny controls and dense settings lists.
- [ ] **135 [P1]** Add a wallpaper crop engine for portrait, 16:9, 16:10 and expanded tablet aspect ratios.
- [ ] **136 [P1]** Preserve subject focal points and reserve calm dark space behind text and widgets.
- [ ] **137 [P1]** Mark the current 1920x1080 city wallpapers as Full HD, not native 4K.
- [ ] **138 [P2]** Create true 3840x2160 master wallpapers only when new source art is authored at that size.
- [ ] **139 [P1]** Add portrait and landscape crop previews for each wallpaper.
- [ ] **140 [P1]** Add per-theme text contrast checks against representative desktop backgrounds.
- [ ] **141 [P1]** Add visual regression screenshots for each material preset and icon family.
- [ ] **142 [P1]** Add an asset contact sheet generator to the project tooling.
- [ ] **143 [P1]** Add a package inspector showing asset count, sizes, version, hashes and license notes.
- [ ] **144 [P1]** Support importing custom user-authored icons through SAF into a private theme workspace.
- [ ] **145 [P1]** Support exporting a theme package without exposing unrelated app-private files.
- [ ] **146 [P1]** Add an asset cache with bounded memory and deterministic eviction.
- [ ] **147 [P1]** Add background predecode for only the icons visible on the current desktop page.
- [ ] **148 [P1]** Add an asset test that every app catalog entry resolves to a valid icon or safe fallback.
- [ ] **149 [P1]** Add edge and alpha-premultiplication checks across supported rendering surfaces to prevent dark fringes and halo artifacts.
- [ ] **150 [P1]** Add screenshot comparison presets for light, dark and high-contrast wallpapers so the same glass material remains legible.

### 04. Two-stage bubble motion, touch response, sound & haptics (151-200)

- [ ] **151 [P0]** Formalize two separate animation stages: one-time Load Reveal and user-triggered Interaction Response.
- [ ] **152 [P0]** Add a one-shot bubble reveal when the desktop first becomes visible after app launch.
- [ ] **153 [P1]** Fade and scale each bubble into place with a restrained stagger by row or folder group.
- [ ] **154 [P1]** Sweep a broad specular highlight across each bubble during the one-time reveal.
- [ ] **155 [P1]** Add a brief rim-refraction color shift during reveal, then let it settle into a static material state.
- [ ] **156 [P0]** Do not run a continuous idle shimmer, pulse or spin after the reveal finishes.
- [ ] **157 [P1]** Persist or cache the reveal-completed state so returning to the desktop does not replay every time unexpectedly.
- [ ] **158 [P1]** Offer a replay-intro command for users who want to see the startup presentation again.
- [ ] **159 [P0]** Keep the current single-tap 360-degree coin spin and sheen behavior as the Interaction Response baseline.
- [ ] **160 [P1]** Make the tap response visually different from the Load Reveal in direction, timing and highlight path.
- [ ] **161 [P1]** Add a short tactile compression and rebound before the secondary highlight travels around the sphere.
- [ ] **162 [P1]** Keep the glyph readable during spin by limiting distortion and perspective depth.
- [ ] **163 [P1]** Add a folder-open response that expands the parent orb and reveals child coinlets.
- [ ] **164 [P1]** Add a folder-close response that contracts child coinlets back into the parent sphere.
- [ ] **165 [P1]** Preserve the current double-tap route to a floating window, but clarify the gesture in the UI.
- [ ] **166 [P1]** Preserve the current long-press options menu for open, float, regenerate, pin, move and remove actions.
- [ ] **167 [P1]** Prevent single-tap and double-tap callbacks from both firing for one gesture.
- [ ] **168 [P1]** Give drag/reorder its own motion profile distinct from tap activation.
- [ ] **169 [P1]** Add a gentle spring settle when a bubble is dropped into a new grid position.
- [ ] **170 [P1]** Add a short focus highlight when keyboard or pointer navigation selects an icon.
- [ ] **171 [P1]** Add reduced-motion mode that replaces rotations with opacity and outline changes.
- [ ] **172 [P1]** Disable nonessential reveal motion under low-resource or severe-thermal conditions.
- [ ] **173 [P1]** Make animation duration configurable with Off, Reduced, Standard and Showcase presets.
- [ ] **174 [P1]** Keep animations within a measured frame budget on the Galaxy A53 5G.
- [ ] **175 [P1]** Add tests for animation-state completion, cancellation and screen-lifecycle interruption.
- [ ] **176 [P1]** Route all icon sound events through the existing QAZ audio engine rather than ad hoc players.
- [ ] **177 [P1]** Define separate audio cues for desktop reveal, single tap, double tap, folder open, folder close and drag drop.
- [ ] **178 [P1]** Define separate sounds for terminal focus, command error, file save, model ready and power-profile change.
- [ ] **179 [P1]** Keep startup chime, companion chirp and media playback channels independently controllable.
- [ ] **180 [P1]** Add per-event sound enable/disable settings.
- [ ] **181 [P1]** Add master volume and sound-theme selection with a real mute state.
- [ ] **182 [P1]** Add a quiet mode that suppresses UI sound without affecting media playback.
- [ ] **183 [P1]** Add audio focus handling so UI sounds do not interrupt calls or other apps unexpectedly.
- [ ] **184 [P1]** Add a cooldown/debounce rule to prevent repeated taps from producing harsh overlapping audio.
- [ ] **185 [P1]** Normalize cue loudness so the error sound is not startlingly louder than the normal click.
- [ ] **186 [P1]** Add optional short haptic feedback for tap, folder open and successful save.
- [ ] **187 [P1]** Keep haptics disabled when the device does not expose a supported vibrator capability.
- [ ] **188 [P1]** Add separate audio themes for Cyber Synth, Retro Chime and Stealth Low while retaining current engine presets.
- [ ] **189 [P1]** Add a sound-preview screen with a stop button and volume preview.
- [ ] **190 [P1]** Add a silent boot option and a first-run sound preference prompt.
- [ ] **191 [P1]** Add tests proving mute blocks UI cues without muting SkullGems media playback.
- [ ] **192 [P1]** Add a sound event registry so each module uses consistent semantic event IDs.
- [ ] **193 [P1]** Add a motion event registry so animation semantics are shared across screens.
- [ ] **194 [P1]** Add a developer overlay for inspecting animation state and frame duration.
- [ ] **195 [P1]** Add a diagnostics switch to record dropped frames during visual effects.
- [ ] **196 [P1]** Add a screen-reader announcement after folder open and app launch rather than relying on animation alone.
- [ ] **197 [P1]** Ensure the static resting bubble remains attractive and readable with all motion disabled.
- [ ] **198 [P1]** Start Load Reveal only after the desktop content and visible icon assets are ready, preventing a flash of empty shells.
- [ ] **199 [P1]** Bound simultaneous reveal animations so a densely populated desktop cannot create a burst of concurrent work.
- [ ] **200 [P1]** Respect the Android system animator-duration setting and complete instantly when the user disables system animations.

### 05. Animated emoticons, stickers, reactions & companion expression (201-250)

- [ ] **201 [P0]** Treat the current 24-item QAZ emoticon catalog as the baseline pack, not as a missing feature.
- [ ] **202 [P0]** Keep the existing custom-drawn Canvas glyphs as a lightweight static fallback.
- [ ] **203 [P1]** Add a sticker animation state model with Idle, Tap, Send, Receive and React states.
- [ ] **204 [P1]** Make Idle a still frame rather than a permanent looping animation.
- [ ] **205 [P1]** Play a one-shot expressive animation only when the sticker is tapped or invoked by a message event.
- [ ] **206 [P1]** Give the Tap animation a different pose or light effect from the initial sticker reveal.
- [ ] **207 [P1]** Add distinct secondary animations for message sent, message received and reaction selected.
- [ ] **208 [P1]** Use short, low-cost animation sequences instead of high-frame-count full-screen effects.
- [ ] **209 [P1]** Add optional sound cues to selected stickers and keep sounds off by default in quiet mode.
- [ ] **210 [P1]** Add a no-sound mode for stickers and reactions.
- [ ] **211 [P1]** Preserve readable kaomoji/text equivalents for every graphic sticker.
- [ ] **212 [P1]** Add TalkBack labels that identify sticker name and action.
- [ ] **213 [P1]** Add a tap-to-preview interaction in the sticker picker before sending.
- [ ] **214 [P1]** Add a copy-kaomoji action independent of sending the sticker.
- [ ] **215 [P1]** Add favorites and recently used sticker groups.
- [ ] **216 [P1]** Add search by sticker name, mood, category and keyword.
- [ ] **217 [P1]** Keep category filters for All, Mood, Dev, Media and System.
- [ ] **218 [P1]** Add a custom-pack manifest with ID, label, version, license and sticker entries.
- [ ] **219 [P1]** Add a user sticker creator using simple vector shapes and palette controls.
- [ ] **220 [P1]** Add import/export for user-authored sticker packs.
- [ ] **221 [P1]** Validate custom sticker dimensions, frame count and file size before import.
- [ ] **222 [P1]** Reject executable content in sticker packages.
- [ ] **223 [P1]** Add per-sticker animation speed and intensity presets.
- [ ] **224 [P1]** Add a reduced-motion static replacement for every animated sticker.
- [ ] **225 [P1]** Add small-size previews to ensure facial/glyph features remain readable.
- [ ] **226 [P1]** Add a unified sticker material that matches the glass bubble and enamel pin visual language.
- [ ] **227 [P1]** Add original QAZ pin-badge variants with distinct rim, inner enamel and central glyph.
- [ ] **228 [P1]** Use the TWEWY pin collection reference only for broad collectible-pin layout cues, not copied characters, logos or artwork.
- [ ] **229 [P1]** Add message reaction animation when a reaction is selected.
- [ ] **230 [P1]** Add a compact reaction summary that does not expand every message bubble.
- [ ] **231 [P1]** Add optional sticker sets for QAZ Companion moods and system states.
- [ ] **232 [P1]** Add a controlled expression map from companion state to an available original sticker.
- [ ] **233 [P1]** Keep AI-generated or inferred mood labels transparent and user-overridable.
- [ ] **234 [P1]** Do not infer sensitive personal traits from message content to select expressions.
- [ ] **235 [P1]** Add a neutral expression fallback when a sticker or asset fails to load.
- [ ] **236 [P1]** Add a message composer preview showing the final sticker size and caption.
- [ ] **237 [P1]** Add sticker alt text to Markdown chat exports.
- [ ] **238 [P1]** Add sticker ID and pack version to persisted messages for stable history rendering.
- [ ] **239 [P1]** Add a migration path when a user deletes or replaces a custom sticker pack.
- [ ] **240 [P1]** Add a per-channel setting to allow or suppress animated stickers.
- [ ] **241 [P1]** Add a performance cap on simultaneous animated stickers in the visible viewport.
- [ ] **242 [P1]** Pause off-screen sticker animations immediately.
- [ ] **243 [P1]** Pause sticker animation when the app is backgrounded.
- [ ] **244 [P1]** Add tests for send, receive, reaction, replay and restored-message states.
- [ ] **245 [P1]** Add deterministic frame/state snapshots for the 24 built-in stickers.
- [ ] **246 [P1]** Add a QAZ Companion expression strip with tap-to-trigger actions.
- [ ] **247 [P2]** Add optional collectible sticker unlocks tied to app milestones without gating core functionality.
- [ ] **248 [P1]** Add a sticker asset audit for alpha, contrast, resolution and file size.
- [ ] **249 [P1]** Add a pack attribution screen for bundled and user-imported art.
- [ ] **250 [P1]** Add a safe reset action that restores the original 24 sticker definitions.

### 06. Offline AI, GGUF runtime integration & QAZ Companion (251-300)

- [ ] **251 [P0]** Label model import, model inspection, model registration and model inference as separate states in the UI.
- [ ] **252 [P0]** Replace the ambiguous Loaded label with Indexed, Runtime Ready, Loading, Generating, Unavailable and Error states.
- [ ] **253 [P0]** Document that the current inspector recognizes model formats but does not execute GGUF weights itself.
- [ ] **254 [P0]** Select one first supported on-device inference path and make GGUF the initial validation target.
- [ ] **255 [P1]** Define a QAZ-owned LocalInferenceRuntime interface independent of the Compose UI.
- [ ] **256 [P1]** Add a runtime adapter that owns model open, close, tokenization, generation and cancellation.
- [ ] **257 [P1]** Integrate an on-device inference engine as a linked app dependency rather than loading arbitrary native binaries at runtime.
- [ ] **258 [P0]** Verify that the chosen runtime supports the model architecture, quantization and GGUF version before advertising compatibility.
- [ ] **259 [P1]** Keep other inspected formats marked as metadata-only until their matching inference runtime is integrated.
- [ ] **260 [P1]** Build a runtime capability table for GGUF, GGML, TFLite/LiteRT, ONNX, PTE and JSON persona files.
- [ ] **261 [P1]** Add a model compatibility report containing architecture, tokenizer, quantization, context length and runtime support.
- [ ] **262 [P0]** Add a small known-good test model profile for end-to-end inference validation.
- [ ] **263 [P0]** Test the user's Phi-3 Mini GGUF only after the runtime's supported architecture and quantization are confirmed.
- [ ] **264 [P1]** Add model size, free-memory and estimated runtime-memory checks before loading.
- [ ] **265 [P1]** Show a clear warning when model file size is not a reliable estimate of RAM requirement.
- [ ] **266 [P1]** Add an explicit load/unload control so models do not remain resident without user intent.
- [ ] **267 [P1]** Add an automatic unload option after idle time or when memory pressure becomes high.
- [ ] **268 [P1]** Add a generation cancellation button and a bounded shutdown timeout.
- [ ] **269 [P1]** Stream generated tokens to the chat interface without blocking desktop navigation.
- [ ] **270 [P1]** Add a generation progress indicator with tokens-per-second and elapsed time when measurable.
- [ ] **271 [P1]** Add configurable context length within the model/runtime's supported range.
- [ ] **272 [P1]** Add temperature, top-p and repeat-penalty controls with safe defaults.
- [ ] **273 [P1]** Add stop sequences and max output token limits.
- [ ] **274 [P1]** Add tokenizer and chat-template compatibility tests for each supported model family.
- [ ] **275 [P1]** Read model-provided chat templates only after parsing and validation; never execute template content as code.
- [ ] **276 [P1]** Separate model weights, tokenizer assets, persona prompts, rule packs and user memory into different records.
- [ ] **277 [P1]** Keep Vera Bishop and QAZ persona definitions versioned and independent from model weights.
- [ ] **278 [P1]** Add a versioned persona prompt builder with transparent system/context sections.
- [ ] **279 [P1]** Add a context budget meter showing how much history and system context is sent to the model.
- [ ] **280 [P1]** Let users choose which device telemetry fields may enter companion context.
- [ ] **281 [P0]** Default to no network and no cloud inference for the offline AI mode.
- [ ] **282 [P1]** Keep loopback HTTP inference as an optional, clearly labeled external-local-service route.
- [ ] **283 [P1]** Validate loopback endpoints, ports, response size, timeouts and API shape before connecting.
- [ ] **284 [P1]** Make network fallback opt-in and never silently route a failed offline request to a remote service.
- [ ] **285 [P1]** Identify deterministic rule-based NPC replies clearly when no inference runtime is active.
- [ ] **286 [P1]** Add a startup self-test that verifies runtime library availability without loading the full model.
- [ ] **287 [P1]** Add a model load self-test that performs a short known prompt and checks nonempty generated output.
- [ ] **288 [P0]** Add an airplane-mode test proving a loaded local model continues to generate without internet.
- [ ] **289 [P1]** Add an inference log that records performance and errors without saving full prompts by default.
- [ ] **290 [P1]** Add a user-controlled toggle for local conversation history retention.
- [ ] **291 [P1]** Add encrypted-at-rest chat storage only after documenting key recovery and backup trade-offs.
- [ ] **292 [P1]** Add a local document index with explicit file selection and bounded retrieval for offline reference.
- [ ] **293 [P1]** Add source citations or file/page references when Companion answers from imported local documents.
- [ ] **294 [P1]** Add a model registry screen for active, indexed, unsupported and archived models.
- [ ] **295 [P1]** Add resumable and cancellable SAF model staging with sufficient-space checks.
- [ ] **296 [P1]** Prevent duplicate full model copies when an existing SAF URI can be read safely.
- [ ] **297 [P1]** Add a model integrity recheck before load and after an interrupted copy.
- [ ] **298 [P1]** Add model license/provenance notes and user-facing acceptance before import.
- [ ] **299 [P1]** Add thermal/battery-aware generation throttling and an explicit user override.
- [ ] **300 [P1]** Add regression prompts for identity consistency, factuality, refusal behavior and offline operation.

### 07. Terminal, language framework, editor & development workbench (301-350)

- [ ] **301 [P0]** Preserve the QAZ-owned terminal implementation and Android /system/bin/sh boundary.
- [ ] **302 [P0]** Label the Android shell as /system/bin/sh and do not market it as GNU Bash or a full Linux distribution.
- [ ] **303 [P0]** Complete native C++20/JNI PTY compilation and live create/read/write/resize/stop tests on ARM64.
- [ ] **304 [P1]** Verify the Kotlin fallback behaves honestly when the native PTY library is unavailable.
- [ ] **305 [P1]** Add PTY process ownership and cleanup tests for app close, force-stop and process recreation.
- [ ] **306 [P1]** Add full cursor-position, erase-line, erase-screen and alternate-screen terminal control support.
- [ ] **307 [P1]** Expand ANSI/VT parsing beyond the current transcript-oriented rendering subset.
- [ ] **308 [P1]** Add scrolling regions, cursor visibility and terminal resize regression tests.
- [ ] **309 [P1]** Add tests for wide Unicode, combining marks, emoji sequences and split UTF-8 input.
- [ ] **310 [P1]** Add configurable scrollback with a memory cap per terminal session.
- [ ] **311 [P1]** Add searchable terminal history per tab.
- [ ] **312 [P1]** Add safe session export with secrets redaction preview.
- [ ] **313 [P1]** Add native QAZ split-pane session management independent of external multiplexers.
- [ ] **314 [P1]** Add session labels, working-directory display and quick tab restore.
- [ ] **315 [P1]** Add physical keyboard shortcuts with a visible keymap reference.
- [ ] **316 [P1]** Add a customizable programmer keyboard row for phone touch input.
- [ ] **317 [P1]** Add optional swipe cursor control and hardware arrow-key handling.
- [ ] **318 [P1]** Add clipboard paste confirmation for multiline commands.
- [ ] **319 [P1]** Add a command safety preview for destructive built-ins.
- [ ] **320 [P1]** Add shell command documentation that distinguishes platform commands from QAZ built-ins.
- [ ] **321 [P1]** Add a capability probe that reports which commands and interpreters are truly available.
- [ ] **322 [P1]** Expand the QAZ Python interpreter only through documented, tested language features.
- [ ] **323 [P0]** Label PythonContainerEngine as a QAZ Python-compatible interpreter unless full CPython is actually bundled.
- [ ] **324 [P1]** Add Python conformance tests for syntax, built-ins, exceptions, data types and standard-library modules.
- [ ] **325 [P1]** Add a Python package capability report and avoid claiming unsupported third-party packages.
- [ ] **326 [P1]** Add bounded execution time, recursion, memory and output budgets to Python scripts.
- [ ] **327 [P1]** Add script cancellation and clear interpreter state after abnormal termination.
- [ ] **328 [P1]** Add Python file and workspace import/export helpers.
- [ ] **329 [P1]** Add a C++ language adapter with explicit compiler/runtime availability status.
- [ ] **330 [P1]** Add Kotlin source highlighting and a clear build/run capability boundary.
- [ ] **331 [P1]** Add JSON, YAML, XML, Markdown, shell and Kotlin syntax highlighting to Vim.
- [ ] **332 [P1]** Add code completion that uses local project symbols without requiring a cloud service.
- [ ] **333 [P1]** Add a project tree panel with file search, symbol search and recent files.
- [ ] **334 [P1]** Add safe multi-file editing and unsaved-change indicators.
- [ ] **335 [P1]** Add Vim recovery files and crash-safe save behavior.
- [ ] **336 [P1]** Add editor split views and quick file switching.
- [ ] **337 [P1]** Add integrated diff preview before applying generated or imported patches.
- [ ] **338 [P1]** Add a project task runner with explicit command, working directory and isolation tier.
- [ ] **339 [P1]** Add build/test command presets that users can inspect and edit.
- [ ] **340 [P1]** Add a lightweight language adapter registry with declared capabilities and permissions.
- [ ] **341 [P1]** Add a diagnostics panel for PTY, Python, C++, Vim, X11 and package-manager status.
- [ ] **342 [P1]** Add package install transaction preview, hash verification and rollback.
- [ ] **343 [P1]** Add offline documentation for every included QAZ command.
- [ ] **344 [P1]** Add an in-app source browser for the QAZ project mirror, separated from installed executable code.
- [ ] **345 [P1]** Let the user edit source snapshots and create patch sets inside the app workspace.
- [ ] **346 [P0]** Do not permit the installed app to rewrite its executable code or silently replace its own APK.
- [ ] **347 [P1]** Export a reviewed source patch or project archive for a normal external build/install workflow.
- [ ] **348 [P1]** Add a test matrix showing which language features work on the phone and which require a host build environment.
- [ ] **349 [P1]** Add an integrated beginner-to-advanced terminal lesson path with runnable offline examples.
- [ ] **350 [P1]** Show a per-language capability badge that distinguishes syntax support, editing, execution and native build support.

### 08. Files, app library, SAF, project mirror & extension boundaries (351-400)

- [ ] **351 [P0]** Preserve the current dual-view file architecture: private tier workspace plus explicit SAF documents.
- [ ] **352 [P0]** Show the exact active storage boundary in every file picker and operation dialog.
- [ ] **353 [P1]** Add a persistent SAF permission status panel with reselect/revoke recovery instructions.
- [ ] **354 [P1]** Add a mount health check when a SAF provider moves, disconnects or revokes access.
- [ ] **355 [P1]** Add batch select, copy, move, rename and delete with confirmation and undo.
- [ ] **356 [P1]** Add a queue with progress, cancel and retry for large SAF transfers.
- [ ] **357 [P1]** Add overwrite, keep-both and skip conflict options for every cross-volume copy.
- [ ] **358 [P1]** Add streaming checksum verification for large files.
- [ ] **359 [P1]** Add a file history panel showing recent operations and their source/destination tiers.
- [ ] **360 [P1]** Add soft-delete/trash within QAZ-managed storage with explicit retention rules.
- [ ] **361 [P1]** Add archive creation and extraction with entry count, decompressed size and path traversal limits.
- [ ] **362 [P1]** Add safe image, audio, video, text and document previews with file-size ceilings.
- [ ] **363 [P1]** Add a bounded log tail viewer for large terminal and app diagnostic files.
- [ ] **364 [P1]** Add syntax-aware JSON, XML, YAML and Markdown previews.
- [ ] **365 [P1]** Add hex/ASCII read-only preview for unknown binary files.
- [ ] **366 [P1]** Add bookmarks for frequently used folders and SAF locations.
- [ ] **367 [P1]** Add open-terminal-here with the selected tier and directory clearly shown.
- [ ] **368 [P1]** Add drag-and-drop file transfer in landscape dual-pane mode.
- [ ] **369 [P1]** Add file-type filters and hidden-file display controls.
- [ ] **370 [P1]** Add folder-size calculation as a cancellable background operation.
- [ ] **371 [P1]** Add quota alerts for each private tier without promising control over Android shared storage.
- [ ] **372 [P1]** Add a portable workspace snapshot format with manifest, hashes and version metadata.
- [ ] **373 [P1]** Add restore preview that lists every file before modifying the workspace.
- [ ] **374 [P1]** Add backup/restore for desktop folders, icon positions, theme settings and app preferences.
- [ ] **375 [P1]** Add Room export/import with schema-version validation and no silent overwrite.
- [ ] **376 [P0]** Create an in-app QAZ project mirror containing a read-only baseline of the app's source tree.
- [ ] **377 [P1]** Add a separate editable working copy for user source edits and experiments.
- [ ] **378 [P1]** Compare the editable working copy against the baseline with file-level diffs.
- [ ] **379 [P1]** Add a patch staging area that records changed files, author notes and intended target version.
- [ ] **380 [P1]** Add source-tree search across file paths and content.
- [ ] **381 [P1]** Add safe preview for Gradle, Kotlin, C++, XML, JSON and Markdown source files.
- [ ] **382 [P1]** Add a project integrity report comparing known files against the imported source manifest.
- [ ] **383 [P1]** Add an export action for the full project mirror or selected subfolders.
- [ ] **384 [P1]** Add an export action for a patch-only bundle with a patch manifest.
- [ ] **385 [P0]** State clearly that editing the project mirror does not alter the installed APK.
- [ ] **386 [P0]** Keep rebuilding and installing an updated APK in an explicit, reviewed external build step unless a supported build toolchain is deliberately added.
- [ ] **387 [P1]** Add an app library with installed, available, pinned and hidden states.
- [ ] **388 [P1]** Group apps by capability and keep Android intent shortcuts separate from QAZ-native modules.
- [ ] **389 [P1]** Add shortcut validation for allowed intent schemes before saving a target.
- [ ] **390 [P1]** Add an app-launch error state with a clear fallback route back to desktop.
- [ ] **391 [P1]** Add a package source/provenance screen for bundled and imported tools.
- [ ] **392 [P1]** Add a typed plugin capability manifest with explicit storage, UI and command scopes.
- [ ] **393 [P0]** Keep plugins declarative or QAZ-owned; do not dynamically load arbitrary external executable code.
- [ ] **394 [P1]** Add plugin signature/hash verification and capability review before enabling a plugin.
- [ ] **395 [P1]** Add plugin disable, reset and rollback actions with persisted state.
- [ ] **396 [P1]** Add a plugin event log showing what the plugin requested and what QAZ allowed.
- [ ] **397 [P1]** Add tests for SAF revocation, folder rename, concurrent edits and provider errors.
- [ ] **398 [P1]** Add tests for archive traversal, zip bombs, oversized previews and interrupted export.
- [ ] **399 [P1]** Add a full workspace backup recovery drill using a clean installation profile.
- [ ] **400 [P1]** Add an import preflight that validates archive manifest, duplicate paths and expected file count before extraction.

### 09. Performance, power, telemetry, accessibility & device adaptation (401-450)

- [ ] **401 [P0]** Make device capability detection the source of layout and workload decisions rather than hard-coded phone assumptions.
- [ ] **402 [P1]** Profile the app on the Galaxy A53 5G before selecting default animation and visualizer quality.
- [ ] **403 [P1]** Add adaptive rendering presets for Low Resource, Balanced and High Fidelity.
- [ ] **404 [P1]** Cache only visible desktop icons and release off-screen image resources promptly.
- [ ] **405 [P1]** Share decoded icon assets across repeated desktop and folder previews.
- [ ] **406 [P1]** Reduce overdraw in translucent panels and stacked glass surfaces.
- [ ] **407 [P1]** Use backdrop blur only where the Android version and GPU path can support it smoothly.
- [ ] **408 [P1]** Fall back to translucent gradients when live blur is too expensive or unsupported.
- [ ] **409 [P1]** Add frame-time telemetry for the desktop, folder open, boot reveal and media visualizer.
- [ ] **410 [P1]** Add a dropped-frame counter to the developer HUD.
- [ ] **411 [P1]** Add adaptive frame-rate targets for motion effects.
- [ ] **412 [P1]** Pause off-screen animations and dispose their coroutines when a screen closes.
- [ ] **413 [P1]** Throttle media visualizers when battery saver or thermal state requires it.
- [ ] **414 [P1]** Reduce model generation throughput or pause inference when the device reports severe thermal pressure.
- [ ] **415 [P1]** Add a memory budget for icon cache, terminal scrollback, media buffers and AI model context.
- [ ] **416 [P1]** Show the reason when a module is reduced or unavailable due to memory limits.
- [ ] **417 [P1]** Add a pre-load memory advisory for large models and media files.
- [ ] **418 [P1]** Keep memory and storage telemetry nullable and show Unavailable instead of fabricated zero values.
- [ ] **419 [P1]** Add a device capability page with Android version, ABI, display and runtime feature support.
- [ ] **420 [P1]** Add a battery/thermal history view with bounded local retention.
- [ ] **421 [P1]** Add app-local power presets that only adjust QAZ's own workload.
- [ ] **422 [P0]** Do not claim QAZ can set CPU governors, kill other apps or control system power policies without privileged APIs.
- [ ] **423 [P1]** Add automatic low-resource preset selection with user override and visible explanation.
- [ ] **424 [P1]** Add an idle refresh schedule for nonessential telemetry.
- [ ] **425 [P1]** Add a setting to reduce telemetry polling while the terminal is in the background.
- [ ] **426 [P1]** Add a storage pressure warning before model import, archive extraction or snapshot restore.
- [ ] **427 [P1]** Add optional external storage selection through SAF for user-owned workspaces.
- [ ] **428 [P1]** Add a display mode summary for compact, medium and expanded layouts.
- [ ] **429 [P1]** Test foldable and resizable windows where the Android host supports them.
- [ ] **430 [P1]** Test 60 Hz and high-refresh displays without forcing a device-wide refresh setting.
- [ ] **431 [P1]** Add a one-handed layout mode for the primary navigation and terminal toolbar.
- [ ] **432 [P1]** Add adjustable terminal font, line spacing and contrast.
- [ ] **433 [P1]** Add color-blind-safe status indicators using shape and text as well as color.
- [ ] **434 [P1]** Add a high-contrast icon mode with lower glow and stronger glyph edges.
- [ ] **435 [P1]** Add a reduce-transparency setting for users who need more legible panels.
- [ ] **436 [P1]** Add an accessibility scale check for icon labels, buttons and contextual menus.
- [ ] **437 [P1]** Add keyboard focus traversal and visible focus rings across desktop and dialogs.
- [ ] **438 [P1]** Add haptic control and an explicit no-haptics default.
- [ ] **439 [P1]** Add a local status summary that can be copied without exposing private file names.
- [ ] **440 [P1]** Add a live workload card showing which QAZ modules currently use CPU, memory and audio.
- [ ] **441 [P1]** Add a safe background-work policy and avoid persistent services without a clear user task.
- [ ] **442 [P1]** Add a thermal event test that verifies the visualizer and bubble motion scale down.
- [ ] **443 [P1]** Add a low-battery test that verifies model load and large archive operations warn before starting.
- [ ] **444 [P1]** Add a long-session test for memory growth, PTY leaks and audio resource leaks.
- [ ] **445 [P1]** Add a device matrix for Samsung One UI and baseline Android emulator behavior.
- [ ] **446 [P1]** Add adaptive screenshot comparisons at multiple screen densities and font scales.
- [ ] **447 [P1]** Add performance acceptance thresholds with measured evidence for each supported device class.
- [ ] **448 [P1]** Add a settings explanation for every power feature, including what it cannot control.
- [ ] **449 [P1]** Keep every performance mode reversible without deleting user data or changing the workspace layout.
- [ ] **450 [P1]** React immediately to thermal-status callbacks when available, with a safe periodic-poll fallback on devices that do not expose them.

### 10. Security, privacy, verification, release & long-term maintenance (451-500)

- [ ] **451 [P0]** Keep the four logical tiers clearly identified as app-level isolation, not separate Android users or a hypervisor.
- [ ] **452 [P0]** Verify all cross-tier file operations against canonical paths and an explicit allowlist.
- [ ] **453 [P0]** Add fuzz tests for traversal strings, encoded separators, symlink escapes and prefix-boundary mistakes.
- [ ] **454 [P0]** Fail closed whenever the tier policy cannot determine whether an operation is allowed.
- [ ] **455 [P1]** Add an audit trail for tier changes, SAF exports, model imports and plugin enablement.
- [ ] **456 [P1]** Add a user-facing explanation before exporting private workspace data outside the app.
- [ ] **457 [P1]** Keep Android shared storage access limited to explicit SAF grants and system pickers.
- [ ] **458 [P0]** Re-audit the manifest for broad storage and package enumeration permissions at every release.
- [ ] **459 [P1]** Review INTERNET usage and provide a clear offline-only operation mode.
- [ ] **460 [P1]** Restrict local inference bridge requests to loopback addresses unless the user explicitly opts into a different design.
- [ ] **461 [P1]** Validate loopback URLs against scheme, host, port and redirect policy.
- [ ] **462 [P1]** Add response size, time and parsing limits for local model server requests.
- [ ] **463 [P1]** Never silently fall back from offline mode to a remote inference endpoint.
- [ ] **464 [P1]** Mark all external files, imported model metadata and plugin manifests as untrusted input.
- [ ] **465 [P1]** Harden model parsers against oversized metadata, malformed lengths and deeply nested structures.
- [ ] **466 [P1]** Add parser fuzz tests for GGUF, TFLite, ONNX, JSON and archive metadata.
- [ ] **467 [P1]** Never interpret model weights, chat templates or JSON rule files as executable code.
- [ ] **468 [P0]** Do not dynamically load arbitrary .so, .dex or .jar files from user storage.
- [ ] **469 [P1]** Review bundled native libraries for ABI coverage, license compatibility and known security advisories.
- [ ] **470 [P1]** Verify cryptographic hashes before applying app updates or theme packages.
- [ ] **471 [P1]** Add secure local backup options with clear export and restore key handling.
- [ ] **472 [P1]** Redact tokens, passwords and private paths from terminal exports by default.
- [ ] **473 [P1]** Give the user control over companion memory, chat retention and telemetry context.
- [ ] **474 [P1]** Add delete-all-local-AI-data and delete-selected-model actions with explicit confirmation.
- [ ] **475 [P1]** Add a privacy screen listing stored data, storage location and retention behavior.
- [ ] **476 [P1]** Add an offline capability matrix showing what works with all networks disabled.
- [ ] **477 [P1]** Add regression tests for app startup, folder grouping, icon reveal and tap animation.
- [ ] **478 [P1]** Add tests proving tap animations differ from the one-shot intro state.
- [ ] **479 [P1]** Add tests for audio mute, per-event cues and media audio focus.
- [ ] **480 [P1]** Add tests for sticker static fallback and event-triggered animation only.
- [ ] **481 [P0]** Add an end-to-end offline model test that imports, loads and generates a response without network access.
- [ ] **482 [P1]** Add a negative model test proving an indexed file is not shown as inference-ready without a runtime.
- [ ] **483 [P1]** Add a QAZ Companion regression suite for persona prompts, context limits and deterministic fallback labels.
- [ ] **484 [P1]** Add terminal integration tests for PTY lifecycle, ANSI control, Unicode and session restore.
- [ ] **485 [P1]** Add file integration tests for SAF revoke, copy cancel, conflicts and checksums.
- [ ] **486 [P1]** Add desktop integration tests for page switching, folders, drag/drop and restore.
- [ ] **487 [P1]** Add accessibility tests for TalkBack labels, large text and reduced motion.
- [ ] **488 [P1]** Add thermal/battery tests for reduced visual effects and inference pause behavior.
- [ ] **489 [P0]** Require a physical-device smoke pass before calling a release candidate device-ready.
- [ ] **490 [P0]** Inspect the signed APK and permissions before distribution.
- [ ] **491 [P1]** Publish a release manifest containing version, hash, ABIs, API range and known limitations.
- [ ] **492 [P1]** Maintain a migration guide from the earlier v0.3.2 handoff and v7-v10 records.
- [ ] **493 [P1]** Archive superseded roadmaps instead of deleting historical project decisions.
- [ ] **494 [P1]** Keep the old 520-item backlog as a historical source and map completed/obsolete items into this refreshed 500-item plan.
- [ ] **495 [P1]** Add a support bundle that includes version and diagnostics but excludes model weights and chat history by default.
- [ ] **496 [P1]** Add a known-issues page distinguishing source presence from runtime verification.
- [ ] **497 [P1]** Add a recovery guide for failed PTY initialization, missing native library and revoked SAF permissions.
- [ ] **498 [P1]** Add a model troubleshooting guide that separates import, inspection, staging, runtime load and generation.
- [ ] **499 [P0]** Keep the no-Termux/no-tmux and no-root rules in the release acceptance checklist.
- [ ] **500 [P0]** Freeze the roadmap only after the 500 items are mapped to owners, dependencies and verified status.

## Release acceptance gates

- [ ] Clean Gradle build and unit tests pass for the exact release commit.
- [ ] Native PTY path compiles and runs on a physical ARM64 device, or the Kotlin fallback is explicitly selected and tested.
- [ ] No prohibited Termux/tmux bindings, root requirement or broad-storage permission exists.
- [ ] Desktop folder model and icon order survive database migration and app restart.
- [ ] Load Reveal runs once, stops, and leaves a static resting state; the tap response is visibly distinct.
- [ ] Mute/reduced-motion/low-resource options work without breaking core navigation.
- [ ] Offline model import, load and generation all work with network disabled for the supported model profile.
- [ ] Unsupported model formats are marked metadata-only, not inference-ready.
- [ ] SAF revoke, file conflict, interrupted copy and backup restore paths are tested.
- [ ] TalkBack, large text, reduce motion and one-handed phone layout are smoke-tested.
- [ ] APK metadata, permissions, ABIs, signatures, hashes and known limitations are recorded.
- [ ] Physical-device acceptance record exists for the Galaxy A53 5G before device-ready claims are made.

## Source map for future work

| Concern | Existing source locations |
|---|---|
| Desktop shell / layout | `ui/DesktopShellScreen.kt`, `ui/QazDesktopRoot.kt`, `ui/AndroidPortraitModeLayout.kt`, `ui/LinuxDesktopModeLayout.kt`, `ui/WorkspaceManager.kt` |
| Coin icon animation | `ui/QazVitaCoinIcons.kt`, `model/QazDynamicCoinIconGenerator.kt` |
| Boot optical sequence | `ui/StitchReaperBootOverlay.kt` |
| Emoticons / messages | `ui/QazEmoticonPack.kt`, `ui/MessengerScreen.kt`, `messenger/QazMessengerStore.kt` |
| Audio / media | `core/QazAudioEngine.kt`, `engines/QazMediaEngine.kt`, `engines/QazSynthTrackRenderer.kt`, `ui/SkullGemsVisualizer.kt` |
| Offline model bridge | `companion/LocalLlmBridge.kt`, `companion/OfflineModelInspector.kt`, `viewmodel/QazCompanionCoordinator.kt`, `ui/QazCompanionOverlay.kt` |
| Terminal / PTY | `terminal/QazPtySession.kt`, `terminal/AnsiTextParser.kt`, `cpp/qaz_pty_core.cpp`, `cpp/qaz_pty_jni.cpp` |
| Data / migrations | `data/QazDatabase.kt`, `data/QazEntities.kt`, `data/QazPreferencesRepository.kt` |
| Files / isolation | `data/WorkspaceStore.kt`, `core/IsolationPolicyGuard.kt`, `ui/DualFilesScreen.kt` |
| Telemetry / power | `telemetry/DeviceTelemetryRepository.kt`, `telemetry/DeviceSnapshot.kt`, `power/PowerPolicy.kt`, `ui/PowerManagerScreen.kt` |
| Build / manifest | `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `gradle/libs.versions.toml` |

## Archive records inspected

- `docs/MASTER_PLAN.md` - v7.0 / Phase 6.0 architecture and earlier status summary.
- `docs/CHANGELOG.md` - Phase 6.1 through Phase 6.5 change history, newest listed version 10.0.
- `docs/FUTURE_UPGRADES_500.md` - historical 520-item backlog, not a 500-item count despite the filename.
- `.aistudio/artifacts/brain/.../implementation_plan.md` - earlier product, UI and technical design decisions.
- `public/assets/aistudio/00_READ_FIRST...`, `01_MASTER_PLAN...`, `03_100_UPGRADE_FEATURES...`, `04_VISUAL_ASSET_AND_ICON_PACKAGE_GUIDE...`, `06_CURRENT_STATUS_AND_ACCEPTANCE...` - earlier handoff instructions, proposed features, asset descriptions and acceptance gates.
- `README.md`, `metadata.json`, `app/build.gradle.kts`, `AndroidManifest.xml`, source Kotlin/C++ files and test tree - current archive configuration and implementation evidence.

**Document status:** Refreshed master roadmap, 500 proposed checklist items, and source-audit notes. This is a planning and acceptance document, not a claim that the upgrade work has been implemented.