package com.ArchitectsToolbox.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.ArchitectsToolbox.client.ToolboxConfig.GhostStyle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The settings file, config/architects_toolbox.json, loads as 2.1 loads it. */
class ToolboxConfigTest {
    private static final ToolboxConfig DEFAULT = ToolboxConfig.DEFAULT;
    /** Every setting differs from its default, so a test can tell which ones fell back. */
    private static final ToolboxConfig CUSTOM = new ToolboxConfig(GhostStyle.WIREFRAME, 0.25f, true,
            List.of(0xFF123456, 0xFF55FF55), 40);
    private static final String CUSTOM_PALETTE = "[\"#123456\", \"green\"]";

    @TempDir
    Path dir;

    @Test
    void missingFileLoadsTheDefaults() {
        assertEquals(DEFAULT, ToolboxConfig.load(dir.resolve("architects_toolbox.json")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"ghostBlockOpacity\": ", "not json at all {", "[1, 2, 3]", "{\"ghostBlockRenderMode\": {}}"})
    void fileThatIsNotValidSettingsLoadsTheDefaults(String text) throws IOException {
        assertEquals(DEFAULT, load(text));
    }

    @Test
    void emptyFileLoadsTheDefaults() throws IOException {
        assertEquals(DEFAULT, load(""));
    }

    @Test
    void fileWithOnlyThe100KeysKeepsThemAndDefaultsTheRest() throws IOException {
        ToolboxConfig loaded = load("{\"ghostBlockRenderMode\": \"WIREFRAME\", \"ghostBlockOpacity\": 0.8}");

        assertEquals(new ToolboxConfig(GhostStyle.WIREFRAME, 0.8f, DEFAULT.placeReplaces(), DEFAULT.palette(),
                DEFAULT.measurementLimit()), loaded);
    }

    @Test
    void customFileLoadsEverySetting() throws IOException {
        assertEquals(CUSTOM, load(custom("0.25", CUSTOM_PALETTE, "40")));
    }

    @Test
    void opacityAboveOneIsClampedToOne() throws IOException {
        assertEquals(CUSTOM.withGhostOpacity(1.0f), load(custom("1.5", CUSTOM_PALETTE, "40")));
    }

    @Test
    void opacityBelowZeroIsClampedToZero() throws IOException {
        assertEquals(CUSTOM.withGhostOpacity(0.0f), load(custom("-2", CUSTOM_PALETTE, "40")));
    }

    @Test
    void bareNanOpacityLoadsTheDefaultOpacity() throws IOException {
        assertEquals(CUSTOM.withGhostOpacity(DEFAULT.ghostOpacity()), load(custom("NaN", CUSTOM_PALETTE, "40")));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "[]",                                  // empty
            "[\"#80FF0000\"]",                     // see-through: alpha cannot be written
            "[\"red\", \"#12345\"]",               // one bad entry spoils the list
            "[\"red\", \"not a colour\"]",
            "[\"red\", null]",
            // more than 16 colours
            "[\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\",\"red\"]"})
    void badPaletteLoadsTheDefaultPalette(String palette) throws IOException {
        assertEquals(CUSTOM.withPalette(DEFAULT.palette()), load(custom("0.25", palette, "40")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "257", "100000"})
    void measurementLimitOutsideOneTo256LoadsTheDefaultLimit(String limit) throws IOException {
        assertEquals(CUSTOM.withMeasurementLimit(DEFAULT.measurementLimit()), load(custom("0.25", CUSTOM_PALETTE, limit)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "256"})
    void measurementLimitAtTheEndsIsKept(String limit) throws IOException {
        assertEquals(CUSTOM.withMeasurementLimit(Integer.parseInt(limit)), load(custom("0.25", CUSTOM_PALETTE, limit)));
    }

    @Test
    void savingAndLoadingReturnsTheSameSettings() {
        Path file = dir.resolve("config").resolve("architects_toolbox.json");
        CUSTOM.save(file);
        assertEquals(CUSTOM, ToolboxConfig.load(file));

        DEFAULT.save(file);
        assertEquals(DEFAULT, ToolboxConfig.load(file));
    }

    private ToolboxConfig load(String text) throws IOException {
        Path file = dir.resolve("architects_toolbox.json");
        Files.writeString(file, text);
        return ToolboxConfig.load(file);
    }

    private static String custom(String opacity, String palette, String limit) {
        return """
                {
                  "ghostBlockRenderMode": "WIREFRAME",
                  "ghostBlockOpacity": %s,
                  "placeReplacesBlocks": true,
                  "measurementPalette": %s,
                  "measurementLimit": %s
                }""".formatted(opacity, palette, limit);
    }
}
