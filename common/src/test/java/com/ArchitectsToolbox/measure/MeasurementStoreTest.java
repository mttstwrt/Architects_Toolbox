package com.ArchitectsToolbox.measure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

/** The undo history: what Undo and Redo bring back, and what they leave alone. */
class MeasurementStoreTest {
    private static final int GREEN = 0xFF55FF55;
    private static final int BLUE = 0xFF5555FF;

    private final MeasurementStore store = new MeasurementStore();

    @Test
    void undoThenRedoReturnsTheSameMeasurements() {
        addPoints(3);
        store.edit(state -> state.start(GREEN));
        addPoints(2);
        StoreState after = store.state();

        assertTrue(store.undo());
        assertTrue(store.undo());
        assertTrue(store.redo());
        assertTrue(store.redo());
        assertEquals(after, store.state());
    }

    @Test
    void undoRemovesTheLastPoint() {
        addPoints(2);
        assertTrue(store.undo());
        assertEquals(List.of(point(0)), store.active().points());
    }

    @Test
    void newEditAfterUndoClearsRedo() {
        addPoints(2);
        store.undo();
        assertTrue(store.canRedo());

        store.editActive(m -> m.withPoint(new BlockPos(9, 9, 9)));
        assertFalse(store.canRedo());
        assertFalse(store.redo());
    }

    @Test
    void editThatChangesNothingAddsNoStep() {
        addPoints(1);
        assertFalse(store.editActive(m -> m.withPoint(point(0))), "the point is already there");
        assertTrue(store.undo());
        assertFalse(store.canUndo());
    }

    @Test
    void historyKeepsTheNewest50Steps() {
        addPoints(51);
        for (int i = 0; i < 50; i++) {
            assertTrue(store.undo(), "undo " + (i + 1));
        }
        assertFalse(store.canUndo());
        assertFalse(store.undo());
        assertEquals(List.of(point(0)), store.active().points(), "the oldest edit can no longer be undone");
    }

    @Test
    void selectingAMeasurementAddsNoStep() {
        addPoints(1);
        store.edit(state -> state.start(GREEN));
        addPoints(1);
        store.undo();
        assertTrue(store.canRedo());

        assertTrue(store.select(0));
        assertEquals(0, store.state().active());
        assertFalse(store.canRedo(), "redo belongs to the second measurement, so it waits while the first is active");
        assertTrue(store.select(1));
        assertTrue(store.canRedo(), "an edit would have cleared redo; selecting does not");
        assertTrue(store.redo());
        assertEquals(1, store.active().points().size());
    }

    @Test
    void undoAndRedoOfAWorldChangeWriteTheBlocksBackAndAgain() {
        int[] reverted = {0};
        int[] reapplied = {0};
        store.record(new MeasurementStore.WorldChange() {
            @Override
            public void revert() {
                reverted[0]++;
            }

            @Override
            public void reapply() {
                reapplied[0]++;
            }
        });

        assertTrue(store.undo());
        assertEquals(1, reverted[0]);
        assertEquals(0, reapplied[0]);
        assertTrue(store.redo());
        assertEquals(1, reverted[0]);
        assertEquals(1, reapplied[0]);
    }

    @Test
    void undoingOneMeasurementKeepsAnotherMeasurementsNewerEdits() {
        addPoints(2);                                    // A: two points
        UUID a = store.active().id();
        store.edit(state -> state.start(GREEN));         // B
        UUID b = store.active().id();
        addPoints(1);
        store.select(0);                                 // back to A
        store.select(1);                                 // B again: one more point, newer than A's edits
        store.editActive(m -> m.withPoint(new BlockPos(9, 9, 9)));
        store.select(0);

        assertTrue(store.undo());
        assertEquals(List.of(point(0)), find(a).points(), "A loses its last point");
        assertEquals(2, find(b).points().size(), "B keeps both of its points");
        assertTrue(store.undo());
        assertTrue(find(a).points().isEmpty());
        assertEquals(2, find(b).points().size());
    }

    @Test
    void undoingTheStepThatCreatedAMeasurementKeepsAnotherMeasurementsNewerEdits() {
        addPoints(1);                                    // B: the first measurement
        UUID b = store.active().id();
        store.edit(state -> state.start(GREEN));         // A is created
        UUID a = store.active().id();
        addPoints(2);
        store.select(0);
        store.editActive(m -> m.withPoint(new BlockPos(9, 9, 9)));  // B's newer edit
        store.select(1);

        assertTrue(store.undo());                        // A's second point
        assertTrue(store.undo());                        // A's first point
        assertTrue(store.undo());                        // A's creation
        assertEquals(1, store.state().measurements().size(), "A is gone");
        assertEquals(b, store.active().id());
        assertEquals(List.of(point(0), new BlockPos(9, 9, 9)), store.active().points(), "B keeps its newer point");

        assertTrue(store.redo());
        assertEquals(2, store.state().measurements().size(), "redo brings A back");
        assertEquals(a, store.active().id());
        assertEquals(List.of(point(0), new BlockPos(9, 9, 9)), find(b).points());
    }

    @Test
    void undoingTheStepThatClearedAMeasurementKeepsAnotherMeasurementsNewerEdits() {
        addPoints(2);                                    // A
        UUID a = store.active().id();
        store.edit(state -> state.start(GREEN));         // B
        UUID b = store.active().id();
        addPoints(1);
        store.edit(state -> state.start(BLUE));          // C
        UUID c = store.active().id();
        addPoints(1);
        store.select(0);
        store.edit(StoreState::removeActive);            // clear A; B becomes active
        assertEquals(b, store.active().id());
        store.editActive(m -> m.withPoint(new BlockPos(9, 9, 9)));  // B's newer edit
        store.select(1);                                 // C, so B's edit is not the one undone
        assertEquals(c, store.active().id());

        assertTrue(store.undo());
        assertEquals(List.of(a, b, c), ids(), "A is back in its place");
        assertEquals(List.of(point(0), point(1)), find(a).points());
        assertEquals(2, find(b).points().size(), "B keeps its newer point");

        assertTrue(store.redo());
        assertEquals(List.of(b, c), ids(), "redo clears A again");
        assertEquals(2, find(b).points().size());
    }

    private void addPoints(int count) {
        int from = store.active().points().size();
        for (int i = from; i < from + count; i++) {
            int index = i;
            assertTrue(store.editActive(m -> m.withPoint(point(index))));
        }
    }

    private static BlockPos point(int i) {
        return new BlockPos(i, 64, 0);
    }

    private Measurement find(UUID id) {
        return store.state().measurements().stream().filter(m -> m.id().equals(id)).findFirst()
                .orElseThrow(() -> new AssertionError("no measurement " + id));
    }

    private List<UUID> ids() {
        return store.state().measurements().stream().map(Measurement::id).toList();
    }
}
