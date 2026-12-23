package com.itmecasey.controlf.v1_21_1;

import net.minecraft.client.gui.screens.Screen;

/**
 * Screen and widget construction, kept out of the version bridge: a dedicated server loads the bridge, and
 * Forge's verifier then loads Screen for any subclass the bridge passes or returns as one.
 */
final class ClientScreens1211 {
    private ClientScreens1211() {}

    static Screen searchModal(Screen parent) {
        return new SearchModalScreen1211(parent);
    }
}
