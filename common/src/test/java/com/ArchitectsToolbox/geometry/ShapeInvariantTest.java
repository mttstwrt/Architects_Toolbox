package com.ArchitectsToolbox.geometry;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ArchitectsToolbox.geometry.ShapeCases.Case;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/** Rules every shape keeps, checked on every fixture case. */
class ShapeInvariantTest {
    /** Moves that take the small cases across 0 on every axis, and far from the origin. */
    private static final int[][] MOVES = {{-3, -2, -4}, {-7, 5, -1}, {-1_000, -80, 1_000}, {29_999_000, 300, -29_999_000}};

    @TestFactory
    Stream<DynamicTest> eachBlockIsVisitedOnce() {
        return cases(c -> {
            long[] blocks = ShapeCases.blocks(c.geometry());
            assertEquals(Arrays.stream(blocks).distinct().count(), blocks.length, "a block was visited twice");
        });
    }

    @TestFactory
    Stream<DynamicTest> layerByLayerIsTheWholeShape() {
        return cases(c -> {
            Shape shape = c.geometry();
            BlockBox box = shape.bounds();
            List<Long> visits = new ArrayList<>();
            for (int y = box.minY() - 1; y <= box.maxY() + 1; y++) {
                int layer = y;
                ShapeBlocks.forEachInLayer(shape, layer, (x, by, z) -> {
                    assertEquals(layer, by, "a block from another layer");
                    visits.add(BlockPos.asLong(x, by, z));
                    return true;
                });
            }
            long[] layered = visits.stream().mapToLong(Long::longValue).toArray();
            Arrays.sort(layered);
            assertArrayEquals(ShapeCases.blocks(shape), layered);
        });
    }

    @TestFactory
    Stream<DynamicTest> movingThePointsMovesTheBlocks() {
        return cases(c -> {
            long[] original = ShapeCases.blocks(c.geometry());
            for (int[] move : MOVES) {
                long[] expected = Arrays.stream(original)
                        .map(p -> BlockPos.offset(p, move[0], move[1], move[2])).sorted().toArray();
                assertArrayEquals(expected, ShapeCases.blocks(c.moved(move[0], move[1], move[2]).geometry()),
                        () -> "moved by " + Arrays.toString(move));
            }
        });
    }

    @TestFactory
    Stream<DynamicTest> everyBlockIsInsideTheBounds() {
        return cases(c -> {
            Shape shape = c.geometry();
            for (long p : ShapeCases.blocks(shape)) {
                assertTrue(shape.bounds().contains(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p)));
            }
        });
    }

    private interface Check {
        void run(Case c) throws Throwable;
    }

    private static Stream<DynamicTest> cases(Check check) {
        return ShapeCases.ALL.stream().map(c -> DynamicTest.dynamicTest(c.name(), () -> check.run(c)));
    }
}
