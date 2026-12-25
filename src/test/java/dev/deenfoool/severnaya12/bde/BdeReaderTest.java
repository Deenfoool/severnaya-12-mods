package dev.deenfoool.severnaya12.bde;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

final class BdeReaderTest {
    private final BdeReader reader = new BdeReader();

    @Test
    void readsMinimalRawJson() throws Exception {
        String json = """
            [{"isCollection":true,"name":"Test","children":[
              {"isBlockDisplay":true,"defaultBlockState":{"name":"stone"},
               "transforms":[1,0,0,2, 0,1,0,3, 0,0,1,4, 0,0,0,1]}]}]
            """;
        BdeScene parsed = reader.read(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
        assertEquals(1, parsed.blocks().size());
        assertEquals(2, parsed.blocks().get(0).transform()[3]);
        assertEquals(3, parsed.blocks().get(0).transform()[7]);
        assertEquals(4, parsed.blocks().get(0).transform()[11]);
    }

    @Test
    void rejectsTruncatedPrj2() {
        assertThrows(IOException.class, () -> reader.read(
                new ByteArrayInputStream("PRJ2".getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void readsBundledV23() throws Exception {
        try (var stream = getClass().getResourceAsStream("/assets/severnaya12/levels/station.bdengine")) {
            assertNotNull(stream);
            BdeScene parsed = reader.read(stream);
            assertEquals(923, parsed.blocks().size());
            assertEquals(4202, parsed.headCount());
            assertEquals(18, parsed.markerCount());
            assertEquals(9, parsed.labelCount());
            assertEquals(681, parsed.textureCount());
        }
    }
}
