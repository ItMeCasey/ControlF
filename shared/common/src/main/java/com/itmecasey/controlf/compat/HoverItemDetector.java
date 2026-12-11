package com.itmecasey.controlf.compat;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Detects the ItemStack currently under the mouse cursor in:
 * - Standard Minecraft container/inventory slots
 * - BEI (Barely Enough Items) ghost items & bookmarks
 * - JEI (Just Enough Items) ingredient & bookmark overlays
 * - REI (Roughly Enough Items) entry overlays
 * - EMI hovered stack API
 */
public final class HoverItemDetector {

    private HoverItemDetector() {}

    public static ItemStack detect(AbstractContainerScreen<?> screen, double mouseX, double mouseY) {
        if (screen == null) {
            return ItemStack.EMPTY;
        }

        // 1. Standard container slot under mouse
        ItemStack slotStack = detectContainerSlot(screen);
        if (!slotStack.isEmpty()) {
            return slotStack;
        }

        // 2. BEI (Barely Enough Items)
        ItemStack beiStack = detectBei(screen, mouseX, mouseY);
        if (!beiStack.isEmpty()) {
            return beiStack;
        }

        // 3. EMI
        ItemStack emiStack = detectEmi();
        if (!emiStack.isEmpty()) {
            return emiStack;
        }

        // 4. JEI
        ItemStack jeiStack = detectJei();
        if (!jeiStack.isEmpty()) {
            return jeiStack;
        }

        // 5. REI
        ItemStack reiStack = detectRei();
        if (!reiStack.isEmpty()) {
            return reiStack;
        }

        return ItemStack.EMPTY;
    }

    private static ItemStack detectContainerSlot(AbstractContainerScreen<?> screen) {
        try {
            // Try public/NeoForge/Forge getSlotUnderMouse() first
            Method m = AbstractContainerScreen.class.getMethod("getSlotUnderMouse");
            Object slot = m.invoke(screen);
            if (slot instanceof Slot s && s.hasItem()) {
                return s.getItem();
            }
        } catch (Throwable ignored) {
        }
        // Fallback: inspect hoveredSlot field via reflection
        for (Field f : AbstractContainerScreen.class.getDeclaredFields()) {
            if (f.getType() == Slot.class) {
                try {
                    f.setAccessible(true);
                    Object slot = f.get(screen);
                    if (slot instanceof Slot s && s.hasItem()) {
                        return s.getItem();
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack detectBei(AbstractContainerScreen<?> screen, double mouseX, double mouseY) {
        try {
            Class<?> browserPanel = Class.forName("com.itmecasey.bei.client.BrowserPanel");
            Method hovered = browserPanel.getMethod("hovered", AbstractContainerScreen.class, double.class, double.class);
            Object res = hovered.invoke(null, screen, mouseX, mouseY);
            if (res instanceof ItemStack stack && !stack.isEmpty()) {
                return stack;
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack detectEmi() {
        try {
            Class<?> emiApi = Class.forName("dev.emi.emi.api.EmiApi");
            Object hovered = emiApi.getMethod("getHoveredStack", boolean.class).invoke(null, true);
            if (hovered != null) {
                Object emiStack = hovered.getClass().getMethod("getStack").invoke(hovered);
                if (emiStack != null) {
                    @SuppressWarnings("unchecked")
                    java.util.List<Object> stacks = (java.util.List<Object>) emiStack.getClass().getMethod("getEmiStacks").invoke(emiStack);
                    if (stacks != null && !stacks.isEmpty()) {
                        Object itemStack = stacks.get(0).getClass().getMethod("getItemStack").invoke(stacks.get(0));
                        if (itemStack instanceof ItemStack s && !s.isEmpty()) {
                            return s;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack detectJei() {
        try {
            Class<?> runtimeHolder = Class.forName("mezz.jei.common.Internal");
            Optional<?> opt = (Optional<?>) runtimeHolder.getMethod("getJeiRuntime").invoke(null);
            if (opt.isPresent()) {
                Object runtime = opt.get();
                Object ingOverlay = runtime.getClass().getMethod("getIngredientListOverlay").invoke(runtime);
                ItemStack fromOverlay = extractJeiTypedIngredient(ingOverlay);
                if (!fromOverlay.isEmpty()) {
                    return fromOverlay;
                }
                Object bookmarkOverlay = runtime.getClass().getMethod("getBookmarkOverlay").invoke(runtime);
                return extractJeiTypedIngredient(bookmarkOverlay);
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack extractJeiTypedIngredient(Object overlay) {
        if (overlay == null) return ItemStack.EMPTY;
        try {
            Optional<?> under = (Optional<?>) overlay.getClass().getMethod("getIngredientUnderMouse").invoke(overlay);
            if (under.isPresent()) {
                Object typed = under.get();
                Object ing = typed.getClass().getMethod("getIngredient").invoke(typed);
                if (ing instanceof ItemStack s && !s.isEmpty()) {
                    return s;
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack detectRei() {
        try {
            Class<?> reiRuntime = Class.forName("me.shedaniel.rei.api.client.REIRuntime");
            Object instance = reiRuntime.getMethod("getInstance").invoke(null);
            Optional<?> overlayOpt = (Optional<?>) instance.getClass().getMethod("getOverlay").invoke(instance);
            if (overlayOpt.isPresent()) {
                Object overlay = overlayOpt.get();
                Object entryList = overlay.getClass().getMethod("getEntryList").invoke(overlay);
                Object focused = entryList.getClass().getMethod("getFocusedStack").invoke(entryList);
                if (focused != null) {
                    Object val = focused.getClass().getMethod("getValue").invoke(focused);
                    if (val instanceof ItemStack s && !s.isEmpty()) {
                        return s;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }
}
