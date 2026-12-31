# GambitCore

**GambitCore** is the aggressive max-FPS core mod for the **LYUBOMIR GAMBIT** modpack. Developer credit: **LYUBOMIR**.

Target: Minecraft Java **1.21.1**, Fabric, Java 21. No Vulkan requirement.

## In-game controls

Open **Options > LYUBOMIR GAMBIT**. Settings are independent, presets are available, and changes save to `config/gambitcore.properties`.

- **World Entity Delete:** rejects non-player entity insertion immediately and sweeps pre-existing non-player entities every five server ticks in an integrated single-player world.
- **Mob AI & Tick Killer:** stops vanilla mob AI and movement phases.
- **Entity Tick Killer:** stops non-player entity tick processing.
- **Entity Render Killer:** cancels vanilla entity rendering. The local player remains in the world; the first-person hand is not targeted by a GambitCore mixin.
- **Dropped Item Killer:** removes dropped ItemEntity objects server-side in single-player, rather than only hiding their models.
- **Block Entity Killer:** suppresses vanilla block-entity model rendering. This is a render suppression feature, not block-entity deletion.
- **Particle Killer:** blocks vanilla particle creation and rendering.
- **Weather Killer:** skips vanilla rain and snow rendering.
- **Sky & Clouds Killer:** skips vanilla sky and cloud rendering.
- **Fog Killer:** extends vanilla fog distance when enabled. Active Iris shader packs are protected when Shader Guard is enabled.
- **Animation Killer:** skips selected vanilla living-entity model pose calculations; it is not a universal animation switch for third-party renderers.
- **Audio Killer:** stops Minecraft soundtrack playback; it does not mute ordinary sound effects.
- **Smart Chunk Controller:** caps effective view distance at 2 chunks without rewriting the saved slider value.
- **STFU COBRA Mode:** a distinct ultra-aggressive preset that enables the full entity/render purge and forces effective view distance to 1 chunk without changing the saved slider.
- **Shader Guard:** queries Iris' API for active shader-pack state. It does not rewrite Iris' shader pipeline.

## Rendering and GPU strategy

GambitCore removes unnecessary vanilla render work and avoids scheduling the entity-outline framebuffer pass when entity rendering is disabled. Sodium remains responsible for its own chunk mesh batching and submission pipeline; GambitCore does not install a competing GL batching renderer.

## Important limitations

- Actual server-side entity deletion is intended for **single-player / integrated-server** use. In multiplayer, the remote server owns entity state; client-side rendering and tick suppression cannot delete entities from that server.
- This is an extreme visual/gameplay configuration, not a survival-friendly setup. Entity deletion removes mobs, dropped items, XP orbs, vehicles, projectiles, and other non-player entities.
- The local player is exempt from entity deletion and non-player tick suppression. The first-person hand hook has been removed entirely to protect the hand.
- Third-party mods with custom render/tick paths may bypass vanilla hooks.
- Shader Guard protects vanilla entity, block-entity, particle, animation, fog, weather, sky, cloud, and outline render paths from GambitCore render-cancellation features while Iris reports an active shader pack. Entity simulation/deletion controls remain independent.
- Iris compatibility is guarded, not certified across every shader pack or renderer combination.
- A successful CI build verifies compilation, configured Mixin targets, and JAR packaging. It does **not** replace a real Minecraft 1.21.1 launch/runtime test.
- No fixed FPS gain is promised. Results depend on device, GPU driver, world, resolution, renderer, shader pack, and settings.

## Compatibility target

- Minecraft 1.21.1
- Fabric Loader 0.16.7+
- Java 21
- Android / mobile launcher target
- OpenGL-based renderer; no Vulkan requirement
