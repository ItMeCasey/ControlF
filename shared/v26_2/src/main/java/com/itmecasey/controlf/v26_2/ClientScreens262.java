package com.itmecasey.controlf.v26_2;

import net.minecraft.client.gui.screens.Screen;

/**
 * Screen and widget construction, kept out of the version bridge: a dedicated server loads the bridge, and
 * Forge's verifier then loads Screen for any subclass the bridge passes or returns as one.
 */
final class ClientScreens262 {
    private ClientScreens262() {}

    static Screen searchModal(Screen parent) {
        return new SearchModalScreen262(parent);
    }
}
