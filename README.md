# GambitCore

**GambitCore** is the core performance mod for the **LYUBOMIR GAMBIT — MAX FPS** modpack.

A deliberately aggressive Minecraft Java 1.20.1 + Fabric performance-control mod. It does not require Vulkan.

## In-game controls

Open **Options > GambitCore**. Each control can be switched independently. **ON** means the selected vanilla work is disabled. Settings save automatically to:

`config/gambitcore.properties`

Current controls:
- Particle Killer: blocks vanilla particle creation and rendering.
- Weather Killer: skips vanilla rain and snow rendering.
- Sky & Clouds Killer: skips vanilla sky and cloud rendering.
- Mob AI & Tick Killer: stops vanilla mob ticking.
- Non-Player Entity Tick Killer: stops client-world ticking for non-player entities.
- Entity Render Killer: skips vanilla entity rendering, including players.
- Block Entity Render Killer: skips vanilla block-entity models.
- First-Person Hand & Item Killer: skips first-person hand and held-item rendering.
- Audio Killer: stops Minecraft soundtrack playback. It does not mute ordinary sound effects.
- Animation Killer: skips vanilla living-entity model pose calculations. This is not a universal animation switch for every third-party renderer or every animated block.

## Important limitations

- This is an extreme visual/gameplay configuration, not a normal survival-friendly setup.
- Disabling entity ticks can freeze entities and stop movement, AI, despawning, and updates.
- Hiding entity or block-entity models makes them invisible; it does not remove their world data.
- Third-party mods with custom render/tick paths may bypass vanilla hooks.
- No fixed FPS gain is promised. Results depend on device, driver, world, resolution, and settings.
- A successful CI build only confirms compilation and packaging. A real PojavLauncher launch test is still required.
- Shader compatibility is not yet certified; test each toggle independently with the shader you use.

## Compatibility target

- Minecraft 1.20.1
- Fabric Loader 0.15.11+
- Java 17
- Android / PojavLauncher target
- No Vulkan requirement
