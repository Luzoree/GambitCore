# ZeroEntityTick 1.2.0

An intentionally aggressive FPS mod for Minecraft Java 1.20.1 + Fabric. No Vulkan is required.

## Open the in-game controls

Open **Options > ZeroEntityTick**. ON means that the selected vanilla visual or processing path is disabled. Changes save automatically to:

`config/zeroentitytick.properties`

All max-FPS options default to ON:
- Stop standard particle creation and particle rendering.
- Skip vanilla rain and snow rendering.
- Skip sky, sun, moon, stars and cloud rendering.
- Stop vanilla mob tick and AI.
- Stop ticking non-player entities in the client world.
- Skip rendering every entity through the vanilla EntityRenderDispatcher, including player models, dropped items and projectiles.
- Skip all vanilla block-entity models such as chest, furnace and sign models.
- Skip first-person hand and held-item rendering.

## Important limitations

- This is an extreme visual/gameplay configuration, not a normal survival-friendly mod.
- Non-player entities may freeze and stop moving, despawning, animating, or updating.
- Hiding block entities also makes their models invisible; their block positions remain.
- A block entity or entity rendered by a third-party mod through a custom renderer may bypass vanilla hooks.
- This mod does not guarantee a specific FPS increase; results depend on hardware, driver, world, and settings.
- CI build success confirms compilation and packaging only. A real launch test is still required on the target launcher/device.

## Compatibility target

- Minecraft 1.20.1
- Fabric Loader 0.15.11+
- Java 17
- No Vulkan
