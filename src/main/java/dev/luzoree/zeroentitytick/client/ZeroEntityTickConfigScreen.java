package dev.luzoree.zeroentitytick.client;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * GambitCore's compact, mobile-friendly control center.
 * Uses vanilla widgets only so it stays lightweight and avoids extra GUI dependencies.
 */
public final class ZeroEntityTickConfigScreen extends Screen {
    private static final int BG = 0xFF101114;
    private static final int PANEL = 0xFF191B20;
    private static final int PANEL_ALT = 0xFF202229;
    private static final int RED = 0xFFB32635;
    private static final int RED_BRIGHT = 0xFFE04452;
    private static final int WHITE = 0xFFF2F2F2;
    private static final int MUTED = 0xFF9A9DA6;

    private static final String[] TABS = {
            "Dashboard", "Core Killers", "Render Control", "Animation",
            "Shader Control", "System", "Advanced"
    };

    private final Screen parent;
    private final int tab;

    public ZeroEntityTickConfigScreen(Screen parent) {
        this(parent, 0);
    }

    private ZeroEntityTickConfigScreen(Screen parent, int tab) {
        super(Text.literal("GAMBITCORE EXTREME CONTROL CENTER"));
        this.parent = parent;
        this.tab = tab;
    }

    @Override
    protected void init() {
        this.clearChildren();

        int sidebar = Math.min(116, Math.max(88, this.width / 3));
        int mainX = sidebar + 12;
        int mainWidth = Math.max(100, this.width - mainX - 12);

        // Navigation stays compact for narrow Pojav/mobile screens.
        int navY = 58;
        int navHeight = 23;
        for (int i = 0; i < TABS.length; i++) {
            final int target = i;
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal((i == tab ? "» " : "") + TABS[i]),
                    button -> this.client.setScreen(new ZeroEntityTickConfigScreen(this.parent, target)))
                    .dimensions(7, navY + i * 27, sidebar - 14, navHeight).build());
        }

        switch (tab) {
            case 0 -> addDashboard(mainX, mainWidth);
            case 1 -> addCoreControls(mainX, mainWidth);
            case 2 -> addRenderControls(mainX, mainWidth);
            case 3 -> addAnimationControls(mainX, mainWidth);
            case 4 -> addShaderInfo(mainX, mainWidth);
            case 5 -> addSystemInfo(mainX, mainWidth);
            case 6 -> addAdvancedInfo(mainX, mainWidth);
            default -> addDashboard(mainX, mainWidth);
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("DONE"), button -> this.client.setScreen(this.parent))
                .dimensions(mainX, this.height - 29, mainWidth, 20).build());
    }

    private void addDashboard(int x, int width) {
        int y = 70;
        int half = Math.max(45, (width - 6) / 2);
        this.addDrawableChild(ButtonWidget.builder(Text.literal("EXTREME PRESET"), button -> {
            ZeroEntityTick.resetDefaults();
            this.client.setScreen(new ZeroEntityTickConfigScreen(this.parent, 0));
        }).dimensions(x, y + 91, half, 22).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("BALANCED"), button -> {
            ZeroEntityTick.DISABLE_PARTICLES = true;
            ZeroEntityTick.DISABLE_WEATHER_VISUALS = true;
            ZeroEntityTick.DISABLE_SKY_AND_CLOUDS = false;
            ZeroEntityTick.DISABLE_MOB_TICKS = false;
            ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = false;
            ZeroEntityTick.HIDE_ALL_ENTITIES = false;
            ZeroEntityTick.HIDE_BLOCK_ENTITIES = false;
            ZeroEntityTick.HIDE_FIRST_PERSON_HAND = false;
            ZeroEntityTick.DISABLE_MUSIC = true;
            ZeroEntityTick.DISABLE_LIVING_ANIMATIONS = false;
            ZeroEntityTick.FPS_LIMIT_BYPASS = false;
            ZeroEntityTick.saveConfig();
            this.client.setScreen(new ZeroEntityTickConfigScreen(this.parent, 0));
        }).dimensions(x + half + 6, y + 91, width - half - 6, 22).build());
    }

    private void addCoreControls(int x, int width) {
        int y = 72;
        int gap = 43;
        addToggle("PARTICLE KILLER", "Particle creation and rendering", () -> ZeroEntityTick.DISABLE_PARTICLES,
                value -> ZeroEntityTick.DISABLE_PARTICLES = value, x, y, width);
        addToggle("WEATHER KILLER", "Rain and snow visuals", () -> ZeroEntityTick.DISABLE_WEATHER_VISUALS,
                value -> ZeroEntityTick.DISABLE_WEATHER_VISUALS = value, x, y + gap, width);
        addToggle("MOB AI & TICK KILLER", "Vanilla mob AI and ticking", () -> ZeroEntityTick.DISABLE_MOB_TICKS,
                value -> ZeroEntityTick.DISABLE_MOB_TICKS = value, x, y + gap * 2, width);
        addToggle("ENTITY TICK KILLER", "Client ticking for non-player entities", () -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS,
                value -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = value, x, y + gap * 3, width);
        addToggle("AUDIO KILLER", "Minecraft music only; SFX remain", () -> ZeroEntityTick.DISABLE_MUSIC,
                value -> ZeroEntityTick.DISABLE_MUSIC = value, x, y + gap * 4, width);
    }

    private void addRenderControls(int x, int width) {
        int y = 80;
        int gap = 53;
        addToggle("ENTITY RENDER KILLER", "Hides all entities, including players", () -> ZeroEntityTick.HIDE_ALL_ENTITIES,
                value -> ZeroEntityTick.HIDE_ALL_ENTITIES = value, x, y, width);
        addToggle("BLOCK ENTITY KILLER", "Hides chests, signs and block-entity models", () -> ZeroEntityTick.HIDE_BLOCK_ENTITIES,
                value -> ZeroEntityTick.HIDE_BLOCK_ENTITIES = value, x, y + gap, width);
        addToggle("SKY & CLOUDS KILLER", "Hides vanilla sky, sun, moon and clouds", () -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS,
                value -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS = value, x, y + gap * 2, width);
        addToggle("FIRST-PERSON RENDER KILLER", "Hides hand and held item", () -> ZeroEntityTick.HIDE_FIRST_PERSON_HAND,
                value -> ZeroEntityTick.HIDE_FIRST_PERSON_HAND = value, x, y + gap * 3, width);
    }

    private void addAnimationControls(int x, int width) {
        addToggle("ANIMATION KILLER", "Skips vanilla living-entity model pose calculations",
                () -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS,
                value -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS = value, x, 88, width);
    }

    private void addShaderInfo(int x, int width) {
        // Informational only: this screen does not modify shader pipelines or promise compatibility.
    }

    private void addSystemInfo(int x, int width) {
        // Informational only; avoid platform-specific detection or extra runtime dependencies.
    }

    private void addAdvancedInfo(int x, int width) {
        int y = 91;
        int gap = 31;
        addToggle("SMART CHUNK CONTROLLER", "Caps vanilla view distance at 8 chunks", () -> ZeroEntityTick.SMART_CHUNK_CONTROLLER,
                value -> ZeroEntityTick.SMART_CHUNK_CONTROLLER = value, x, y, width);
        addToggle("ITEM RENDER KILLER", "Hides dropped items only; broad entity hide takes priority", () -> ZeroEntityTick.ITEM_RENDER_KILLER,
                value -> ZeroEntityTick.ITEM_RENDER_KILLER = value, x, y + gap, width);
        addToggle("GUI BACKDROP KILLER", "Skips vanilla screen backdrop rendering", () -> ZeroEntityTick.GUI_ANIMATION_KILLER,
                value -> ZeroEntityTick.GUI_ANIMATION_KILLER = value, x, y + gap * 2, width);
        addToggle("FOG CONTROLLER", "Disables vanilla fog; paused while Iris is detected", () -> ZeroEntityTick.FOG_CONTROLLER,
                value -> ZeroEntityTick.FOG_CONTROLLER = value, x, y + gap * 3, width);
        addToggle("SHADER GUARD SYSTEM", "Detects Iris and blocks risky vanilla overrides", () -> ZeroEntityTick.SHADER_GUARD,
                value -> ZeroEntityTick.SHADER_GUARD = value, x, y + gap * 4, width);
        addToggle("FPS LIMIT BYPASS", "Removes Minecraft FPS cap and disables VSync while enabled", () -> ZeroEntityTick.FPS_LIMIT_BYPASS,
                value -> ZeroEntityTick.FPS_LIMIT_BYPASS = value, x, y + gap * 5, width);
    }

    private void addToggle(String title, String description, BooleanSupplier current,
                           Consumer<Boolean> setter, int x, int y, int width) {
        this.addDrawableChild(ButtonWidget.builder(toggleText(title, current.getAsBoolean()), button -> {
            boolean next = !current.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleText(title, next));
            ZeroEntityTick.saveConfig();
        }).dimensions(x, y, width, 20).build());
    }

    private static Text toggleText(String title, boolean enabled) {
        return Text.literal(title + "  [" + (enabled ? "ON" : "OFF") + "]");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, BG);

        int sidebar = Math.min(116, Math.max(88, this.width / 3));
        int mainX = sidebar + 12;
        int mainWidth = Math.max(100, this.width - mainX - 12);

        // Header and sidebar.
        context.fill(0, 0, this.width, 49, 0xFF17191E);
        context.fill(0, 48, this.width, 51, RED);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("LYUBOMIR"), this.width / 2, 5, RED_BRIGHT);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("GAMBITCORE  /  FOUNDER & DEVELOPER"), this.width / 2, 19, WHITE);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("MAX FPS CONTROL CENTER"), this.width / 2, 33, MUTED);
        context.fill(0, 52, sidebar, this.height - 35, PANEL);
        context.fill(sidebar - 2, 52, sidebar, this.height - 35, RED);

        // Main content card.
        context.fill(mainX - 4, 54, this.width - 7, this.height - 36, PANEL);
        context.fill(mainX - 4, 54, this.width - 7, 77, PANEL_ALT);
        context.fill(mainX - 4, 54, mainX - 1, this.height - 36, RED);

        context.drawTextWithShadow(this.textRenderer, TABS[tab].toUpperCase(), mainX + 5, 62, WHITE);

        if (tab == 0) {
            drawDashboard(context, mainX, mainWidth);
        } else if (tab == 4) {
            drawInfo(context, mainX, 83, "SHADER SAFE MODE", "No forced shader-pipeline changes are applied.", "Compatibility still requires testing with each shader.");
        } else if (tab == 5) {
            drawInfo(context, mainX, 83, "DEVICE PROFILE", "Minecraft 1.20.1  |  Fabric  |  Java 17", "No Vulkan requirement. Renderer remains user-selected.");
        } else if (tab == 6) {
            context.drawTextWithShadow(this.textRenderer, "INDEPENDENT PERFORMANCE SWITCHES", mainX + 5, 79, RED_BRIGHT);
            context.drawTextWithShadow(this.textRenderer, "Iris detected: " + (ZeroEntityTick.SHADER_ACTIVE ? "YES" : "NO"), mainX + 5, 265, MUTED);
            context.drawTextWithShadow(this.textRenderer, "FPS Limit Bypass: " + (ZeroEntityTick.FPS_LIMIT_BYPASS ? "ON" : "OFF"), mainX + 5, 277, MUTED);
            context.drawTextWithShadow(this.textRenderer, "Settings autosave to gambitcore.properties.", mainX + 5, 289, MUTED);
        } else if (tab == 3) {
            drawInfo(context, mainX, 55, "VANILLA MODEL ANIMATION", "Disables selected vanilla living-model pose calculations.", "Modded entity and shader behavior may differ.");
        } else {
            context.drawTextWithShadow(this.textRenderer, "ON = the selected vanilla workload is disabled.", mainX + 5, 69, MUTED);
            context.drawTextWithShadow(this.textRenderer, "Changes are saved automatically.", mainX + 5, 80, MUTED);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawDashboard(DrawContext context, int x, int width) {
        int y = 78;
        context.drawTextWithShadow(this.textRenderer, "PERFORMANCE PROFILE", x + 6, y, RED_BRIGHT);
        context.drawTextWithShadow(this.textRenderer, "EXTREME / MAX FPS", x + 6, y + 17, WHITE);
        context.drawTextWithShadow(this.textRenderer, "16 independent control switches", x + 6, y + 34, MUTED);
        context.drawTextWithShadow(this.textRenderer, "Vanilla visual workload reduction", x + 6, y + 47, MUTED);
        context.drawTextWithShadow(this.textRenderer, "Choose a preset:", x + 6, y + 75, WHITE);
        context.drawTextWithShadow(this.textRenderer, "EXTREME: all current killers ON", x + 6, y + 119, MUTED);
        context.drawTextWithShadow(this.textRenderer, "BALANCED: core visuals reduced", x + 6, y + 132, MUTED);
        context.drawTextWithShadow(this.textRenderer, "Use the tabs to control each feature.", x + 6, y + 151, MUTED);
    }

    private void drawInfo(DrawContext context, int x, int y, String heading, String line1, String line2) {
        context.drawTextWithShadow(this.textRenderer, heading, x + 5, y, RED_BRIGHT);
        context.drawTextWithShadow(this.textRenderer, line1, x + 5, y + 23, WHITE);
        context.drawTextWithShadow(this.textRenderer, line2, x + 5, y + 45, MUTED);
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }
}
