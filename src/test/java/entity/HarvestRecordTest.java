package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HarvestRecordTest {

    @Test
    void newRecordStartsAtZeroAndUnset() {
        final HarvestRecord record = new HarvestRecord("tiffany");

        assertEquals("tiffany", record.getUsername());
        assertEquals(0, record.getHarvestCount());
        assertEquals(HarvestRecord.UNSET, record.getVisibility());
    }

    @Test
    void incrementAddsOne() {
        final HarvestRecord record = new HarvestRecord("tiffany");

        record.incrementHarvestCount();
        record.incrementHarvestCount();

        assertEquals(2, record.getHarvestCount());
    }

    @Test
    void setVisibilityChangesIt() {
        final HarvestRecord record = new HarvestRecord("tiffany");

        record.setVisibility(HarvestRecord.PUBLIC);

        assertEquals(HarvestRecord.PUBLIC, record.getVisibility());
    }

    @Test
    void emptyUsernameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new HarvestRecord(""));
    }

    @Test
    void negativeCountIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new HarvestRecord("tiffany", -1, HarvestRecord.UNSET));
    }

    @Test
    void unknownVisibilityIsRejected() {
        final HarvestRecord record = new HarvestRecord("tiffany");

        assertThrows(IllegalArgumentException.class, () -> record.setVisibility("maybe"));
    }

    @Test
    void plotDefaultsToEmptyAndStoredPlotIsReturned() {
        final HarvestRecord record = new HarvestRecord("tiffany");
        assertEquals(HarvestRecord.EMPTY_PLOT, record.getPlotState(7));
        assertEquals(0, record.getFlowerVariant(7));

        record.setPlot(7, "BIG", 3);

        assertEquals("BIG", record.getPlotState(7));
        assertEquals(3, record.getFlowerVariant(7));
    }
}