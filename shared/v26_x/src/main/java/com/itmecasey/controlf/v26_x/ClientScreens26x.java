package com.itmecasey.controlf.v26_x;

import net.minecraft.client.gui.screens.Screen;

/**
 * Screen and widget construction, kept out of the version bridge: a dedicated server loads the bridge, and
 * Forge's verifier then loads Screen for any subclass the bridge passes or returns as one.
 */
final class ClientScreens26x {
    private ClientScreens26x() {}

    static Screen searchModal(Screen parent) {
        return new SearchModalScreen26x(parent);
    }
}
