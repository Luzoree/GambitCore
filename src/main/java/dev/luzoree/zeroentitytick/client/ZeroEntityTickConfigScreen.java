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
 * Lightweight alien-green control center.
 * Uses vanilla widgets and simple alpha transitions; no blur, shaders, particles or external UI library.
 */
public final class ZeroEntityTickConfigScreen extends Screen {
    private static final int BG = 0xFF050907;
    private static final int PANEL = 0xFF0B1510;
    private static final int PANEL_ALT = 0xFF102019;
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

    public ZeroEntityTickConfigScreen(Screen parent) {
        this(parent, 0);
    }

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

    private int rowGap() {
        return Math.max(23, Math.min(34, (this.height - 160) / 4));
    }

    private void addDashboard(int x, int width) {
        int half = Math.max(45, (width - 7) / 2);
        int y = 160;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("BALANCED MODE"),
                button -> applyBalanced())
                .dimensions(x, y, half, 23).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("EXTREME MODE"),
                button -> applyExtreme())
                .dimensions(x + half + 7, y, width - half - 7, 23).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("✦  STFU COBRA MODE  ✦"),
                button -> applyStfuCobra())
                .dimensions(x, y + 31, width, 25).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("OPEN ALL CONTROLS"),
                button -> switchTab(1))
                .dimensions(x, y + 65, width, 20).build());
    }

    private void applyBalanced() {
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
        saveAndRefresh();
    }

    private void applyExtreme() {
        ZeroEntityTick.DISABLE_PARTICLES = true;
        ZeroEntityTick.DISABLE_WEATHER_VISUALS = true;
        ZeroEntityTick.DISABLE_SKY_AND_CLOUDS = true;
        ZeroEntityTick.DISABLE_MOB_TICKS = true;
        ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = true;
        // Keep entities visible in Extreme; STFU COBRA additionally hides them.
        ZeroEntityTick.HIDE_ALL_ENTITIES = false;
        ZeroEntityTick.HIDE_BLOCK_ENTITIES = false;
        ZeroEntityTick.HIDE_FIRST_PERSON_HAND = false;
        ZeroEntityTick.DISABLE_MUSIC = true;
        ZeroEntityTick.DISABLE_LIVING_ANIMATIONS = true;
        ZeroEntityTick.SMART_CHUNK_CONTROLLER = true;
        ZeroEntityTick.ITEM_RENDER_KILLER = true;
        ZeroEntityTick.FOG_KILLER = true;
        ZeroEntityTick.SHADER_GUARD = true;
        saveAndRefresh();
    }

    private void applyStfuCobra() {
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
        addToggle("PARTICLE KILLER", () -> ZeroEntityTick.DISABLE_PARTICLES,
                value -> ZeroEntityTick.DISABLE_PARTICLES = value, x, y, width);
        addToggle("WEATHER KILLER", () -> ZeroEntityTick.DISABLE_WEATHER_VISUALS,
                value -> ZeroEntityTick.DISABLE_WEATHER_VISUALS = value, x, y + gap, width);
        addToggle("MOB AI & TICK KILLER", () -> ZeroEntityTick.DISABLE_MOB_TICKS,
                value -> ZeroEntityTick.DISABLE_MOB_TICKS = value, x, y + gap * 2, width);
        addToggle("ENTITY TICK KILLER", () -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS,
                value -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = value, x, y + gap * 3, width);
        addToggle("AUDIO KILLER", () -> ZeroEntityTick.DISABLE_MUSIC,
                value -> ZeroEntityTick.DISABLE_MUSIC = value, x, y + gap * 4, width);
    }

    private void addRenderControls(int x, int width) {
        int y = 101;
        int gap = rowGap();
        addToggle("ENTITY RENDER KILLER", () -> ZeroEntityTick.HIDE_ALL_ENTITIES,
                value -> ZeroEntityTick.HIDE_ALL_ENTITIES = value, x, y, width);
        addToggle("BLOCK ENTITY KILLER", () -> ZeroEntityTick.HIDE_BLOCK_ENTITIES,
                value -> ZeroEntityTick.HIDE_BLOCK_ENTITIES = value, x, y + gap, width);
        addToggle("SKY & CLOUDS KILLER", () -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS,
                value -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS = value, x, y + gap * 2, width);
        addToggle("FIRST-PERSON RENDER KILLER", () -> ZeroEntityTick.HIDE_FIRST_PERSON_HAND,
                value -> ZeroEntityTick.HIDE_FIRST_PERSON_HAND = value, x, y + gap * 3, width);
    }

    private void addAnimationControls(int x, int width) {
        addToggle("ANIMATION KILLER", () -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS,
                value -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS = value, x, 105, width);
    }

    private void addShaderInfo(int x, int width) {
        // Informational page only. GambitCore does not edit Iris shader source or pipeline state here.
    }

    private void addAdvancedControls(int x, int width) {
        int y = 96;
        int gap = rowGap();
        addToggle("SMART CHUNK CONTROLLER", () -> ZeroEntityTick.SMART_CHUNK_CONTROLLER,
                value -> ZeroEntityTick.SMART_CHUNK_CONTROLLER = value, x, y, width);
        addToggle("ITEM RENDER KILLER", () -> ZeroEntityTick.ITEM_RENDER_KILLER,
                value -> ZeroEntityTick.ITEM_RENDER_KILLER = value, x, y + gap, width);
        addToggle("FOG KILLER", () -> ZeroEntityTick.FOG_KILLER,
                value -> ZeroEntityTick.FOG_KILLER = value, x, y + gap * 2, width);
        addToggle("SHADER GUARD SYSTEM", () -> ZeroEntityTick.SHADER_GUARD,
                value -> ZeroEntityTick.SHADER_GUARD = value, x, y + gap * 3, width);
    }

    private void addRules(int x, int width) {
        // The Rules page is informational and intentionally contains no interactive controls.
    }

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
        context.fill(0, 0, this.width, this.height, BG);

        int sidebar = Math.min(122, Math.max(94, this.width / 3));
        int mainX = sidebar + 12;

        context.fill(0, 0, this.width, 64, PANEL);
        // Lightweight static extrusion gives LYUBOMIR a 3D wordmark without animated effects.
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
                Text.literal("G A M B I T   /   MAX FPS CONTROL CENTER"),
                this.width / 2, 35, WHITE);
        context.fill(0, 63, this.width, 65, GREEN_DARK);

        context.fill(0, 67, sidebar, this.height - 29, PANEL);
        context.fill(sidebar - 2, 67, sidebar, this.height - 29, GREEN_DARK);

        int mainWidth = Math.max(100, this.width - mainX - 12);
        context.fill(mainX - 4, 67, this.width - 7, this.height - 29, PANEL);
        context.fill(mainX - 4, 67, this.width - 7, 91, PANEL_ALT);
        context.fill(mainX - 4, 67, mainX - 1, this.height - 29, GREEN_DARK);
        context.drawTextWithShadow(this.textRenderer, TABS[tab], mainX + 5, 76, GREEN);

        if (tab == 0) {
            drawDashboard(context, mainX);
        } else if (tab == 4) {
            drawInfo(context, mainX, 105, "SHADER PROTECTION",
                    "Iris presence is detected; active-pack status is not inferred.",
                    "Shader Guard avoids selected vanilla visual overrides.");
        } else if (tab == 3) {
            drawInfo(context, mainX, 105, "VANILLA MODEL ANIMATION",
                    "Skips selected vanilla living-entity pose calculations.",
                    "Modded entity behavior may differ.");
        } else if (tab == 6) {
            drawRules(context, mainX);
        } else {
            context.drawTextWithShadow(this.textRenderer,
                    "ON = the selected GambitCore feature is enabled.", mainX + 5, 96, MUTED);
            if (tab == 5) {
                context.drawTextWithShadow(this.textRenderer,
                        "Iris detected: " + (ZeroEntityTick.SHADER_ACTIVE ? "YES" : "NO"),
                        mainX + 5, this.height - 48, MUTED);
            }
            context.drawTextWithShadow(this.textRenderer,
                    "Settings autosave automatically.", mainX + 5, this.height - 37, MUTED);
        }

        super.render(context, mouseX, mouseY, delta);

        // A short, cheap fade-in on page changes. No blur or frame-heavy effects.
        if (transitionStarted > 0L) {
            long elapsed = Util.getMeasuringTimeMs() - transitionStarted;
            if (elapsed < 150L) {
                int alpha = (int) (105L * (150L - elapsed) / 150L);
                context.fill(0, 0, this.width, this.height, (alpha << 24));
            } else {
                transitionStarted = 0L;
            }
        }
    }

    private void drawDashboard(DrawContext context, int x) {
        context.drawTextWithShadow(this.textRenderer, "PERFORMANCE PROFILES", x + 5, 105, GREEN);
        context.drawTextWithShadow(this.textRenderer, "Choose how aggressively to disable features.",
                x + 5, 124, WHITE);
        context.drawTextWithShadow(this.textRenderer, "Presets change settings; every toggle remains editable.",
                x + 5, 139, MUTED);
        context.drawTextWithShadow(this.textRenderer, "BALANCED  /  keep more world visuals", x + 5, 198, MUTED);
        context.drawTextWithShadow(this.textRenderer, "EXTREME  /  disable more visual and tick work", x + 5, 212, MUTED);
        context.drawTextWithShadow(this.textRenderer, "STFU COBRA  /  entity visuals, shadows, dropped items and ticks disabled; hand preserved", x + 5, 226, GREEN);
    }

    private void drawRules(DrawContext context, int x) {
        int y = 106;
        context.drawTextWithShadow(this.textRenderer, "LYUBOMIR GAMBIT RULES", x + 5, y, GREEN);
        context.drawTextWithShadow(this.textRenderer, "1. Presets overwrite the current toggle values.", x + 5, y + 22, WHITE);
        context.drawTextWithShadow(this.textRenderer, "2. Individual switches can be changed afterwards.", x + 5, y + 38, WHITE);
        context.drawTextWithShadow(this.textRenderer, "3. Settings are saved automatically.", x + 5, y + 54, WHITE);
        context.drawTextWithShadow(this.textRenderer, "4. Mob/entity tick changes can affect gameplay.", x + 5, y + 70, WARNING);
        context.drawTextWithShadow(this.textRenderer, "5. Hiding entities removes their visuals, not proof of tick removal.",
                x + 5, y + 86, WARNING);
        context.drawTextWithShadow(this.textRenderer, "6. No preset guarantees a specific FPS result.",
                x + 5, y + 102, MUTED);
        context.drawTextWithShadow(this.textRenderer, "7. Shader compatibility depends on Iris and other mods.",
                x + 5, y + 118, MUTED);
    }

    private void drawInfo(DrawContext context, int x, int y, String heading, String line1, String line2) {
        context.drawTextWithShadow(this.textRenderer, heading, x + 5, y, GREEN);
        context.drawTextWithShadow(this.textRenderer, line1, x + 5, y + 24, WHITE);
        context.drawTextWithShadow(this.textRenderer, line2, x + 5, y + 47, MUTED);
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }
}
