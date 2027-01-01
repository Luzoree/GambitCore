package dev.luzoree.zeroentitytick.client;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Gameplay overlay control center. Uses Minecraft's screen-background blur and restrained
 * translucent glass surfaces; the overlay does not pause the integrated world.
 */
public final class ZeroEntityTickConfigScreen extends Screen {
    private static final int BG = 0x00000000;
    private static final int PANEL = 0x5630503A;
    private static final int PANEL_ALT = 0x4830503A;
    private static final int GLASS_EDGE = 0xA063F77A;
    private static final int GREEN = 0xFF63F77A;
    private static final int GREEN_DARK = 0xFF245B32;
    private static final int GREEN_DEEP = 0xFF102B19;
    private static final int WHITE = 0xFFE8F5E9;
    private static final int MUTED = 0xFF9AB5A0;
    private static final int WARNING = 0xFFFFD166;

    private static final String[] TABS = {
            "HOME", "CORE", "RENDER", "ANIMATION", "SHADERS", "EXTRA", "RULES"
    };

    private final Screen parent;
    private int tab;
    private long transitionStarted;

    public ZeroEntityTickConfigScreen(Screen parent) { this(parent, 0); }

    private ZeroEntityTickConfigScreen(Screen parent, int tab) {
        super(Text.literal("LYUBOMIR GAMBIT"));
        this.parent = parent;
        this.tab = tab;
    }

    private void switchTab(int target) {
        if (target == this.tab) return;
        this.tab = target;
        this.transitionStarted = Util.getMeasuringTimeMs();
        this.init();
    }

    @Override
    protected void init() {
        this.clearChildren();
        int sidebar = Math.min(122, Math.max(94, this.width / 3));
        int mainX = sidebar + 12;
        int mainWidth = Math.max(100, this.width - mainX - 12);
        int navY = 72;

        for (int i = 0; i < TABS.length; i++) {
            final int target = i;
            String prefix = i == tab ? "◆ " : "  ";
            this.addDrawableChild(ButtonWidget.builder(Text.literal(prefix + TABS[i]),
                    button -> switchTab(target))
                    .dimensions(7, navY + i * 23, sidebar - 14, 19).build());
        }

        switch (tab) {
            case 0 -> addDashboard(mainX, mainWidth);
            case 1 -> addCoreControls(mainX, mainWidth);
            case 2 -> addRenderControls(mainX, mainWidth);
            case 3 -> addAnimationControls(mainX, mainWidth);
            case 4 -> addShaderInfo(mainX, mainWidth);
            case 5 -> addAdvancedControls(mainX, mainWidth);
            case 6 -> addRules(mainX, mainWidth);
            default -> addDashboard(mainX, mainWidth);
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("DONE"),
                button -> this.client.setScreen(this.parent))
                .dimensions(mainX, this.height - 25, mainWidth, 18).build());
    }

    private int rowGap() { return Math.max(23, Math.min(34, (this.height - 160) / 4)); }

    private void addDashboard(int x, int width) {
        int half = Math.max(45, (width - 7) / 2);
        int y = 160;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("BALANCED MODE"),
                button -> applyBalanced()).dimensions(x, y, half, 23).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("EXTREME MODE"),
                button -> applyExtreme()).dimensions(x + half + 7, y, width - half - 7, 23).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("✦  STFU COBRA MODE  ✦"),
                button -> applyStfuCobra()).dimensions(x, y + 31, width, 25).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("OPEN ALL CONTROLS"),
                button -> switchTab(1)).dimensions(x, y + 65, width, 20).build());
    }

    private void applyBalanced() {
        ZeroEntityTick.REMOVE_WORLD_ENTITIES = false;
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
        ZeroEntityTick.SMART_CHUNK_CONTROLLER = true;
        ZeroEntityTick.ITEM_RENDER_KILLER = false;
        ZeroEntityTick.FOG_KILLER = false;
        ZeroEntityTick.SHADER_GUARD = true;
        ZeroEntityTick.STFU_COBRA_MODE = false;
        saveAndRefresh();
    }

    private void applyExtreme() {
        ZeroEntityTick.REMOVE_WORLD_ENTITIES = true;
        ZeroEntityTick.DISABLE_PARTICLES = true;
        ZeroEntityTick.DISABLE_WEATHER_VISUALS = true;
        ZeroEntityTick.DISABLE_SKY_AND_CLOUDS = true;
        ZeroEntityTick.DISABLE_MOB_TICKS = true;
        ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = true;
        ZeroEntityTick.HIDE_ALL_ENTITIES = true;
        ZeroEntityTick.HIDE_BLOCK_ENTITIES = true;
        ZeroEntityTick.HIDE_FIRST_PERSON_HAND = false;
        ZeroEntityTick.DISABLE_MUSIC = true;
        ZeroEntityTick.DISABLE_LIVING_ANIMATIONS = true;
        ZeroEntityTick.SMART_CHUNK_CONTROLLER = true;
        ZeroEntityTick.ITEM_RENDER_KILLER = true;
        ZeroEntityTick.FOG_KILLER = true;
        ZeroEntityTick.SHADER_GUARD = true;
        ZeroEntityTick.STFU_COBRA_MODE = false;
        saveAndRefresh();
    }

    private void applyStfuCobra() {
        applyExtreme();
        ZeroEntityTick.STFU_COBRA_MODE = true;
        ZeroEntityTick.SMART_CHUNK_CONTROLLER = true;
        saveAndRefresh();
    }

    private void saveAndRefresh() {
        ZeroEntityTick.saveConfig();
        this.transitionStarted = Util.getMeasuringTimeMs();
        this.init();
    }

    private void addCoreControls(int x, int width) {
        int y = 96;
        int gap = rowGap();
        addToggle("WORLD ENTITY DELETE", () -> ZeroEntityTick.REMOVE_WORLD_ENTITIES,
                value -> ZeroEntityTick.REMOVE_WORLD_ENTITIES = value, x, y, width);
        addToggle("PARTICLE KILLER", () -> ZeroEntityTick.DISABLE_PARTICLES,
                value -> ZeroEntityTick.DISABLE_PARTICLES = value, x, y + gap, width);
        addToggle("WEATHER KILLER", () -> ZeroEntityTick.DISABLE_WEATHER_VISUALS,
                value -> ZeroEntityTick.DISABLE_WEATHER_VISUALS = value, x, y + gap * 2, width);
        addToggle("MOB AI & TICK KILLER", () -> ZeroEntityTick.DISABLE_MOB_TICKS,
                value -> ZeroEntityTick.DISABLE_MOB_TICKS = value, x, y + gap * 3, width);
        addToggle("ENTITY TICK KILLER", () -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS,
                value -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = value, x, y + gap * 4, width);
        addToggle("AUDIO KILLER", () -> ZeroEntityTick.DISABLE_MUSIC,
                value -> ZeroEntityTick.DISABLE_MUSIC = value, x, y + gap * 5, width);
    }

    private void addRenderControls(int x, int width) {
        int y = 101, gap = rowGap();
        addToggle("ENTITY RENDER KILLER", () -> ZeroEntityTick.HIDE_ALL_ENTITIES,
                value -> ZeroEntityTick.HIDE_ALL_ENTITIES = value, x, y, width);
        addToggle("BLOCK ENTITY KILLER", () -> ZeroEntityTick.HIDE_BLOCK_ENTITIES,
                value -> ZeroEntityTick.HIDE_BLOCK_ENTITIES = value, x, y + gap, width);
        addToggle("SKY & CLOUDS KILLER", () -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS,
                value -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS = value, x, y + gap * 2, width);
    }

    private void addAnimationControls(int x, int width) {
        addToggle("ANIMATION KILLER", () -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS,
                value -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS = value, x, 105, width);
    }

    private void addShaderInfo(int x, int width) {
        // Informational page only. GambitCore does not rewrite Iris shader pipelines.
    }

    private void addAdvancedControls(int x, int width) {
        int y = 96, gap = rowGap();
        addToggle("SMART CHUNK CONTROLLER", () -> ZeroEntityTick.SMART_CHUNK_CONTROLLER,
                value -> ZeroEntityTick.SMART_CHUNK_CONTROLLER = value, x, y, width);
        addToggle("ITEM RENDER KILLER", () -> ZeroEntityTick.ITEM_RENDER_KILLER,
                value -> ZeroEntityTick.ITEM_RENDER_KILLER = value, x, y + gap, width);
        addToggle("FOG KILLER", () -> ZeroEntityTick.FOG_KILLER,
                value -> ZeroEntityTick.FOG_KILLER = value, x, y + gap * 2, width);
        addToggle("SHADER GUARD SYSTEM", () -> ZeroEntityTick.SHADER_GUARD,
                value -> ZeroEntityTick.SHADER_GUARD = value, x, y + gap * 3, width);
    }

    private void addRules(int x, int width) { }

    private void addToggle(String title, BooleanSupplier current, Consumer<Boolean> setter,
                           int x, int y, int width) {
        this.addDrawableChild(ButtonWidget.builder(toggleText(title, current.getAsBoolean()), button -> {
            boolean next = !current.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleText(title, next));
            ZeroEntityTick.saveConfig();
        }).dimensions(x, y, width, 19).build());
    }

    private static Text toggleText(String title, boolean enabled) {
        return Text.literal(title + "  [" + (enabled ? "ON" : "OFF") + "]");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Vanilla in-game screen background applies Minecraft's configured blur pass.
        // Do not paint an opaque full-screen layer: the live world must remain visible.
        this.renderBackground(context, mouseX, mouseY, delta);
        int sidebar = Math.min(122, Math.max(94, this.width / 3));
        int mainX = sidebar + 12;

        // Glass surfaces are drawn after the vanilla blur, with a thin aligned edge.
        context.fill(0, 0, this.width, 64, PANEL);
        context.fill(1, 1, this.width - 1, 63, GLASS_EDGE);
        context.getMatrices().push();
        context.getMatrices().translate(this.width / 2.0F, 0.0F, 0.0F);
        context.getMatrices().scale(1.85F, 1.85F, 1.0F);
        for (int depth = 4; depth >= 1; depth--) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("LYUBOMIR"),
                    0, 3 + depth, GREEN_DEEP);
        }
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("LYUBOMIR"), 0, 3, GREEN);
        context.getMatrices().pop();
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("G A M B I T   /   LIQUID GLASS MAX FPS"),
                this.width / 2, 35, WHITE);
        context.fill(0, 63, this.width, 65, GREEN_DARK);

        context.fill(0, 67, sidebar, this.height - 29, PANEL);
        context.fill(1, 68, sidebar - 1, this.height - 30, GLASS_EDGE);
        context.fill(sidebar - 2, 67, sidebar, this.height - 29, GREEN_DARK);

        context.fill(mainX - 4, 67, this.width - 7, this.height - 29, PANEL);
        context.fill(mainX - 3, 68, this.width - 8, this.height - 30, GLASS_EDGE);
        context.fill(mainX - 4, 67, mainX - 1, this.height - 29, GREEN_DARK);
        context.drawTextWithShadow(this.textRenderer, TABS[tab], mainX + 5, 76, GREEN);

        if (tab == 0) {
            drawDashboard(context, mainX);
        } else if (tab == 4) {
            drawInfo(context, mainX, 105, "SHADER PROTECTION",
                    "Active shader pack: " + (ZeroEntityTick.SHADER_ACTIVE ? "YES" : "NO"),
                    "Iris API state is checked; shader pipeline is not rewritten.");
        } else if (tab == 3) {
            drawInfo(context, mainX, 105, "VANILLA MODEL ANIMATION",
                    "Skips selected vanilla living-entity pose calculations.",
                    "Modded entity behavior may differ.");
        } else if (tab == 6) {
            drawRules(context, mainX);
        } else {
            context.drawTextWithShadow(this.textRenderer,
                    "ON = selected GambitCore feature enabled.", mainX + 5, 96, MUTED);
            if (tab == 5) {
                context.drawTextWithShadow(this.textRenderer,
                        "Shader pack active: " + (ZeroEntityTick.SHADER_ACTIVE ? "YES" : "NO"),
                        mainX + 5, this.height - 62, MUTED);
                context.drawTextWithShadow(this.textRenderer,
                        ZeroEntityTick.STFU_COBRA_MODE
                                ? "STFU COBRA forces effective view distance to 1 chunk."
                                : "Smart Chunk caps effective view distance at 2 chunks.",
                        mainX + 5, this.height - 48, MUTED);
            }
            context.drawTextWithShadow(this.textRenderer,
                    "F8 toggles this live gameplay overlay. Settings autosave automatically.", mainX + 5, this.height - 37, MUTED);
        }

        super.render(context, mouseX, mouseY, delta);
        if (transitionStarted > 0L) {
            long elapsed = Util.getMeasuringTimeMs() - transitionStarted;
            if (elapsed < 150L) {
                int alpha = (int) (105L * (150L - elapsed) / 150L);
                context.fill(0, 0, this.width, this.height, (alpha << 24));
            } else transitionStarted = 0L;
        }
    }

    private void drawDashboard(DrawContext context, int x) {
        context.drawTextWithShadow(this.textRenderer, "PERFORMANCE PROFILES", x + 5, 105, GREEN);
        context.drawTextWithShadow(this.textRenderer, "Choose how aggressively to remove world entities.",
                x + 5, 124, WHITE);
        context.drawTextWithShadow(this.textRenderer, "Presets change settings; every toggle remains editable.",
                x + 5, 139, MUTED);
        context.drawTextWithShadow(this.textRenderer, "BALANCED  /  keep world entities", x + 5, 198, MUTED);
        context.drawTextWithShadow(this.textRenderer, "EXTREME  /  delete entities and stop tick work", x + 5, 212, WHITE);
        context.drawTextWithShadow(this.textRenderer, "STFU COBRA  /  full purge + 1-chunk render distance; hand protected", x + 5, 226, GREEN);
    }

    private void drawRules(DrawContext context, int x) {
        int y = 106;
        context.drawTextWithShadow(this.textRenderer, "LYUBOMIR GAMBIT RULES", x + 5, y, GREEN);
        context.drawTextWithShadow(this.textRenderer, "1. Entity deletion is intended for single-player.", x + 5, y + 22, WHITE);
        context.drawTextWithShadow(this.textRenderer, "2. The local server player must remain registered.", x + 5, y + 38, WHITE);
        context.drawTextWithShadow(this.textRenderer, "3. First-person hand is rendered separately.", x + 5, y + 54, WHITE);
        context.drawTextWithShadow(this.textRenderer, "4. Existing entities are purged during world ticks.", x + 5, y + 70, WARNING);
        context.drawTextWithShadow(this.textRenderer, "5. No preset guarantees a specific FPS result.", x + 5, y + 86, MUTED);
        context.drawTextWithShadow(this.textRenderer, "6. Shader compatibility depends on Iris and other mods.", x + 5, y + 102, MUTED);
    }

    private void drawInfo(DrawContext context, int x, int y, String heading, String line1, String line2) {
        context.drawTextWithShadow(this.textRenderer, heading, x + 5, y, GREEN);
        context.drawTextWithShadow(this.textRenderer, line1, x + 5, y + 24, WHITE);
        context.drawTextWithShadow(this.textRenderer, line2, x + 5, y + 47, MUTED);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void close() { this.client.setScreen(this.parent); }
}