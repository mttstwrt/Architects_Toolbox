package com.ArchitectsToolbox.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** On 26.x the left mouse button is numbered 1; before 2.1 the wheel only took button 0, so clicks did nothing (5a9456a). */
class WheelButtonsTest {
    @Test
    void leftButtonClicks() {
        assertTrue(WheelButtons.clicks(1));
    }

    @Test
    void otherButtonsDoNotClick() {
        assertFalse(WheelButtons.clicks(0));
        assertFalse(WheelButtons.clicks(2));
    }
}
