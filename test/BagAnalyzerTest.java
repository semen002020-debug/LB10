import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BagAnalyzerTest {
    private final BagAnalyzer analyzer = new BagAnalyzer();

    private List<Bag> sampleBags() {
        return List.of(
                new Bag("BG-30", "SU-1", 32.0),
                new Bag("BG-10", "AF-2", 20.0),
                new Bag("BG-20", "SU-1", 23.0)
        );
    }

    @Test
    void filtersAndSortsHeavyBagTags() {
        // Ровно 20 кг не проходит. Остальные бирки идут в отсортированном порядке.
        assertEquals(List.of("BG-20", "BG-30"), analyzer.findHeavyTags(sampleBags()));
    }

    @Test
    void calculatesAverageAndChecksForHeavyBag() {
        assertEquals(25.0, analyzer.averageWeight(sampleBags()), 0.001);
        assertTrue(analyzer.hasBagOver30Kg(sampleBags()));
        assertFalse(analyzer.hasBagOver30Kg(List.of(new Bag("BG-1", "SU-1", 30.0))));
        assertEquals(0.0, analyzer.averageWeight(List.of()), 0.001);
    }

    @Test
    void groupsBagsByFlight() {
        List<Bag> bags = sampleBags();
        Map<String, List<Bag>> expected = Map.of(
                "SU-1", List.of(bags.get(0), bags.get(2)),
                "AF-2", List.of(bags.get(1))
        );

        assertEquals(expected, analyzer.groupByFlight(bags));
    }

    @Test
    void findsHeaviestBagAndHandlesEmptyList() {
        List<Bag> bags = sampleBags();
        assertSame(bags.get(0), analyzer.findBest(bags).orElseThrow());
        assertTrue(analyzer.findBest(List.of()).isEmpty());
    }

    @Test
    void readsValidRowsFromFile(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("bags.txt");
        // Ставим корректную строку после ошибочных, чтобы проверить, что чтение продолжается.
        Files.write(file, List.of(
                "BG-1;SU-1;12.5;0",
                "строка без разделителей",
                "BG-2;SU-1;NaN;1",
                "BG-3;AF-2;20;2",
                "BG-4;AF-2;20;0;",
                "BG-5;AF-2;28.5;1"
        ));

        List<Bag> bags = new BagFileReader().readBags(file);

        assertEquals(2, bags.size());
        assertEquals("BG-1", bags.get(0).getTag());
        assertEquals("AF-2", bags.get(1).getFlight());
        assertEquals(28.5, bags.get(1).getWeight(), 0.001);
    }
}
