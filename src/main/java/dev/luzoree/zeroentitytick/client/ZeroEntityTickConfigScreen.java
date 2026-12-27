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
        int buttonWidth = Math.min(340, this.width - 24);
        int x = (this.width - buttonWidth) / 2;
        int startY = 62;
        int rowGap = 45;

        addToggle("Matikan Particle & Render Partikel", () -> ZeroEntityTick.DISABLE_PARTICLES,
                value -> ZeroEntityTick.DISABLE_PARTICLES = value, x, startY, buttonWidth);
        addToggle("Matikan Visual Cuaca", () -> ZeroEntityTick.DISABLE_WEATHER_VISUALS,
                value -> ZeroEntityTick.DISABLE_WEATHER_VISUALS = value, x, startY + rowGap, buttonWidth);
        addToggle("Matikan Mob AI & Tick", () -> ZeroEntityTick.DISABLE_MOB_TICKS,
                value -> ZeroEntityTick.DISABLE_MOB_TICKS = value, x, startY + rowGap * 2, buttonWidth);
        addToggle("Hentikan Tick Semua Entity Non-Player", () -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS,
                value -> ZeroEntityTick.DISABLE_NON_PLAYER_ENTITY_TICKS = value, x, startY + rowGap * 3, buttonWidth);
        addToggle("Sembunyikan SEMUA Entity (termasuk player)", () -> ZeroEntityTick.HIDE_ALL_ENTITIES,
                value -> ZeroEntityTick.HIDE_ALL_ENTITIES = value, x, startY + rowGap * 4, buttonWidth);
        addToggle("Sembunyikan Block Entity (chest, furnace, dll.)", () -> ZeroEntityTick.HIDE_BLOCK_ENTITIES,
                value -> ZeroEntityTick.HIDE_BLOCK_ENTITIES = value, x, startY + rowGap * 5, buttonWidth);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Selesai"), button -> this.client.setScreen(this.parent))
                .dimensions(x, this.height - 28, buttonWidth, 20).build());
    }

    private void addToggle(String name, BooleanSupplier current, Consumer<Boolean> setter,
                           int x, int y, int width) {
        this.addDrawableChild(ButtonWidget.builder(toggleText(name, current.getAsBoolean()), button -> {
            boolean next = !current.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleText(name, next));
            ZeroEntityTick.saveConfig();
        }).dimensions(x, y, width, 22).build());
    }

    private static Text toggleText(String name, boolean enabled) {
        return Text.literal(name + " : " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("ON = fitur dinonaktifkan/disembunyikan. Tersimpan otomatis."),
                this.width / 2, 39, 0xBEBEBE);

        int center = this.width / 2;
        int startY = 62;
        int rowGap = 45;
        drawDescription(context, "Mencegah partikel dibuat dan menggambar partikel.", center, startY + 25);
        drawDescription(context, "Menghentikan render hujan dan salju vanilla.", center, startY + rowGap + 25);
        drawDescription(context, "Menghentikan tick mob beserta AI vanilla.", center, startY + rowGap * 2 + 25);
        drawDescription(context, "Membekukan non-player entity; player lokal tetap dapat bergerak.", center, startY + rowGap * 3 + 25);
        drawDescription(context, "Menghentikan render semua entity, termasuk player dan item.", center, startY + rowGap * 4 + 25);
        drawDescription(context, "Menghilangkan model chest, furnace, sign, dan block entity lainnya.", center, startY + rowGap * 5 + 25);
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
