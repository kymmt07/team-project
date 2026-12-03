package data_access;

import entity.HarvestRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.HarvestRecord;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileHarvestRecordDataAccessObjectTest {

  @TempDir Path tempDir;

  private String path() {
    return tempDir.resolve("harvest_records.csv").toString();
  }

  @Test
  void unknownPlayerHasNoRecord() {
    final FileHarvestRecordDataAccessObject dao = new FileHarvestRecordDataAccessObject(path());

    assertNull(dao.get("nobody"));
  }

  @Test
  void savedRecordSurvivesARestart() {
    new FileHarvestRecordDataAccessObject(path())
        .save(new HarvestRecord("tiffany", 7, HarvestRecord.PUBLIC));

    final HarvestRecord loaded = new FileHarvestRecordDataAccessObject(path()).get("tiffany");

    assertNotNull(loaded);
    assertEquals(7, loaded.getHarvestCount());
    assertEquals(HarvestRecord.PUBLIC, loaded.getVisibility());
  }

  @Test
  void usernamesWithCommasAndSpacesSurviveARestart() {
    new FileHarvestRecordDataAccessObject(path())
        .save(new HarvestRecord("a, b c", 2, HarvestRecord.PRIVATE));

    final HarvestRecord loaded = new FileHarvestRecordDataAccessObject(path()).get("a, b c");

    assertNotNull(loaded);
    assertEquals(2, loaded.getHarvestCount());
    assertEquals(HarvestRecord.PRIVATE, loaded.getVisibility());
  }

  @Test
  void savingAgainReplacesTheOldRecord() {
    final FileHarvestRecordDataAccessObject dao = new FileHarvestRecordDataAccessObject(path());
    dao.save(new HarvestRecord("tiffany", 1, HarvestRecord.UNSET));
    dao.save(new HarvestRecord("tiffany", 5, HarvestRecord.PUBLIC));

    final HarvestRecord loaded = new FileHarvestRecordDataAccessObject(path()).get("tiffany");

    assertEquals(5, loaded.getHarvestCount());
    assertEquals(HarvestRecord.PUBLIC, loaded.getVisibility());
  }
}
        assertEquals(5, loaded.getHarvestCount());
        assertEquals(HarvestRecord.PUBLIC, loaded.getVisibility());
    }


    @Test
    void plotsSurviveARestart() {
        final HarvestRecord record = new HarvestRecord("tiffany", 1, HarvestRecord.PRIVATE);
        record.setPlot(2, "BIG", 3);
        record.setPlot(5, "SMALL", 1);
        new FileHarvestRecordDataAccessObject(path()).save(record);

        final HarvestRecord loaded = new FileHarvestRecordDataAccessObject(path()).get("tiffany");

        assertEquals("BIG", loaded.getPlotState(2));
        assertEquals(3, loaded.getFlowerVariant(2));
        assertEquals("SMALL", loaded.getPlotState(5));
        assertEquals(1, loaded.getFlowerVariant(5));
    }

    @Test
    void oldThreeColumnFileStillLoads() throws Exception {
        Files.writeString(tempDir.resolve("harvest_records.csv"),
                "username,harvestCount,visibility\ntiffany,4,public\n");

        final HarvestRecord loaded = new FileHarvestRecordDataAccessObject(path()).get("tiffany");

        assertEquals(4, loaded.getHarvestCount());
        assertEquals(HarvestRecord.PUBLIC, loaded.getVisibility());
        assertEquals(HarvestRecord.EMPTY_PLOT, loaded.getPlotState(1));
    }

    @Test
    void wrongHeaderIsRejected() throws Exception {
        Files.writeString(tempDir.resolve("harvest_records.csv"), "name,score\nx,1\n");

        assertThrows(RuntimeException.class, () -> new FileHarvestRecordDataAccessObject(path()));
    }

    @Test
    void badRowIsRejected() throws Exception {
        Files.writeString(tempDir.resolve("harvest_records.csv"),
                "username,harvestCount,visibility,plots\nonlyonecolumn\n");

        assertThrows(RuntimeException.class, () -> new FileHarvestRecordDataAccessObject(path()));
    }
}
