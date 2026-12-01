package com.ArchitectsToolbox.client;

import com.ArchitectsToolbox.measure.MeasurementStore;
import com.ArchitectsToolbox.measure.ViewSettings;

/** Operations over a fresh store and views, with the default settings, for tests outside this package. */
public final class TestOperations {
    private TestOperations() {}

    public static Operations create() {
        MeasurementStore store = new MeasurementStore();
        return new Operations(store, new ViewSettings(store::active), new WorldPlacer(), () -> ToolboxConfig.DEFAULT);
    }
}
