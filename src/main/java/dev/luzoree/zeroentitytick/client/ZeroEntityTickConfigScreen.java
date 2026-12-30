package dev.luzoree.zeroentitytick.client;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Compact alien-green control panel. Vanilla widgets only: no animation, blur, or particle effects. */
public final class ZeroEntityTickConfigScreen extends Screen {
    private static final int BG = 0xFF050907;
    private static final int PANEL = 0xFF0B1510;
    private static final int PANEL_ALT = 0xFF102019;
    private static final int GREEN = 0xFF63F77A;
    private static final int GREEN_DARK = 0xFF245B32;
    private static final int WHITE = 0xFFE8F5E9;
    private static final int MUTED = 0xFF9AB5A0;

    private static final String[] TABS = {
            "HOME", "CORE", "RENDER", "ANIMATION", "SHADERS", "EXTRA"
    };

    private final Screen parent;
    private final int tab;

    public ZeroEntityTickConfigScreen(Screen parent) {
        this(parent, 0);
    }

    private ZeroEntityTickConfigScreen(Screen parent, int tab) {
        super(Text.literal("LYUBOMIR GAMBIT"));
        this.parent = parent;
        this.tab = tab;
    }

    @Override
    protected void init() {
        this.clearChildren();

        int sidebar = Math.min(116, Math.max(88, this.width / 3));
        int mainX = sidebar + 12;
        int mainWidth = Math.max(100, this.width - mainX - 12);
        int navY = 62;

        for (int i = 0; i < TABS.length; i++) {
            final int target = i;
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal((i == tab ? "> " : "") + TABS[i]),
                    button -> this.client.setScreen(new ZeroEntityTickConfigScreen(this.parent, target)))
                    .dimensions(7, navY + i * 25, sidebar - 14, 20).build());
        }

        switch (tab) {
            case 0 -> addDashboard(mainX, mainWidth);
            case 1 -> addCoreControls(mainX, mainWidth);
            case 2 -> addRenderControls(mainX, mainWidth);
            case 3 -> addAnimationControls(mainX, mainWidth);
            case 4 -> addShaderInfo(mainX, mainWidth);
            case 5 -> addAdvancedControls(mainX, mainWidth);
            default -> addDashboard(mainX, mainWidth);
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("DONE"), button -> this.client.setScreen(this.parent))
                .dimensions(mainX, this.height - 26, mainWidth, 19).build());
    }

    private int rowGap() {
        return Math.max(25, Math.min(38, (this.height - 150) / 4));
    }

    private void addDashboard(int x, int width) {
        int y = 94;
        int half = Math.max(45, (width - 6) / 2);
        this.addDrawableChild(ButtonWidget.builder(Text.literal("MAX FPS PRESET"), button -> {
            ZeroEntityTick.resetDefaults();
            this.client.setScreen(new ZeroEntityTickConfigScreen(this.parent, 0));
        }).dimensions(x, y + 105, half, 21).build());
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
            ZeroEntityTick.SMART_CHUNK_CONTROLLER = true;
            ZeroEntityTick.ITEM_RENDER_KILLER = false;
            ZeroEntityTick.FOG_KILLER = false;
            ZeroEntityTick.SHADER_GUARD = true;
            ZeroEntityTick.saveConfig();
            this.client.setScreen(new ZeroEntityTickConfigScreen(this.parent, 0));
        }).dimensions(x + half + 6, y + 105, width - half - 6, 21).build());
    }

    private void addCoreControls(int x, int width) {
        int y = 91;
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
        int y = 96;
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
                value -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS = value, x, 100, width);
    }

    private void addShaderInfo(int x, int width) {
        // Informational page only. No shader pipeline is modified here.
    }

    private void addAdvancedControls(int x, int width) {
        int y = 91;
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

        int sidebar = Math.min(116, Math.max(88, this.width / 3));
        int mainX = sidebar + 12;

        // Flat, low-cost header: large LYUBOMIR wordmark, no embossing or animation.
        context.fill(0, 0, this.width, 53, PANEL);
        context.getMatrices().push();
        context.getMatrices().translate(this.width / 2.0F, 0.0F, 0.0F);
        context.getMatrices().scale(1.65F, 1.65F, 1.0F);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("LYUBOMIR"), 0, 3, GREEN);
        context.getMatrices().pop();
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("GAMBITCORE  /  MAX FPS"), this.width / 2, 24, WHITE);
        context.fill(0, 52, this.width, 54, GREEN_DARK);

        context.fill(0, 56, sidebar, this.height - 31, PANEL);
        context.fill(sidebar - 2, 56, sidebar, this.height - 31, GREEN_DARK);

        int mainWidth = Math.max(100, this.width - mainX - 12);
        context.fill(mainX - 4, 56, this.width - 7, this.height - 31, PANEL);
        context.fill(mainX - 4, 56, this.width - 7, 79, PANEL_ALT);
        context.fill(mainX - 4, 56, mainX - 1, this.height - 31, GREEN_DARK);
        context.drawTextWithShadow(this.textRenderer, TABS[tab], mainX + 5, 64, GREEN);

        if (tab == 0) {
            drawDashboard(context, mainX);
        } else if (tab == 4) {
            drawInfo(context, mainX, 91, "SHADER PROTECTION",
                    "Iris presence is detected; active shader status is not inferred.",
                    "Fog Killer and sky overrides pause while Iris is detected.");
        } else if (tab == 3) {
            drawInfo(context, mainX, 91, "VANILLA MODEL ANIMATION",
                    "Skips selected vanilla living-entity pose calculations.",
                    "Modded entity behavior may differ.");
        } else {
            context.drawTextWithShadow(this.textRenderer, "ON = selected vanilla workload is disabled.",
                    mainX + 5, 83, MUTED);
            if (tab == 5) {
                context.drawTextWithShadow(this.textRenderer,
                        "Iris detected: " + (ZeroEntityTick.SHADER_ACTIVE ? "YES" : "NO"),
                        mainX + 5, this.height - 49, MUTED);
            }
            context.drawTextWithShadow(this.textRenderer, "Settings autosave automatically.",
                    mainX + 5, this.height - 38, MUTED);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawDashboard(DrawContext context, int x) {
        context.drawTextWithShadow(this.textRenderer, "PERFORMANCE PROFILE", x + 5, 91, GREEN);
        context.drawTextWithShadow(this.textRenderer, "MAX FPS / VISUALS SACRIFICED", x + 5, 110, WHITE);
        context.drawTextWithShadow(this.textRenderer, "14 independent control switches", x + 5, 129, MUTED);
        context.drawTextWithShadow(this.textRenderer, "No FPS unlocker. No decorative GUI effects.", x + 5, 143, MUTED);
        context.drawTextWithShadow(this.textRenderer, "Choose preset:", x + 5, 177, WHITE);
        context.drawTextWithShadow(this.textRenderer, "MAX FPS: all performance killers enabled", x + 5, 224, MUTED);
        context.drawTextWithShadow(this.textRenderer, "BALANCED: fewer gameplay visuals disabled", x + 5, 238, MUTED);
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
