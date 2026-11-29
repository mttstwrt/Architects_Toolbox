package com.ArchitectsToolbox.render;

import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

/**
 * Cuts line segments off where they pass behind the camera, before they reach the game's line shader. The shader widens
 * a line by an offset at each end, and an end behind the camera mirrors its offset, which twists the drawn strip: long
 * lines change width as the view moves, and near ones become wedges.
 *
 * <p>One per mesh per frame, with that frame's matrices, view bobbing included. Not thread-safe.
 */
final class LineClip {
    /** The smallest clip-space W, the distance along the view, that an end may keep: the level's near plane. */
    private static final float NEAR = 0.05f;

    private final float x;
    private final float y;
    private final float z;
    private final float offset;
    private final float[] ends = new float[6];

    /**
     * @param clip the projection times the view rotation, for positions relative to the camera
     * @param originX the mesh origin relative to the camera, as are originY and originZ
     */
    LineClip(Matrix4fc clip, float originX, float originY, float originZ) {
        x = clip.m03();
        y = clip.m13();
        z = clip.m23();
        offset = clip.m33() + x * originX + y * originY + z * originZ - NEAR;
    }

    /**
     * The part in front of the camera of the line whose six floats start at {@code from}, or null if none is. The
     * returned array is reused by the next call.
     */
    float @Nullable [] clip(float[] lines, int from) {
        System.arraycopy(lines, from, ends, 0, 6);
        float first = x * ends[0] + y * ends[1] + z * ends[2] + offset;
        float second = x * ends[3] + y * ends[4] + z * ends[5] + offset;
        if (first < 0 && second < 0) {
            return null;
        }
        if (first < 0) {
            move(0, 3, first / (first - second));
        } else if (second < 0) {
            move(3, 0, second / (second - first));
        }
        return ends;
    }

    /** Moves the end at {@code end} the fraction {@code t} of the way to the one at {@code towards}. */
    private void move(int end, int towards, float t) {
        for (int axis = 0; axis < 3; axis++) {
            ends[end + axis] += (ends[towards + axis] - ends[end + axis]) * t;
        }
    }
}
