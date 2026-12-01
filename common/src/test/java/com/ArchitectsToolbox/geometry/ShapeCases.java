package com.ArchitectsToolbox.geometry;

import com.ArchitectsToolbox.measure.Measurement;
import com.ArchitectsToolbox.measure.ShapeKind;
import com.ArchitectsToolbox.measure.ShapeOptions;
import com.ArchitectsToolbox.measure.ShapeOptions.CylinderMode;
import com.ArchitectsToolbox.measure.ShapeOptions.EllipsoidMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;

/** The measurements the shape tests and their 2.1 fixtures cover: each shape at three or more sizes, and each option that changes the blocks. */
final class ShapeCases {
    record Case(String name, ShapeKind shape, ShapeOptions options, List<BlockPos> points) {
        Shape geometry() {
            return measurement().geometry();
        }

        Measurement measurement() {
            return new Measurement(UUID.nameUUIDFromBytes(name.getBytes()), points, shape, options, Measurement.RED);
        }

        Case moved(int dx, int dy, int dz) {
            return new Case(name, shape, options, points.stream().map(p -> p.offset(dx, dy, dz)).toList());
        }
    }

    private static final ShapeOptions DEFAULT = ShapeOptions.DEFAULT;

    static final List<Case> ALL = List.of(
            of("rectangle 1x1x1", ShapeKind.RECTANGLE, DEFAULT, 0, 0, 0),
            of("rectangle 3x4x5", ShapeKind.RECTANGLE, DEFAULT, 0, 0, 0, 2, 3, 4),
            of("rectangle 7x1x2 from three points", ShapeKind.RECTANGLE, DEFAULT, 6, 0, 1, 0, 0, 0, 3, 0, 1),

            of("cylinder 5x3x5", ShapeKind.CYLINDER, DEFAULT, 0, 0, 0, 4, 2, 4),
            of("cylinder 6x4x6 even", ShapeKind.CYLINDER, DEFAULT, 0, 0, 0, 5, 3, 5),
            of("cylinder 9x2x4 oval", ShapeKind.CYLINDER, DEFAULT, 0, 0, 0, 8, 1, 3),
            of("cylinder 1x1x1", ShapeKind.CYLINDER, DEFAULT, 0, 0, 0),
            of("cylinder along X 6x5x5", ShapeKind.CYLINDER, cylinder(CylinderMode.ALONG_X), 0, 0, 0, 5, 4, 4),
            of("cylinder along Z 4x6x3", ShapeKind.CYLINDER, cylinder(CylinderMode.ALONG_Z), 0, 0, 0, 3, 5, 2),
            of("cylinder centre + rim r3 h3", ShapeKind.CYLINDER, cylinder(CylinderMode.CENTRE_RIM), 0, 0, 0, 3, 2, 1),
            of("cylinder centre + rim r0 h1", ShapeKind.CYLINDER, cylinder(CylinderMode.CENTRE_RIM), 0, 0, 0, 0, 0, 0),

            of("ellipsoid 5x5x5", ShapeKind.ELLIPSOID, DEFAULT, 0, 0, 0, 4, 4, 4),
            of("ellipsoid 6x4x8", ShapeKind.ELLIPSOID, DEFAULT, 0, 0, 0, 5, 3, 7),
            of("ellipsoid 3x7x2", ShapeKind.ELLIPSOID, DEFAULT, 0, 0, 0, 2, 6, 1),
            of("ellipsoid 1x1x1", ShapeKind.ELLIPSOID, DEFAULT, 0, 0, 0),
            of("ellipsoid centre + radius 3,2,4", ShapeKind.ELLIPSOID, ellipsoid(), 0, 0, 0, 3, 2, 4),
            of("ellipsoid centre + radius flat", ShapeKind.ELLIPSOID, ellipsoid(), 0, 0, 0, -2, 0, 3),

            of("line single point", ShapeKind.LINE, DEFAULT, 0, 0, 0),
            of("line straight 6", ShapeKind.LINE, DEFAULT, 0, 0, 0, 5, 0, 0),
            of("line diagonal 7,3,2", ShapeKind.LINE, DEFAULT, 0, 0, 0, 7, 3, 2),
            of("line through corners 4,4,0", ShapeKind.LINE, DEFAULT, 0, 0, 0, 4, 4, 0),
            of("line bent", ShapeKind.LINE, DEFAULT, 0, 0, 0, 6, 2, 0, 6, 5, 7),
            of("line tube 1", ShapeKind.LINE, tube(1, 0), 0, 0, 0, 8, 2, 3),
            of("line tube 3 bent", ShapeKind.LINE, tube(3, 0), 0, 0, 0, 6, 0, 0, 6, 0, 6),

            of("spline single point", ShapeKind.SPLINE, DEFAULT, 0, 0, 0),
            of("spline two points", ShapeKind.SPLINE, DEFAULT, 0, 0, 0, 6, 2, 1),
            of("spline three straight", ShapeKind.SPLINE, DEFAULT, 0, 0, 0, 4, 0, 0, 8, 0, 0),
            of("spline bend", ShapeKind.SPLINE, DEFAULT, 0, 0, 0, 6, 0, 0, 6, 0, 6, 12, 4, 6),
            of("spline tube 2 bend", ShapeKind.SPLINE, tube(0, 2), 0, 0, 0, 6, 3, 0, 6, 3, 6));

    private ShapeCases() {}

    private static Case of(String name, ShapeKind shape, ShapeOptions options, int... xyz) {
        List<BlockPos> points = new ArrayList<>();
        for (int i = 0; i < xyz.length; i += 3) {
            points.add(new BlockPos(xyz[i], xyz[i + 1], xyz[i + 2]));
        }
        return new Case(name, shape, options, points);
    }

    private static ShapeOptions cylinder(CylinderMode mode) {
        return new ShapeOptions(0, mode, EllipsoidMode.FIT_TO_BOX, 0, 0);
    }

    private static ShapeOptions ellipsoid() {
        return new ShapeOptions(0, CylinderMode.ALONG_Y, EllipsoidMode.CENTRE_RADIUS, 0, 0);
    }

    private static ShapeOptions tube(int line, int spline) {
        return new ShapeOptions(0, CylinderMode.ALONG_Y, EllipsoidMode.FIT_TO_BOX, line, spline);
    }

    /** The filled block set, as (x, y, z) triples sorted by y, z, x; a block visited twice appears twice. */
    static long[] blocks(Shape shape) {
        List<Long> visits = new ArrayList<>();
        ShapeBlocks.forEach(shape, (x, y, z) -> visits.add(BlockPos.asLong(x, y, z)));
        long[] sorted = visits.stream().mapToLong(Long::longValue).toArray();
        Arrays.sort(sorted);
        return sorted;
    }

    /** One fixture line: the case name, a tab, then "x,y,z" blocks separated by spaces. */
    static String line(String name, long[] blocks) {
        StringBuilder text = new StringBuilder(name).append('\t');
        for (int i = 0; i < blocks.length; i++) {
            if (i > 0) {
                text.append(' ');
            }
            text.append(BlockPos.getX(blocks[i])).append(',').append(BlockPos.getY(blocks[i])).append(',').append(BlockPos.getZ(blocks[i]));
        }
        return text.toString();
    }
}
