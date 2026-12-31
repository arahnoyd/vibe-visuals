package vibe;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.ModListScreen;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Component.literal("Vibe Menu")); }

    @Override
    protected void init() {
        button(0, "Одиночная игра", () -> minecraft.setScreen(new SelectWorldScreen(this)));
        button(1, "Сетевая игра", () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        button(2, "Моды", () -> minecraft.setScreen(new ModListScreen(this)));
        button(3, "Настройки", () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        button(4, "Выход", () -> minecraft.stop());
    }

    private void button(int row, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(30, height / 2 - 50 + row * 24, 160, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF1B1038, 0xFFD9685B);
        g.drawString(font, "VIBE CRAFT", 30, height / 2 - 70, 0xFFE9A8);
        super.render(g, mx, my, delta);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
