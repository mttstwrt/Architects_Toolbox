package com.ArchitectsToolbox.gui;

/** Which mouse button clicks wheel tabs and items. 1.21.1 numbers the left button 0; 26.x numbers it 1. */
final class WheelButtons {
    private WheelButtons() {}

    static boolean clicks(int button) {
        return button == 0;
    }
}
