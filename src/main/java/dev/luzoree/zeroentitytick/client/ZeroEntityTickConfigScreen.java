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
        super(Text.literal("ZeroEntityTick - FPS Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(360, this.width - 20);
        int x = (this.width - buttonWidth) / 2;
        int startY = 45;
        int rowGap = 35;

        addToggle("Matikan Particle & Render Partikel", () -> ZeroEntityTick.DISABLE_PARTICLES,
                value -> ZeroEntityTick.DISABLE_PARTICLES = value, x, startY, buttonWidth);
        addToggle("Matikan Visual Cuaca", () -> ZeroEntityTick.DISABLE_WEATHER_VISUALS,
                value -> ZeroEntityTick.DISABLE_WEATHER_VISUALS = value, x, startY + rowGap, buttonWidth);
        addToggle("Matikan Langit & Awan", () -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS,
                value -> ZeroEntityTick.DISABLE_SKY_AND_CLOUDS = value, x, startY + rowGap * 2, buttonWidth);
        addToggle("Matikan Mob AI & Tick", () -> ZeroEntityTick.DISABLE_MOB_TICKS,
                value -> ZeroEntityTick.DISABLE_MOB_TICKS = value, x, startY + rowGap * 3, buttonWidth);
        addToggle("Hentikan Tick Semua Entity Non-Player", () -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS,
                value -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = value, x, startY + rowGap * 4, buttonWidth);
        addToggle("Sembunyikan SEMUA Entity termasuk player", () -> ZeroEntityTick.HIDE_ALL_ENTITIES,
                value -> ZeroEntityTick.HIDE_ALL_ENTITIES = value, x, startY + rowGap * 5, buttonWidth);
        addToggle("Sembunyikan Block Entity (chest/furnace/sign)", () -> ZeroEntityTick.HIDE_BLOCK_ENTITIES,
                value -> ZeroEntityTick.HIDE_BLOCK_ENTITIES = value, x, startY + rowGap * 6, buttonWidth);
        addToggle("Sembunyikan Tangan & Item First-Person", () -> ZeroEntityTick.HIDE_FIRST_PERSON_HAND,
                value -> ZeroEntityTick.HIDE_FIRST_PERSON_HAND = value, x, startY + rowGap * 7, buttonWidth);

        int halfWidth = (buttonWidth - 6) / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset Max FPS"), button -> {
            ZeroEntityTick.resetDefaults();
            this.client.setScreen(new ZeroEntityTickConfigScreen(this.parent));
        }).dimensions(x, this.height - 27, halfWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Selesai"), button -> this.client.setScreen(this.parent))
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
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("ON = visual/proses dinonaktifkan. Tersimpan otomatis."),
                this.width / 2, 30, 0xBEBEBE);

        int center = this.width / 2;
        int startY = 45;
        int rowGap = 35;
        drawDescription(context, "Blokir pembuatan dan render partikel vanilla.", center, startY + 22);
        drawDescription(context, "Hilangkan render hujan dan salju vanilla.", center, startY + rowGap + 22);
        drawDescription(context, "Hilangkan gambar langit, matahari, bulan, bintang, dan awan.", center, startY + rowGap * 2 + 22);
        drawDescription(context, "Hentikan tick mob, termasuk AI vanilla.", center, startY + rowGap * 3 + 22);
        drawDescription(context, "Bekukan semua entity selain player pada sisi world lokal.", center, startY + rowGap * 4 + 22);
        drawDescription(context, "Tidak menggambar model entity apa pun, termasuk player.", center, startY + rowGap * 5 + 22);
        drawDescription(context, "Tidak menggambar model chest, furnace, sign, dan sejenisnya.", center, startY + rowGap * 6 + 22);
        drawDescription(context, "Hilangkan tangan dan item yang dipegang dari kamera first-person.", center, startY + rowGap * 7 + 22);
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
