package com.ArchitectsToolbox.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    /** A divider on a block edge would share it with the hollow view's line and could be drawn behind it. */
    @Test
    void hollowViewLeavesNoLineUnderADivider() {
        WorldScene scene = build(new MeasurementScene.Shown(halved(), true, null));
        LineMesh mesh = scene.lines().getFirst();
        int outlineLines = 0;
        for (int i = 0; i < mesh.lineCount(); i++) {
            if (mesh.color(i) == Outlines.SUBDIVISION_BLUE) {
                continue;
            }
            outlineLines++;
            for (int j = 0; j < mesh.lineCount(); j++) {
                if (mesh.color(j) == Outlines.SUBDIVISION_BLUE) {
                    assertFalse(overlap(mesh, i, j), "outline line " + i + " lies under divider " + j);
                }
            }
        }
        assertTrue(outlineLines > 12, "the hollow view's block edges are still drawn");
    }

    /** The hollow view's block edges lie in the faces and cross the dividers; the dividers must be in front of them. */
    @Test
    void dividersSitJustOutsideTheFaces() {
        WorldScene scene = build(new MeasurementScene.Shown(halved(), true, null));
        LineMesh mesh = scene.lines().getFirst();
        float[] e = mesh.ends();
        float[] max = {6, 4, 8};
        for (int i = 0; i < mesh.lineCount(); i++) {
            if (mesh.color(i) != Outlines.SUBDIVISION_BLUE) {
                continue;
            }
            int o = LineMesh.endsOffset(i);
            boolean outside = false;
            for (int c = 0; c < 3; c++) {
                if (e[o + c] == e[o + 3 + c] && (e[o + c] < 0 || e[o + c] > max[c])) {
                    outside = true;
                }
            }
            assertTrue(outside, "divider " + i + " lies in a face of the box, level with the block edges");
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

    /** Whether two axis-aligned lines run along the same axis, nearly level with each other, and share more than a point. */
    private static boolean overlap(LineMesh mesh, int a, int b) {
        float[] e = mesh.ends();
        int ia = LineMesh.endsOffset(a);
        int ib = LineMesh.endsOffset(b);
        int along = -1;
        for (int c = 0; c < 3; c++) {
            boolean aRuns = Math.abs(e[ia + c] - e[ia + 3 + c]) > 0.5f;
            boolean bRuns = Math.abs(e[ib + c] - e[ib + 3 + c]) > 0.5f;
            if (aRuns != bRuns) {
                return false;
            }
            if (aRuns) {
                along = c;
            } else if (Math.abs(e[ia + c] - e[ib + c]) > 2 * Outlines.DIVIDER_LIFT) {
                return false;
            }
        }
        float aMin = Math.min(e[ia + along], e[ia + 3 + along]);
        float aMax = Math.max(e[ia + along], e[ia + 3 + along]);
        float bMin = Math.min(e[ib + along], e[ib + 3 + along]);
        float bMax = Math.max(e[ib + along], e[ib + 3 + along]);
        return Math.min(aMax, bMax) > Math.max(aMin, bMin);
    }

    private static long blueLabels(WorldScene scene) {
        return scene.labels().stream().filter(label -> label.argb() == Outlines.SUBDIVISION_BLUE).count();
    }
}
