package com.ArchitectsToolbox.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.ArchitectsToolbox.geometry.ShapeCases.Case;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/**
 * Each case's filled block set matches the one 2.1 produced, stored in {@code shapes-2.1.txt}. To record the file
 * again after an intended change, run {@code ./gradlew :common:26.3:test --tests '*ShapeFixtureTest*' -PrecordShapeFixtures}
 * and review the diff.
 */
class ShapeFixtureTest {
    static final String FIXTURE = "shapes-2.1.txt";
    private static final String RECORD = "atb.recordShapeFixtures";

    @TestFactory
    Stream<DynamicTest> filledBlockSetMatches21() throws IOException {
        Map<String, String> expected = read();
        assertEquals(ShapeCases.ALL.stream().map(Case::name).toList(), List.copyOf(expected.keySet()),
                "the fixture holds exactly the cases in ShapeCases");
        return ShapeCases.ALL.stream().map(c -> DynamicTest.dynamicTest(c.name(),
                () -> assertEquals(expected.get(c.name()), ShapeCases.line(c.name(), ShapeCases.blocks(c.geometry())))));
    }

    @Test
    void record() throws IOException {
        String target = System.getProperty(RECORD);
        assumeTrue(target != null, "recording only when asked");
        StringBuilder text = new StringBuilder("# Filled block sets from Architect's Toolbox 2.1, one case per line; see ShapeFixtureTest.\n");
        for (Case c : ShapeCases.ALL) {
            text.append(ShapeCases.line(c.name(), ShapeCases.blocks(c.geometry()))).append('\n');
        }
        Files.writeString(Path.of(target), text);
    }

    private static Map<String, String> read() throws IOException {
        Map<String, String> lines = new LinkedHashMap<>();
        try (InputStream in = ShapeFixtureTest.class.getResourceAsStream(FIXTURE)) {
            assertNotNull(in, FIXTURE + " is missing");
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lines.put(line.substring(0, line.indexOf('\t')), line);
                }
            }
        }
        return lines;
    }
}
