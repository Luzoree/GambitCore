package dev.luzoree.zeroentitytick;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Internal implementation class retained from the proven ZeroEntityTick base. Public identity is GambitCore. */
public final class ZeroEntityTick implements ModInitializer {
    public static volatile boolean DISABLE_MOB_TICKS = true;
    public static volatile boolean DISABLE_NON_PLAYER_ENTITY_TICKS = true;
    public static volatile boolean HIDE_ALL_ENTITIES = true;
    public static volatile boolean HIDE_BLOCK_ENTITIES = true;
    public static volatile boolean DISABLE_PARTICLES = true;
    public static volatile boolean DISABLE_WEATHER_VISUALS = true;
    public static volatile boolean DISABLE_SKY_AND_CLOUDS = true;
    public static volatile boolean HIDE_FIRST_PERSON_HAND = true;
    public static volatile boolean DISABLE_MUSIC = true;
    public static volatile boolean DISABLE_LIVING_ANIMATIONS = true;
    public static volatile boolean SMART_CHUNK_CONTROLLER = true;
    public static volatile boolean ITEM_RENDER_KILLER = true;
    public static volatile boolean GUI_ANIMATION_KILLER = true;
    public static volatile boolean FOG_CONTROLLER = false;
    public static volatile boolean SHADER_GUARD = true;
    public static volatile boolean FPS_LIMIT_BYPASS = true;
    /** True when Iris is installed; this is presence detection, not active-pack detection. */
    public static volatile boolean SHADER_ACTIVE = false;

    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("gambitcore.properties");
    }

    @Override
    public void onInitialize() {
        loadConfig();
    }

    public static synchronized void loadConfig() {
        Properties properties = new Properties();
        Path path = getConfigPath();

        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException exception) {
                System.err.println("[GambitCore] Could not read config; using max-FPS defaults: " + exception.getMessage());
            }
        }

        DISABLE_PARTICLES = Boolean.parseBoolean(properties.getProperty("disableParticles", "true"));
        DISABLE_WEATHER_VISUALS = Boolean.parseBoolean(properties.getProperty("disableWeatherVisuals", "true"));
        DISABLE_MOB_TICKS = Boolean.parseBoolean(properties.getProperty("disableMobTicks", "true"));
        DISABLE_NON_PLAYER_ENTITY_TICKS = Boolean.parseBoolean(properties.getProperty("disableNonPlayerEntityTicks", "true"));
        HIDE_ALL_ENTITIES = Boolean.parseBoolean(properties.getProperty("hideAllEntities", "true"));
        HIDE_BLOCK_ENTITIES = Boolean.parseBoolean(properties.getProperty("hideBlockEntities", "true"));
        DISABLE_SKY_AND_CLOUDS = Boolean.parseBoolean(properties.getProperty("disableSkyAndClouds", "true"));
        HIDE_FIRST_PERSON_HAND = Boolean.parseBoolean(properties.getProperty("hideFirstPersonHand", "true"));
        DISABLE_MUSIC = Boolean.parseBoolean(properties.getProperty("disableMusic", "true"));
        DISABLE_LIVING_ANIMATIONS = Boolean.parseBoolean(properties.getProperty("disableLivingAnimations", "true"));
        SMART_CHUNK_CONTROLLER = Boolean.parseBoolean(properties.getProperty("smartChunkController", "true"));
        ITEM_RENDER_KILLER = Boolean.parseBoolean(properties.getProperty("itemRenderKiller", "true"));
        GUI_ANIMATION_KILLER = Boolean.parseBoolean(properties.getProperty("guiAnimationKiller", "true"));
        FOG_CONTROLLER = Boolean.parseBoolean(properties.getProperty("fogController", "false"));
        SHADER_GUARD = Boolean.parseBoolean(properties.getProperty("shaderGuard", "true"));
        FPS_LIMIT_BYPASS = Boolean.parseBoolean(properties.getProperty("fpsLimitBypass", "true"));

        if (!Files.exists(path)) {
            saveConfig();
        }
    }

    public static synchronized void saveConfig() {
        Properties properties = new Properties();
        properties.setProperty("disableParticles", Boolean.toString(DISABLE_PARTICLES));
        properties.setProperty("disableWeatherVisuals", Boolean.toString(DISABLE_WEATHER_VISUALS));
        properties.setProperty("disableMobTicks", Boolean.toString(DISABLE_MOB_TICKS));
        properties.setProperty("disableNonPlayerEntityTicks", Boolean.toString(DISABLE_NON_PLAYER_ENTITY_TICKS));
        properties.setProperty("hideAllEntities", Boolean.toString(HIDE_ALL_ENTITIES));
        properties.setProperty("hideBlockEntities", Boolean.toString(HIDE_BLOCK_ENTITIES));
        properties.setProperty("disableSkyAndClouds", Boolean.toString(DISABLE_SKY_AND_CLOUDS));
        properties.setProperty("hideFirstPersonHand", Boolean.toString(HIDE_FIRST_PERSON_HAND));
        properties.setProperty("disableMusic", Boolean.toString(DISABLE_MUSIC));
        properties.setProperty("disableLivingAnimations", Boolean.toString(DISABLE_LIVING_ANIMATIONS));
        properties.setProperty("smartChunkController", Boolean.toString(SMART_CHUNK_CONTROLLER));
        properties.setProperty("itemRenderKiller", Boolean.toString(ITEM_RENDER_KILLER));
        properties.setProperty("guiAnimationKiller", Boolean.toString(GUI_ANIMATION_KILLER));
        properties.setProperty("fogController", Boolean.toString(FOG_CONTROLLER));
        properties.setProperty("shaderGuard", Boolean.toString(SHADER_GUARD));
        properties.setProperty("fpsLimitBypass", Boolean.toString(FPS_LIMIT_BYPASS));

        Path path = getConfigPath();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                properties.store(writer, "GambitCore settings. Options > GambitCore.");
            }
        } catch (IOException exception) {
            System.err.println("[GambitCore] Could not save config: " + exception.getMessage());
        }
    }

    public static synchronized void resetDefaults() {
        DISABLE_MOB_TICKS = true;
        DISABLE_NON_PLAYER_ENTITY_TICKS = true;
        HIDE_ALL_ENTITIES = true;
        HIDE_BLOCK_ENTITIES = true;
        DISABLE_PARTICLES = true;
        DISABLE_WEATHER_VISUALS = true;
        DISABLE_SKY_AND_CLOUDS = true;
        HIDE_FIRST_PERSON_HAND = true;
        DISABLE_MUSIC = true;
        DISABLE_LIVING_ANIMATIONS = true;
        SMART_CHUNK_CONTROLLER = true;
        ITEM_RENDER_KILLER = true;
        GUI_ANIMATION_KILLER = true;
        FOG_CONTROLLER = false;
        SHADER_GUARD = true;
        FPS_LIMIT_BYPASS = true;
        saveConfig();
    }
}
