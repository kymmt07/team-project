package use_case.harvest;

import data_access.PlotDataAccess;
import entity.FlowerPlot;
import entity.HarvestRecord;
import entity.GalleryRecord;
import use_case.gallery.GalleryRecordDataAccessInterface;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HarvestFlowerInteractorTest {

    private static class FakeRecords implements HarvestRecordDataAccessInterface {
        private final Map<String, HarvestRecord> map = new HashMap<>();

        @Override
        public HarvestRecord get(String username) {
            return map.get(username);
        }

        @Override
        public void save(HarvestRecord record) {
            map.put(record.getUsername(), record);
        }
    }

    private static class FakePresenter implements HarvestFlowerOutputBoundary {
        private HarvestFlowerOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(HarvestFlowerOutputData harvestResult) {
            success = harvestResult;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static class FakeGalleryRecords implements GalleryRecordDataAccessInterface {
        private final Map<String, GalleryRecord> map = new HashMap<>();

        @Override
        public GalleryRecord get(String username) {
            return map.get(username);
        }

        @Override
        public void save(GalleryRecord record) {
            map.put(record.getUsername(), record);
        }
    }

    private final PlotDataAccess plots = new PlotDataAccess();
    private final FakeRecords records = new FakeRecords();
    private final FakePresenter presenter = new FakePresenter();
    private final FakeGalleryRecords galleryRecords = new FakeGalleryRecords();
    private final HarvestFlowerInteractor interactor =
            new HarvestFlowerInteractor(plots, records, presenter, galleryRecords);

    @Test
    void harvestingBigFlowerEmptiesPlotAndCountsIt() {
        plots.savePlot(new FlowerPlot(3, FlowerPlot.BIG));

        interactor.execute(new HarvestFlowerInputData(3, "tiffany"));

        assertEquals(3, presenter.success.getPlotID());
        assertEquals(FlowerPlot.EMPTY, presenter.success.getState());
        assertEquals(1, presenter.success.getHarvestCount());
        assertEquals(FlowerPlot.EMPTY, plots.getPlot(3).getState());
        assertEquals(1, records.get("tiffany").getHarvestCount());
        assertNull(presenter.error);
    }

    @Test
    void secondHarvestAddsToExistingCountAndKeepsVisibility() {
        records.save(new HarvestRecord("tiffany", 4, HarvestRecord.PUBLIC));
        plots.savePlot(new FlowerPlot(1, FlowerPlot.BIG));

        interactor.execute(new HarvestFlowerInputData(1, "tiffany"));

        assertEquals(5, presenter.success.getHarvestCount());
        assertEquals(5, records.get("tiffany").getHarvestCount());
        assertEquals(HarvestRecord.PUBLIC, records.get("tiffany").getVisibility());
    }

    @Test
    void smallFlowerCannotBeHarvested() {
        plots.savePlot(new FlowerPlot(2, FlowerPlot.SMALL));

        interactor.execute(new HarvestFlowerInputData(2, "tiffany"));

        assertEquals("Only a big flower can be harvested.", presenter.error);
        assertEquals(FlowerPlot.SMALL, plots.getPlot(2).getState());
        assertNull(records.get("tiffany"));
    }

    @Test
    void emptyPlotCannotBeHarvested() {
        plots.savePlot(new FlowerPlot(2, FlowerPlot.EMPTY));

        interactor.execute(new HarvestFlowerInputData(2, "tiffany"));

        assertEquals("Only a big flower can be harvested.", presenter.error);
        assertNull(records.get("tiffany"));
    }

    @Test
    void missingPlotFails() {
        interactor.execute(new HarvestFlowerInputData(99, "tiffany"));

        assertEquals("The selected plot does not exist.", presenter.error);
        assertNull(records.get("tiffany"));
    }

    @Test
    void notLoggedInFailsAndLeavesPlotAlone() {
        plots.savePlot(new FlowerPlot(4, FlowerPlot.BIG));

        interactor.execute(new HarvestFlowerInputData(4, ""));

        assertEquals("You must be logged in to harvest.", presenter.error);
        assertEquals(FlowerPlot.BIG, plots.getPlot(4).getState());
    }

    @Test
    void plotRefusesToHarvestWhenNotBig() {
        final FlowerPlot plot = new FlowerPlot(1, FlowerPlot.SMALL);

        assertThrows(IllegalStateException.class, plot::harvest);
    }

    @Test
    void harvestedFlowerIsAddedToGallery() {
        final HarvestRecord record = new HarvestRecord("player1");
        record.setPlot(3, FlowerPlot.BIG, 1);
        records.save(record);

        plots.savePlot(new FlowerPlot(3, FlowerPlot.BIG));

        interactor.execute(new HarvestFlowerInputData(3, "player1"));

        assertEquals(List.of(1),
                galleryRecords.get("player1").getFlowers());

        assertEquals(FlowerPlot.EMPTY, plots.getPlot(3).getState());
        assertEquals(1, records.get("player1").getHarvestCount());
        assertNull(presenter.error);
    }

    @Test
    void failedHarvestDoesNotAddFlowerToGallery() {
        plots.savePlot(new FlowerPlot(2, FlowerPlot.SMALL));

        interactor.execute(new HarvestFlowerInputData(2, "player1"));

        assertNull(galleryRecords.get("player1"));
        assertEquals(FlowerPlot.SMALL, plots.getPlot(2).getState());
        assertEquals("Only a big flower can be harvested.",
                presenter.error);
    }
}