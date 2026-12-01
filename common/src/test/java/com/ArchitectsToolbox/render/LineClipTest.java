package com.ArchitectsToolbox.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

/** World lines with an end behind the camera are cut at the near plane (2.1, f3bd324). */
class LineClipTest {
    private static final float NEAR = 0.05f;
    /** A camera looking down -Z, as the game's projection expects. */
    private static final Matrix4fc FORWARD = new Matrix4f().perspective((float) Math.toRadians(70), 16f / 9f, NEAR, 1024f);

    @Test
    void lineThroughTheCameraIsCutAtTheNearPlaneAndKeepsItsFrontEnd() {
        float[] line = {1, 2, -10, 1, 2, 10};
        float[] clipped = new LineClip(FORWARD, 0, 0, 0).clip(line, 0);

        assertNotNull(clipped);
        assertArrayEquals(new float[] {1, 2, -10}, slice(clipped, 0), 1e-5f, "the end in front is unchanged");
        assertEquals(NEAR, w(FORWARD, slice(clipped, 3)), 1e-4f, "the end behind is moved to the near plane");
        assertEquals(1f, clipped[3], 1e-4f, "the cut end stays on the line");
        assertEquals(2f, clipped[4], 1e-4f, "the cut end stays on the line");
    }

    @Test
    void eitherEndCanBeTheOneBehind() {
        float[] line = {0, 0, 10, 4, 0, -10};
        float[] clipped = new LineClip(FORWARD, 0, 0, 0).clip(line, 0);

        assertNotNull(clipped);
        assertEquals(NEAR, w(FORWARD, slice(clipped, 0)), 1e-4f);
        assertArrayEquals(new float[] {4, 0, -10}, slice(clipped, 3), 1e-5f);
    }

    @Test
    void lineWhollyInFrontIsUnchanged() {
        float[] line = {-3, 1, -2, 5, -1, -40};
        float[] clipped = new LineClip(FORWARD, 0, 0, 0).clip(line, 0);

        assertNotNull(clipped);
        assertArrayEquals(line, clipped, 0f);
    }

    @Test
    void lineWhollyBehindIsDropped() {
        assertNull(new LineClip(FORWARD, 0, 0, 0).clip(new float[] {0, 0, 1, 3, 3, 20}, 0));
    }

    @Test
    void readsTheLineAtItsOffsetAndHonoursTheMeshOrigin() {
        // The camera looks along +X; the mesh origin is 100 blocks behind it, so mesh x 90 is 10 blocks behind the camera.
        Matrix4f turned = new Matrix4f(FORWARD).rotateY((float) Math.toRadians(90));
        float[] lines = {9, 9, 9, 9, 9, 9, 90, 0, 0, 110, 0, 0};
        float[] clipped = new LineClip(turned, -100, 0, 0).clip(lines, 6);

        assertNotNull(clipped);
        assertEquals(NEAR, w(turned, new float[] {clipped[0] - 100, clipped[1], clipped[2]}), 1e-4f);
        assertArrayEquals(new float[] {110, 0, 0}, slice(clipped, 3), 1e-5f);
    }

    private static float[] slice(float[] values, int from) {
        return new float[] {values[from], values[from + 1], values[from + 2]};
    }

    /** Clip-space W of a position relative to the camera: its distance along the view. */
    private static float w(Matrix4fc clip, float[] position) {
        return clip.transform(new Vector4f(position[0], position[1], position[2], 1)).w;
    }
}
