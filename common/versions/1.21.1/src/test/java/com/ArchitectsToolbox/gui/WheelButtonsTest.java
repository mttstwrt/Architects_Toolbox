package com.ArchitectsToolbox.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** On 1.21.1 the left mouse button is numbered 0. */
class WheelButtonsTest {
    @Test
    void leftButtonClicks() {
        assertTrue(WheelButtons.clicks(0));
    }

    @Test
    void otherButtonsDoNotClick() {
        assertFalse(WheelButtons.clicks(1));
    }
}
