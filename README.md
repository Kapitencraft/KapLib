# KapLib

KapLib is a modular NeoForge library for Minecraft 1.21.1. The root project packages the aggregate library. Each module can also be built separately, and bundles package selected modules together.

## Local development

Install JDK 21 and use the checked-in Gradle wrapper. Minecraft, NeoForge and library versions are in [gradle.properties](gradle.properties).

| PowerShell command | Purpose |
| --- | --- |
| `.\gradlew.bat projects` | List discovered modules and bundles |
| `.\gradlew.bat :core:test` | Run the core tests |
| `.\gradlew.bat :camera:build` | Build one module |
| `.\gradlew.bat :shader:runClient` | Launch the shader module on the vanilla renderer |
| `.\gradlew.bat :shader:runSodiumClient` | Launch the shader module with Sodium |
| `.\gradlew.bat :shader:tasks` | List a module's tasks, with run tasks under "Mod development" |
| `.\gradlew.bat :bundle-e_plus:build` | Build the E Plus bundle |
| `.\gradlew.bat build` | Build the aggregate, modules and bundles |

On macOS or Linux, use `./gradlew`. Each project's JARs are written to its own `build/libs/` directory.

### Testing shaders

`runSodiumClient` installs the supported Sodium version by itself and keeps its worlds and settings in `module/shader/run/sodium`, separate from `runClient`. Joining a singleplayer world from either task puts you in Creative mode with 64 of each test block. Place them across chunk borders (F3+G) and compare the two renderers.

| Block | Covers | Sign of a problem |
| --- | --- | --- |
| Prism | Opaque layer, `ChunkPosition`, `GameTime` | Colour bands jump at a chunk border |
| Aurora | Translucent layer, quad sorting | Far faces vanish or cover near ones as you walk around it |
| Ember | Cutout, block atlas, vertex colour, lightmap | Filled holes, wrong texture, or no reaction to a torch |
| Jelly | Vertex displacement | Gaps at a chunk border |
| Rift | `CameraPosition` | Stars stick to the surface instead of sitting behind it |
| Noise | Core `noise3d.glsl` include | Pattern breaks at a chunk border or looks blocky |
| Noise 2D | Core `noise2d.glsl` include | Contours break between blocks on the same wall |
| Noise Volume | Ray-marched `noise3d.glsl`, `CameraPosition` | Clouds look painted onto the surface instead of sitting inside it |

The blocks live in the shader module's `test` package and `kap_lib_shader_test` assets. Both are excluded from the release mod JARs, though the sources JAR still includes them.

## Finding code

| Area | Directories under [module/](module/) |
| --- | --- |
| Shared infrastructure and tools | `core`, `datagen`, `publish` |
| Player and entity mechanics | `attribute`, `bonus`, `cooldown`, `mana`, `mob_effect`, `requirement` |
| Items and inventory | `component`, `enchantment`, `inventory_page`, `item`, `two_handed` |
| Rendering and UI | `camera`, `overlay`, `particle`, `shader` |
| Recipes, loot and spawning | `recipe`, `loot`, `spawn_table` |

[settings.gradle](settings.gradle) discovers direct child directories of `module/` and `bundle/` containing a `settings.json` file.

- For a module, follow [bonus](module/bonus/). Place Java in `src/main/java`, hand-written resources in `src/main/resources`, generated data in `src/generated/resources` and tests in `src/test/java`. Include the NeoForge metadata for a mod. Use `dependencies` for API dependencies and `compat` for compile-only module references.
- For a bundle, list module names in a JSON array like [e_plus](bundle/e_plus/settings.json). The build adds `core` automatically. A folder named `example` becomes the Gradle project `:bundle-example`.

## Releases

[gradle/publishing.gradle](gradle/publishing.gradle) defines Maven coordinates, metadata and signing. [gradle/release.gradle](gradle/release.gradle) contains release automation. **ProjectPublish stages all changes, attempts a Git commit and runs the publisher.** Use `build` for local verification.

The publisher implementation lives in [module/publish](module/publish/). Its [configuration template](src/main/resources/publish_config.json) references release assets in [publish/](publish/).

See [project ideas](docs/ideas.md) for the backlog.

## Shader gallery API

In a development client, open **KapLib Shaders** and click a heading to expand or collapse it. Groups remember their state for the client session. Searching for items still includes collapsed entries.

To add a group from another mod, subscribe to the mod bus. Use a stable ID in your namespace and supply your registered blocks or items.

```java
@SubscribeEvent
public static void addGallery(RegisterShaderGalleryEvent event) {
    event.group(ResourceLocation.fromNamespaceAndPath("example", "glass"),
            Component.translatable("example.gallery.glass"), BLUE_GLASS.get(), RED_GLASS.get());
}
```

Use `event.stacks(id, title, stacks)` for variants with custom components. The event runs on each tab rebuild. Registering a group displays existing items and leaves their models and render layers under your control. Production clients skip the tab and the gallery mixin.

### Moving model parts

For a multipart shader, assign every face of a rigid part the same model `tintindex` from 0 to 255. In your baked model wrapper, call `ShaderPartData.encode(quad, quad.getTintIndex(), material)` on faces with positions on the integer 0–16 model grid. Cache the copies for the lifetime of the baked model. This encoding consumes both UV0 components and removes vanilla tinting.

```glsl
#moj_import <kap_lib:shader_part.glsl>
// Inside the vertex shader, before interpolation
int part = kapPartId(UV0.y);
vec3 local = kapPartPosition(UV0.y);
vec3 position = Position + (movePart(local, part) - local);
```

Supply your own `movePart` function. The block mesh moves visually while collision and selection shapes remain under the block's control. The development Orrery and Resonator models demonstrate rigid rotation and independent pillar movement.
