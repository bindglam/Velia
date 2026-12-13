# Velia — Agent Guide

Velia is a declarative core-shader UI framework for **Paper 26.4+** (with **Folia** support) built on Java 25 and Kotlin 2.5.0.
All responses and code decisions must be grounded strictly in observed files, symbols, and command outputs.

---

## 1. Module Architecture & Boundaries

| Module | Language / Role | Key Rules |
|---|---|---|
| `:api` | Java 25 public framework API | Must remain dependency-free from `:core`. All public UI elements (`Element`), styles (`Modifier`, `Style`, `Theme`), reactivity (`State`), events, and resource contracts (`AssetSource`, `TextureAsset`, `ResourceRegistry`, `ResourcePackManager`) live here. |
| `:core` | Kotlin runtime, layout engine, Minecraft backend, pack generator | Implements `:api`. Exports `HeadlessHarness` and `HeadlessRenderBackend` via `java-test-fixtures` (`core/src/testFixtures/kotlin/...`). Must NOT contain demo code or demo commands. |
| `:dsl` | Kotlin declarative DSL (`io.github.bindglam.velia.dsl`) | Depends on `compileOnly(project(":api"))` and is NOT bundled into `Velia-*.jar` (because root `shadowJar` relocates `kotlin` to `io.github.bindglam.velia.shaded.kotlin`). External Kotlin plugins include `implementation(project(":dsl"))` so `:dsl` compiles against and shades with their own Kotlin stdlib. Tests use `:api`, `:core`, and `testFixtures(project(":core"))`. |
| `:demo` | Standalone Paper plugin (`Velia-Demo`, `/veliademo`) | Depends on `compileOnly(project(":api"))` at runtime (`paperPluginYaml` requires `Velia` loaded `BEFORE` with `joinClasspath = true`) and `implementation(project(":dsl"))`. Tests use `testImplementation(testFixtures(project(":core")))`. Never depend on `:core` in `:demo` main sources. |
| `:` (root) | Packaging & `runServer` harness | Shadows `:core` and `:api` into `build/libs/Velia-<version>.jar` with Kotlin relocated to `io.github.bindglam.velia.shaded.kotlin`. |
| `buildSrc` | Convention plugins (`standard-conventions`, `paper-conventions`) | Uses `LibsAccessor.kt` (`internal val Project.libs`) so convention scripts can use `libs.*` without colliding with subproject `libs` accessors. Excludes `**/.DS_Store` in `processResources`. |

---

## 2. Build, Test & Verification

- **Toolchain**: Gradle 9.9.3, Java 25 toolchain, Kotlin 2.5.0 (`kotlin.code.style=official`), configuration cache + build cache enabled in `gradle.properties`.
- **Full verification**:
  ```bash
  ./gradlew check --rerun-tasks --console=plain
  ```
  Verify all test result directories report `failures="0" errors="0" skipped="0"`:
  - `core/build/test-results/test/*.xml` (engine, projection/codec, resource pack suites)
  - `dsl/build/test-results/test/*.xml` (`VeliaDslTest`)
  - `demo/build/test-results/test/*.xml` (`ReactorStudioDemoTest`, `ShopDemoTest`, `WeaponsDemoTest`, `SkillTreeDemoTest`)
- **Plugin JAR checks**:
  - Core plugin (`build/libs/Velia-*.jar`): confirm `pack/` and `templates/` entries are present with no `.DS_Store`, no `io/github/bindglam/velia/dsl/` classes, and no `io/github/bindglam/velia/demo/` classes.
  - Demo plugin (`demo/build/libs/demo-*.jar`): confirm `VeliaDemoPlugin.class`, `paper-plugin.yml`, `io/github/bindglam/velia/dsl/`, and relocated `io/github/bindglam/velia/demo/shaded/kotlin/` are present, and `:api` (`Velia.class`) is NOT bundled.
- **Gradle Kotlin DSL pitfall**: Inside `tasks { shadowJar { ... } }`, `group` resolves to `Task.getGroup()` (`"build"`), NOT `Project.getGroup()`. Capture `val groupString = group.toString()` at top level before calling `relocate(..., "$groupString....")`.

---

## 3. UI & API Design Rules

- **Shared `Modifier` / `Style` vs Element-Specific Properties**:
  - Keep **cross-element** layout, visual, state, animation, and event properties on `Modifier` / `Style` (`size`, `margin`, `padding`, `absolute`, `flexGrow`, `flexShrink`, `zIndex`, `overflow`, `pointerEvents`, `background`, `border`, `rounded`, `shadow`, `opacity`, `transform`, `when`, `transition`, `selected`, `disabled`, `focusable`, event listeners).
  - Keep **element-specific** properties on their owning `Element` records/builders:
    - `Text`: `fontSize`, `lineHeight`, `color`, `align` (`TextAlign`)
    - `Flex`: `direction`, `justify` (`JustifyContent`), `align` (`AlignItems`), `gap`
    - `Box`, `Stack`: `justify` (`JustifyContent`), `align` (`AlignItems`)
  - Do not re-add dead fields like `Style.flexDirection` or `Text`/`Container` properties onto `Modifier`.
- **Non-Visual Wrappers**: `Element.modifier()` has a default implementation returning `Modifier.empty()`. Wrappers such as `EmptyElement`, `ContextProvider`, and `OverlayPortal` do not carry unused `Modifier` fields.
- **Text Metrics & Fonts**: Custom font registration (`FontAsset`) and `java.awt.Font` measurements were intentionally removed. `DefaultTextMetricsProvider` uses exact Minecraft 26.4 `minecraft:default` font glyph metrics (`MinecraftFontMetrics` backed by `core/src/main/resources/metrics/mc_default_font.vfm`, regenerated via `scripts/generate_mc_font_metrics.py`, zero AWT dependency). Plugins needing custom fonts can supply them via external resource packs and Adventure `Component.font(...)`.
- **Transitions on Scrolled / Panned Elements**: Avoid `Transition.all` / `transitionAll` on elements whose position or size changes continuously via `ScrollArea` scrolling or pan/zoom (`SkillTreeDemoApp`, `WeaponsDemoApp`, `ReactorStudioDemoApp`), because `TransitionProperty.ALL` enables `TransitionProperty.LAYOUT` lag. Scope hover/selection transitions to visual properties (`TransitionProperty.BACKGROUND`, `TransitionProperty.BORDER`, `OPACITY`, `TRANSFORM`) via `Transition.of(...)` or `ModifierDsl.transition(spec, ...)`. Genuine `LAYOUT` transitions propagate their animated bounds delta to non-animated descendants in `Painter.paintNode`.

---

## 4. Resource Pack & Asset Pipeline Rules

- **No Hardcoded Shaders or Templates in Code**:
  - Bundled MC resource pack assets live as real files under `core/src/main/resources/pack/` (`pack.mcmeta` and `assets/...`).
  - JSON generation templates live outside `pack/` under `core/src/main/resources/templates/` (`texture_model.json`, `texture_item.json`).
  - Generated `pack.zip` root must contain `pack.mcmeta` and `assets/...` directly (strip the classpath `pack/` prefix; never write `pack/assets/...` into the ZIP).
- **Scoped Registry**:
  - `ResourceRegistry` is intentionally scoped to `TextureAsset` + `AssetSource` (`ofBytes`, `ofPath`, `ofResource`, `ofImage`).
  - `ModelAsset`, `RawAsset`, `registerDirectory`, and `registerPackResources` were intentionally removed; 3D models and server-wide pack merging are delegated to external resource packs or plugins (e.g., ItemsAdder/Nexo).
  - External plugins register UI textures with `TextureAsset` (`generateItemModel = true` by default so `Image.of(key)`, `CursorConfig.modelKey`, and flat `ModelPart` work out of the box; `TextureAsset.raw(...)` omits model/item JSON generation).
- **Build Lifecycle**:
  - `VeliaPlugin.onEnable()` calls `VeliaProvider.register(this)` **before** scheduling the initial pack build on `server.globalRegionScheduler.run(this)` so dependent plugins can register textures during their own `onEnable()`.
  - Runtime rebuilds and build status/listeners are exposed through `Velia.packs()` (`ResourcePackManager` / `VeliaResourcePackManager`).
  - `ResourcePackGenerator.generateZip` must fail loudly (`IllegalStateException`) if any registered `AssetSource` fails to read, and write atomically via a `.tmp` sibling file.
- **Safe JAR Resource Loading**:
  - Never call `.use {}` on `JarURLConnection.jarFile` directly (closing it closes Paper's shared `PluginClassLoader` JAR handle). Always open `JarFile(Path.of(connection.jarFileURL.toURI()).toFile()).use { ... }`.
  - Filter out hidden/metadata path segments starting with `.` (such as `.DS_Store`).

---

## 5. Minecraft 26.4 Core Shader & Runtime Invariants

- **RenderPearl GLSL 330**:
  - MC 26.4 compiles core shaders to SPIR-V (`GlslCompiler.compileToSpv`). Use `#version 330`, `#extension GL_ARB_separate_shader_objects : require`, `#include <minecraft:...>`, explicit `layout(location = N)` on all inputs/outputs, `std140` UBOs, and `#ifdef OIT_ALPHA_ONLY` / `#ifdef OIT_ACCUMULATE` phases.
  - Keep custom core shader overrides limited to `assets/minecraft/shaders/core/item.{vsh,fsh}` and `text.{vsh,fsh}` (plus include `velia_common.glsl`) and post-effect `velia:backdrop_blur` (`velia/post_effect/backdrop_blur.json` + `velia/shaders/post/velia_blur_vignette.fsh`).
- **Ortho Projection & Depth Budget** (`ViewportProjection.kt`, `item.vsh`, `text.vsh`):
  - World-space entity anchoring breaks hover/aspect scaling and clips into world geometry. UI items/text encode screen-space ortho coordinates with negative-Z sentinels (`ORTHO_SENTINEL_Z = -4000f`; `ORTHO_OUTLINE_SENTINEL_Z = -8000f` for 3D part outlines) so Minecraft's `VertexSorting.byDistance` sorts translucent UI quads strictly back-to-front by `orthoZ` instead of screen Y.
  - Keep Z ordering within `ViewportProjection` constants (`ORTHO_Z_BASE = 0.20f`, `ORTHO_Z_STEP = 0.004f`, `ORTHO_Z_MODEL3D_OUTLINE = 1.75f`, `ORTHO_Z_MODEL3D = 2.50f`, `ORTHO_Z_OVERLAY_BASE = 3.20f`, `ORTHO_Z_CURSOR = 3.90f`) and Reversed-Z mapping (`clamp(0.980 + uiPos.z * 0.0048, 0.979, 0.9995)`), synchronized with `velia_blur_vignette.fsh` (`depth > 0.978` under `RENDERPEARL_DEPTH_IS_ZERO_TO_ONE`).
- **SDF Quad Rendering & Shader Encoding**:
  - Built-in SDF textures in `core/src/main/resources/pack/assets/velia/textures/item/ui/` act as shader mode markers (`sdf_quad.png` mode `253`, `sdf_border.png` mode `252`, `sdf_glow.png` mode `251`), matched in `item.fsh` (`A ≈ 254/255`, `R,G > 0.99`).
  - Fill/border colors pass via `CUSTOM_MODEL_DATA`; alpha and corner radius pass via `Display.Brightness` (`UV2` → `veliaLightCode`); 3D outline RGB332 colors pass via `ShaderCodec.encodeOutlineRgb332`.
- **PacketEvents Virtual Displays, Netty Input & Async Session Loop**:
  - Render ALL display entities — UI primitives, cursor, `cameraAnchor`, and `seatAnchor` (`FakeTextDisplay` at `savedLocation.y + 0.6`) — as PacketEvents virtual display entities (`FakeDisplay`, `FakeItemDisplay`, `FakeTextDisplay` via `PacketDisplayTransport`) with deferred `flush()` metadata batching, forced index `8` (`interpolationDelay`) resend on transform updates, direct `PacketItemStack` UI items (`CarrierItemFactory.create*PacketItem` with `ItemTypes.PAPER` before components), and batched `WrapperPlayServerDestroyEntities` (zero real world entities).
  - Lock view cleanly using client-only virtual `seatAnchor` (`WrapperPlayServerSetPassengers` + `0.6` Y offset matching `Avatar.DEFAULT_VEHICLE_ATTACHMENT`) + virtual `cameraAnchor` (`WrapperPlayServerCamera`), ejecting passengers before entity destruction on `unmount`, and install the temporary `velia:ui/carrier` (`CONSUMABLE`) item across all 9 hotbar slots (`0..8`) on `mount`. When airborne during an open UI session, `MinecraftRenderBackend.tickGravity` (scheduled on `player.scheduler.runAtFixedRate` every 1 tick) steps vertical gravity and accumulates fall distance via `UiGravityPhysics`, syncs `WrapperPlayServerEntityTeleport` for `seatAnchor` before `player.teleport(...)` while keeping `cameraAnchor` fixed at `anchorLocation` (preserving `entityPos - cameraPos == 0` for ortho UI displays), applies vanilla `DamageType.FALL` / `STALAGMITE` landing damage via `player.damage(...)` (respecting safe fall, multipliers, and fall-resetting blocks), and restores residual `fallDistance`/downward velocity on midair `unmount`, while `MinecraftInputListener.onPlayerMove` skips `PlayerTeleportEvent`.
  - Intercept client rotation (`PLAYER_ROTATION` cancelled after delta sampling so the server neither counts floating ticks nor broadcasts head twitching; `PLAYER_POSITION_AND_ROTATION` left uncancelled for teleport sync), scroll (`HELD_ITEM_CHANGE`), left-click (`ANIMATION` with 40ms post-block-placement suppression), right-drag (`USE_ITEM` + `PLAYER_DIGGING` `RELEASE_USE_ITEM`/`CANCEL_USE_ITEM`), sneak (`PLAYER_INPUT` cancelled after consumption), and world interaction cancellation (`PLAYER_BLOCK_PLACEMENT`, `ATTACK`, `INTERACT_ENTITY`) directly in `PacketInputListener` on the Netty thread, keeping `MinecraftInputListener` strictly as the Bukkit-side inventory/drop/swap/move/dismount safety guard (no legacy Bukkit polling/dispatch fallback; leaving `HELD_ITEM_CHANGE` / `PlayerItemHeldEvent` uncancelled when the carrier is installed so client/server slots stay synced).
  - Run each `VeliaUiSession` as a serialized async actor (`VeliaUiExecutor` 20Hz ticks + coalesced immediate `INPUT` flushes via `flushFrame(advanceAnimations = false)`), bridge Bukkit/Paper world, inventory, and sound mutations through `UiSession.runSync(...)`, and guard async close cleanup (`PendingSyncCleanup` + `flushPendingSyncCleanup` / `flushAllPendingSyncCleanups`) across `Quit`, `Death` (`prepareDeathClose`), re-mount, and `onDisable` cleanly on Paper/Folia (`server.isOwnedByCurrentRegion`, `player.scheduler`, `server.globalRegionScheduler`). Because `CraftEntity.isValid()` is `false` on `PlayerDeathEvent` while Paper persists/copies `postEffects` across respawn and NBT, `executeSyncCleanup` runs for `player.isValid || player.isDead` (skipping `setRotation` when dead) and `VeliaSessionListener` clears any stale `BACKDROP_POST_EFFECT` on `Join`/`Respawn` when no session is open.

---

## 6. Git Conventions

- Use concise Conventional Commit messages (`feat:`, `refactor:`, `fix:`, `chore:`).
- After completing any code/config change task (when not explicitly committing), include a concise suggested Conventional Commit message (or split commit suggestions when multiple logical changes are uncommitted) at the end of the reply.
- Do **not** run `git push` unless explicitly requested by the user.
