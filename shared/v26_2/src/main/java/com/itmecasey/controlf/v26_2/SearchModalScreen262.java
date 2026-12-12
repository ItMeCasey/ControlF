package com.itmecasey.controlf.v26_2;

import com.mojang.blaze3d.platform.InputConstants;
import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.client.SearchModalModel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Search modal for Minecraft 26.2 and 26.3.
 */
public final class SearchModalScreen262 extends Screen {

    private static final int MODAL_W = 248;
    private static final int MODAL_H = 198;
    private static final int COLS = 9;
    private static final int CELL = 22;

    private final Screen parent;
    private final SearchModalModel model = new SearchModalModel();
    private EditBox searchBox;
    private int modalLeft;
    private int modalTop;

    public SearchModalScreen262(Screen parent) {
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
        this.minecraft.setScreenAndShow(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        g.fill(modalLeft, modalTop, modalLeft + MODAL_W, modalTop + MODAL_H, 0xCC14161A);
        g.outline(modalLeft, modalTop, MODAL_W, MODAL_H, 0xFF00FFAA);
        g.text(this.font, "Control+F — Find in Nearby Inventories", modalLeft + 12, modalTop + 10, 0xFFFFFFFF, false);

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
            g.item(stack, x, y);
        }

        if (!hovered.isEmpty()) {
            g.setTooltipForNextFrame(this.font, hovered, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (uiButton(event.button()) == 0) {
            double mouseX = event.x();
            double mouseY = event.y();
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
                    this.minecraft.setScreenAndShow(parent);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == ControlFConstants.KEY_ENTER || keyCode == ControlFConstants.KEY_KP_ENTER) {
            submitAndClose();
            return true;
        }
        if (keyCode == ControlFConstants.KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * The game's mouse button as the shared screens number it (0 left, 1 right, 2 middle). 26.3 numbers them 1, 3, 2.
     * Looked up by name at run time: InputConstants.MOUSE_BUTTON_* would be copied into the class at compile time,
     * and the combined jar runs this class on versions other than the one it was compiled for.
     */
    private static int uiButton(int button) {
        if (button == InputConstants.getKey("key.mouse.left").getValue()) {
            return 0;
        }
        if (button == InputConstants.getKey("key.mouse.right").getValue()) {
            return 1;
        }
        return button == InputConstants.getKey("key.mouse.middle").getValue() ? 2 : button;
    }
}
