package com.ArchitectsToolbox.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.ArchitectsToolbox.measure.Measurement;
import java.util.List;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

/** Rectangle subdivisions in each view of a measurement. */
class MeasurementSceneTest {
    /** A 6×4×8 rectangle cut in two: one blue ring of 4 lines across each axis. */
    private static final Measurement HALVED = Measurement.empty(Measurement.RED)
            .withPoint(new BlockPos(0, 0, 0))
            .withPoint(new BlockPos(5, 3, 7));
    private static final int RING_LINES = 3 * 4;
    private static final int SIZE_LABELS = 3;

    private static Measurement halved() {
        return HALVED.withOptions(HALVED.options().stepSubdivisions(1));
    }

    @Test
    void outlineShowsSubdivisions() {
        WorldScene scene = build(new MeasurementScene.Shown(halved(), false, null));
        assertEquals(RING_LINES, blueLines(scene));
        assertEquals(SIZE_LABELS, blueLabels(scene));
    }

    @Test
    void hollowViewShowsSubdivisions() {
        WorldScene scene = build(new MeasurementScene.Shown(halved(), true, null));
        assertEquals(RING_LINES, blueLines(scene));
        assertEquals(SIZE_LABELS, blueLabels(scene));
    }

    /** The dividers lie on and cross the hollow view's block edges; drawn in front, the blue is not hidden by red. */
    @Test
    void dividersAreDrawnInFrontOfTheShapeLines() {
        for (boolean hollow : new boolean[] {false, true}) {
            WorldScene scene = build(new MeasurementScene.Shown(halved(), hollow, null));
            int front = 0;
            for (LineMesh mesh : scene.lines()) {
                for (int i = 0; i < mesh.lineCount(); i++) {
                    boolean divider = mesh.color(i) == Outlines.SUBDIVISION_BLUE;
                    assertEquals(divider, mesh.drawnInFront(), "hollow " + hollow + ": line " + i);
                    if (divider) {
                        front++;
                    }
                }
            }
            assertEquals(RING_LINES, front);
        }
    }

    @Test
    void layerViewLeavesSubdivisionsOut() {
        WorldScene scene = build(new MeasurementScene.Shown(halved(), true, 1));
        assertEquals(0, blueLines(scene));
        assertEquals(0, blueLabels(scene));
    }

    private static WorldScene build(MeasurementScene.Shown shown) {
        MeasurementScene.Input input = new MeasurementScene.Input(List.of(shown), null, List.of(), null, null, false, 1f);
        MeasurementScene.Result result = MeasurementScene.build(input, () -> false);
        assertNull(result.warning());
        return result.scene();
    }

    private static int blueLines(WorldScene scene) {
        int count = 0;
        for (LineMesh mesh : scene.lines()) {
            for (int i = 0; i < mesh.lineCount(); i++) {
                if (mesh.color(i) == Outlines.SUBDIVISION_BLUE) {
                    count++;
                }
            }
        }
        return count;
    }

    private static long blueLabels(WorldScene scene) {
        return scene.labels().stream().filter(label -> label.argb() == Outlines.SUBDIVISION_BLUE).count();
    }
}
