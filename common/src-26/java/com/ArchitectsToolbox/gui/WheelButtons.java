package com.ArchitectsToolbox.gui;

import com.mojang.blaze3d.platform.InputConstants;

/** Which mouse button clicks wheel tabs and items. 26.x numbers the left button 1, not 0 as 1.21.1 does. */
final class WheelButtons {
    private WheelButtons() {}

    static boolean clicks(int button) {
        return button == InputConstants.MOUSE_BUTTON_LEFT;
    }
}
