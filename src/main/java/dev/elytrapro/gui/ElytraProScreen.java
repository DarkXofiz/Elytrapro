package dev.elytrapro.gui;

import dev.elytrapro.client.ElytraProClient;
import dev.elytrapro.config.ElytraProConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

public final class ElytraProScreen extends Screen {
    private static final int BTN_W = 150;
    private static final int BTN_H = 20;
    private static final int GAP = 4;

    private final Screen parent;
    private int row;
    private int col;

    public ElytraProScreen(Screen parent) {
        super(Text.literal("ElytraPro"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ElytraProConfig c = ElytraProConfig.get();
        row = 0;
        col = 0;

        toggle("Oto fisek", () -> c.autoFirework, v -> c.autoFirework = v);
        toggle("Yerden kalkis", () -> c.launchFromGround, v -> c.launchFromGround = v);
        toggle("Fisek bitmeden yenisini basma", () -> c.skipIfBoosting, v -> c.skipIfBoosting = v);
        toggle("Agin icinde sag tik", () -> c.launchInsideCobweb, v -> c.launchInsideCobweb = v);
        toggle("Oyuncuya sag tik", () -> c.triggerOnPlayer, v -> c.triggerOnPlayer = v);
        toggle("Her bloga sag tik", () -> c.triggerOnAnyBlock, v -> c.triggerOnAnyBlock = v);
        toggle("Elde blok varken de", () -> c.triggerWithBlockInHand, v -> c.triggerWithBlockInHand = v);
        toggle("Shift basiliyken de", () -> c.allowWhileSneaking, v -> c.allowWhileSneaking = v);
        toggle("Havaya sag tik", () -> c.launchAnywhere, v -> c.launchAnywhere = v);
        toggle("Yazilar (debug)", () -> c.debug, v -> c.debug = v);
        cycle("Bekleme (tick)", () -> c.cooldownTicks, new int[]{0, 10, 20, 30, 40}, v -> c.cooldownTicks = v);
        cycle("Oyuncu menzili", () -> (int) c.playerTriggerRange, new int[]{10, 20, 40, 64, 128},
                v -> c.playerTriggerRange = v);

        addDrawableChild(ButtonWidget.builder(Text.literal("Bitti"), b -> close())
                .dimensions(width / 2 - 75, height - 28, 150, BTN_H).build());
    }

    private int x() {
        int total = BTN_W * 2 + GAP;
        return width / 2 - total / 2 + col * (BTN_W + GAP);
    }

    private int y() {
        return 36 + row * (BTN_H + GAP);
    }

    private void advance() {
        col++;
        if (col > 1) { col = 0; row++; }
    }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        ButtonWidget b = ButtonWidget.builder(label(name, get.getAsBoolean()), btn -> {
            set.accept(!get.getAsBoolean());
            btn.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(x(), y(), BTN_W, BTN_H).build();
        addDrawableChild(b);
        advance();
    }

    private void cycle(String name, IntSupplier get, int[] values, Consumer<Integer> set) {
        ButtonWidget b = ButtonWidget.builder(Text.literal(name + ": " + get.getAsInt()), btn -> {
            int cur = get.getAsInt();
            int next = values[0];
            for (int i = 0; i < values.length; i++) {
                if (values[i] > cur) { next = values[i]; break; }
            }
            set.accept(next);
            btn.setMessage(Text.literal(name + ": " + get.getAsInt()));
        }).dimensions(x(), y(), BTN_W, BTN_H).build();
        addDrawableChild(b);
        advance();
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ACIK" : "KAPALI"));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ElytraProClient.GUI_KEY != null && ElytraProClient.GUI_KEY.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ElytraProConfig.get().save();
        if (client != null) client.setScreen(parent);
    }
}
