package com.ArchitectsToolbox.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ArchitectsToolbox.client.Operations;
import com.ArchitectsToolbox.client.TestOperations;
import com.ArchitectsToolbox.measure.ShapeKind;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pointing, scrolling, releasing and clicking on the wheel, through its real pages. The pointer goes where an item is
 * drawn: items are wedges clockwise from the top, so item i of n is centred i + 0.5 n-ths of a turn round.
 */
class WheelTest {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    /** The wheel's centre on this canvas: the middle, moved down half a tab. */
    private static final int CENTRE_X = WIDTH / 2;
    private static final int CENTRE_Y = HEIGHT / 2 + 7;
    private static final int EDIT = 0;
    private static final int SHAPE = 1;
    private static final int WORLD = 3;
    private static final int ACTIVE_MEASUREMENT = 2;
    private static final int UNDO = 5;
    private static final int STRUCTURES = 2;

    private Operations ops;
    private Wheel wheel;
    private RecordingCanvas canvas;

    @BeforeEach
    void open() {
        ops = TestOperations.create();
        wheel = new Wheel(ops);
        wheel.opened();
        canvas = new RecordingCanvas(WIDTH, HEIGHT);
    }

    @Test
    void releaseAfterShiftScrollOverActiveMeasurementKeepsTheMeasurementScrolledTo() {
        startMeasurements(3);
        assertEquals(2, ops.store().state().active());

        pointAt(EDIT, ACTIVE_MEASUREMENT);
        wheel.scroll(1, true);
        assertEquals(0, ops.store().state().active(), "Shift+scroll steps to the next measurement, round to the first");

        wheel.release();
        assertEquals(0, ops.store().state().active(), "releasing does not step again");
    }

    @Test
    void releaseAfterShiftScrollOverStructuresLeavesStructuresAsTheyWere() {
        ops.views().toggleStructures();
        pointAt(WORLD, STRUCTURES);
        wheel.scroll(1, true);
        assertTrue(ops.views().structurePieces(), "Shift+scroll shows the pieces");

        wheel.release();
        assertTrue(ops.views().structures(), "releasing does not toggle Structures");
    }

    @Test
    void releaseWithoutScrollingRunsTheItem() {
        ops.views().toggleStructures();
        pointAt(WORLD, STRUCTURES);

        wheel.release();
        assertFalse(ops.views().structures());
    }

    @Test
    void releaseAfterShiftScrollOverAShapeStillPicksTheShape() {
        pointAt(SHAPE, 1);
        wheel.scroll(1, true);
        assertTrue(ops.active().options().modified(ShapeKind.CYLINDER), "Shift+scroll changes the cylinder's option");

        wheel.release();
        assertEquals(ShapeKind.CYLINDER, ops.active().shape());
    }

    @Test
    void scrolledChoiceOnlyHoldsForTheWheelOpeningItWasMadeIn() {
        ops.views().toggleStructures();
        pointAt(WORLD, STRUCTURES);
        wheel.scroll(1, true);
        wheel.release();

        wheel.opened();
        hover(STRUCTURES, 3);
        wheel.release();
        assertFalse(ops.views().structures(), "the next opening runs Structures on release again");
    }

    @Test
    void clickOnATabTurnsToThatPage() {
        // Off, Structures asks the game whether this is singleplayer; on, it needs no game to draw.
        ops.views().toggleStructures();
        wheel.draw(canvas, 0, 0);
        RecordingCanvas.Text tab = canvas.find("architects_toolbox.wheel.page.world");

        assertFalse(wheel.click(canvas, tab.x() + 1, tab.y() + 1), "a tab click leaves the wheel open");
        canvas.texts.clear();
        wheel.draw(canvas, 0, 0);
        // Without the game's language files a label is its key; Biomes is the World item whose key fits on one line.
        canvas.find("architects_toolbox.wheel.biomes");
    }

    @Test
    void clickOnAnEnabledItemRunsItOnce() {
        ops.views().toggleStructures();
        turnTo(WORLD);
        int[] at = itemCentre(STRUCTURES, 3);

        assertTrue(wheel.click(canvas, at[0], at[1]), "the wheel closes after an item runs");
        assertFalse(ops.views().structures(), "Structures toggled exactly once");
    }

    @Test
    void clickOnADisabledItemDoesNothing() {
        int[] at = itemCentre(UNDO, 10);

        assertFalse(wheel.click(canvas, at[0], at[1]));
        assertFalse(ops.store().canUndo());
    }

    private void startMeasurements(int count) {
        for (int i = 0; i < count; i++) {
            ops.addPoint(new BlockPos(i, 64, 0));
            if (i < count - 1) {
                ops.store().edit(state -> state.start(0xFF55FF55));
            }
        }
    }

    private void turnTo(int page) {
        for (int i = 0; i < page; i++) {
            wheel.scroll(-1, false);
        }
        wheel.draw(canvas, 0, 0);
    }

    /** Opens the page and moves the pointer onto the item, as drawing a frame does. */
    private void pointAt(int page, int item) {
        turnTo(page);
        int count = switch (page) {
            case EDIT -> 10;
            case SHAPE -> 5;
            case WORLD -> 3;
            default -> throw new IllegalArgumentException();
        };
        hover(item, count);
    }

    /** Moves the pointer onto an item of the page showing; the wheel keeps its page between openings. */
    private void hover(int item, int count) {
        int[] at = itemCentre(item, count);
        wheel.draw(canvas, at[0], at[1]);
    }

    private static int[] itemCentre(int item, int count) {
        double turn = 2 * Math.PI * (item + 0.5) / count;
        int radius = 100;
        return new int[] {CENTRE_X + (int) Math.round(Math.sin(turn) * radius), CENTRE_Y - (int) Math.round(Math.cos(turn) * radius)};
    }
}
