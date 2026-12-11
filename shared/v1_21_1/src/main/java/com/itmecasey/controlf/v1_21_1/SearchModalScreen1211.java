package com.itmecasey.controlf.v1_21_1;

import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.client.SearchModalModel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Search modal for Minecraft 1.21.1.
 */
public final class SearchModalScreen1211 extends Screen {

    private static final int MODAL_W = 248;
    private static final int MODAL_H = 198;
    private static final int COLS = 9;
    private static final int CELL = 22;

    private final Screen parent;
    private final SearchModalModel model = new SearchModalModel();
    private EditBox searchBox;
    private int modalLeft;
    private int modalTop;

    public SearchModalScreen1211(Screen parent) {
        super(Component.literal("Control+F Search"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        modalLeft = (this.width - MODAL_W) / 2;
        modalTop = (this.height - MODAL_H) / 2;

        searchBox = new EditBox(this.font, modalLeft + 12, modalTop + 26, MODAL_W - 24, 18, Component.literal("Search items..."));
        searchBox.setMaxLength(128);
        searchBox.setHint(Component.literal("Type name, @mod, or #tag..."));
        searchBox.setResponder(model::updateFilter);
        addRenderableWidget(searchBox);
        setInitialFocus(searchBox);

        addRenderableWidget(Button.builder(Component.literal("Find"), btn -> submitAndClose())
                .bounds(modalLeft + 12, modalTop + MODAL_H - 28, 72, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("Clear"), btn -> {
            ControlFClient.clearHighlights();
            onClose();
        }).bounds(modalLeft + 90, modalTop + MODAL_H - 28, 72, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Close"), btn -> onClose())
                .bounds(modalLeft + MODAL_W - 76, modalTop + MODAL_H - 28, 64, 20)
                .build());
    }

    private void submitAndClose() {
        model.submitText(searchBox.getValue());
        this.minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);

        g.fill(modalLeft, modalTop, modalLeft + MODAL_W, modalTop + MODAL_H, 0xCC14161A);
        g.renderOutline(modalLeft, modalTop, MODAL_W, MODAL_H, 0xFF00FFAA);
        g.drawString(this.font, "Control+F — Find in Nearby Inventories", modalLeft + 12, modalTop + 10, 0xFFFFFFFF);

        // Render filtered item grid
        List<ItemStack> items = model.filteredItems();
        int gridX = modalLeft + 24;
        int gridY = modalTop + 52;
        ItemStack hovered = ItemStack.EMPTY;

        for (int i = 0; i < items.size() && i < 45; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int x = gridX + col * CELL;
            int y = gridY + row * CELL;
            ItemStack stack = items.get(i);
            boolean over = mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
            if (over) {
                g.fill(x - 1, y - 1, x + 17, y + 17, 0x6600FFAA);
                hovered = stack;
            }
            g.renderItem(stack, x, y);
        }

        if (!hovered.isEmpty()) {
            g.renderTooltip(this.font, hovered, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            List<ItemStack> items = model.filteredItems();
            int gridX = modalLeft + 24;
            int gridY = modalTop + 52;
            for (int i = 0; i < items.size() && i < 45; i++) {
                int col = i % COLS;
                int row = i / COLS;
                int x = gridX + col * CELL;
                int y = gridY + row * CELL;
                if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) {
                    model.submitItem(items.get(i));
                    this.minecraft.setScreen(parent);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            submitAndClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
