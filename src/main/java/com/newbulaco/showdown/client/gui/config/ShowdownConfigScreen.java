package com.newbulaco.showdown.client.gui.config;

import com.newbulaco.showdown.config.ShowdownClientConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

// opened from the Config button on the mod's entry in the Mods menu
public class ShowdownConfigScreen extends Screen {
    private static final String KEY = "config.cobblemon_showdown.";
    private static final int BUTTON_W = 150;
    private static final int ROW_H = 24;

    private final Screen parent;

    public ShowdownConfigScreen(Screen parent) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
    }

    public static void register() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ShowdownConfigScreen(parent)));
    }

    @Override
    protected void init() {
        // two columns, same as vanilla option screens
        int i = 0;
        for (var entry : ShowdownClientConfig.TOGGLES.entrySet()) {
            var value = entry.getValue();
            String key = KEY + entry.getKey();
            int x = width / 2 - BUTTON_W - 5 + (i % 2) * (BUTTON_W + 10);
            int y = 40 + (i / 2) * ROW_H;
            addRenderableWidget(CycleButton.onOffBuilder(value.get())
                    .withTooltip(v -> Tooltip.create(Component.translatable(key + ".tooltip")))
                    .create(x, y, BUTTON_W, 20, Component.translatable(key), (b, v) -> {
                        value.set(v);
                        value.save();
                    }));
            i++;
        }

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(width / 2 - 100, height - 28, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g);
        g.drawCenteredString(font, title, width / 2, 16, 0xFFFFFF);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
