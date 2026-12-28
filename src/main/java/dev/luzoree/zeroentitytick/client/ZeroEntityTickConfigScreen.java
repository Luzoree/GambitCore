package dev.luzoree.zeroentitytick.client;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class ZeroEntityTickConfigScreen extends Screen {
    private final Screen parent;

    public ZeroEntityTickConfigScreen(Screen parent) {
        super(Text.literal("GambitCore - MAX FPS"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(360, this.width - 20);
        int x = (this.width - buttonWidth) / 2;
        int startY = 39;
        int rowGap = 30;

        addToggle("Particle Killer", () -> ZeroEntityTick.DISABLE_PARTICLES,
                value -> ZeroEntityTick.DISABLE_PARTICLES = value, x, startY, buttonWidth);
        addToggle("Weather Killer", () -> ZeroEntityTick.DISABLE_WEATHER_VISUALS,
                value -> ZeroEntityTick.DISABLE_WEATHER_VISUALS = value, x, startY + rowGap, buttonWidth);
        addToggle("Sky & Clouds Killer", () -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS,
                value -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS = value, x, startY + rowGap * 2, buttonWidth);
        addToggle("Mob AI & Tick Killer", () -> ZeroEntityTick.DISABLE_MOB_TICKS,
                value -> ZeroEntityTick.DISABLE_MOB_TICKS = value, x, startY + rowGap * 3, buttonWidth);
        addToggle("Non-Player Entity Tick Killer", () -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS,
                value -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = value, x, startY + rowGap * 4, buttonWidth);
        addToggle("Entity Render Killer (ALL entities)", () -> ZeroEntityTick.HIDE_ALL_ENTITIES,
                value -> ZeroEntityTick.HIDE_ALL_ENTITIES = value, x, startY + rowGap * 5, buttonWidth);
        addToggle("Block Entity Render Killer", () -> ZeroEntityTick.HIDE_BLOCK_ENTITIES,
                value -> ZeroEntityTick.HIDE_BLOCK_ENTITIES = value, x, startY + rowGap * 6, buttonWidth);
        addToggle("First-Person Hand & Item Killer", () -> ZeroEntityTick.HIDE_FIRST_PERSON_HAND,
                value -> ZeroEntityTick.HIDE_FIRST_PERSON_HAND = value, x, startY + rowGap * 7, buttonWidth);
        addToggle("AUDIO KILLER (Minecraft music)", () -> ZeroEntityTick.DISABLE_MUSIC,
                value -> ZeroEntityTick.DISABLE_MUSIC = value, x, startY + rowGap * 8, buttonWidth);
        addToggle("ANIMATION KILLER (living models)", () -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS,
                value -> ZeroEntityTick.DISABLE_LIVING_ANIMATIONS = value, x, startY + rowGap * 9, buttonWidth);

        int halfWidth = (buttonWidth - 6) / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset Max FPS"), button -> {
            ZeroEntityTick.resetDefaults();
            this.client.setScreen(new ZeroEntityTickConfigScreen(this.parent));
        }).dimensions(x, this.height - 27, halfWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> this.client.setScreen(this.parent))
                .dimensions(x + halfWidth + 6, this.height - 27, halfWidth, 20).build());
    }

    private void addToggle(String name, BooleanSupplier current, Consumer<Boolean> setter,
                           int x, int y, int width) {
        this.addDrawableChild(ButtonWidget.builder(toggleText(name, current.getAsBoolean()), button -> {
            boolean next = !current.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleText(name, next));
            ZeroEntityTick.saveConfig();
        }).dimensions(x, y, width, 20).build());
    }

    private static Text toggleText(String name, boolean enabled) {
        return Text.literal(name + " : " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("ON = selected vanilla work is disabled. Settings save automatically."),
                this.width / 2, 24, 0xBEBEBE);

        int center = this.width / 2;
        int startY = 39;
        int rowGap = 30;
        drawDescription(context, "Blocks vanilla particle creation and rendering.", center, startY + 20);
        drawDescription(context, "Skips vanilla rain and snow rendering.", center, startY + rowGap + 20);
        drawDescription(context, "Skips vanilla sky, sun, moon, stars and clouds.", center, startY + rowGap * 2 + 20);
        drawDescription(context, "Stops vanilla mob tick and AI updates.", center, startY + rowGap * 3 + 20);
        drawDescription(context, "Stops client-world ticking for non-player entities.", center, startY + rowGap * 4 + 20);
        drawDescription(context, "Skips vanilla rendering for every entity, including players.", center, startY + rowGap * 5 + 20);
        drawDescription(context, "Skips vanilla chest, furnace, sign and other block-entity models.", center, startY + rowGap * 6 + 20);
        drawDescription(context, "Skips first-person hand and held-item rendering.", center, startY + rowGap * 7 + 20);
        drawDescription(context, "Stops Minecraft soundtrack; ordinary sound effects remain.", center, startY + rowGap * 8 + 20);
        drawDescription(context, "Skips vanilla living-entity model pose calculations.", center, startY + rowGap * 9 + 20);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawDescription(net.minecraft.client.gui.DrawContext context, String message, int x, int y) {
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(message), x, y, 0xBEBEBE);
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }
}
