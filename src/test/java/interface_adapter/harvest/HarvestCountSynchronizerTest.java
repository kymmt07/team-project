package interface_adapter.harvest;

import data_access.PlotDataAccessInterface;
import entity.FlowerPlot;
import entity.HarvestRecord;
import interface_adapter.logged_in.LoggedInViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.harvest.HarvestRecordDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HarvestCountSynchronizerTest {

    private final FakeRecords records = new FakeRecords();
    private final FakePlots plots = new FakePlots();
    private final LoggedInViewModel viewModel = new LoggedInViewModel();

    @BeforeEach
    void connect() {
        viewModel.addListener(new HarvestCountSynchronizer(viewModel, records, plots));
    }

    @Test
    void loadsSavedCountWhenUserLogsIn() {
        final HarvestRecord record = new HarvestRecord("tiffany");
        record.incrementHarvestCount();
        record.incrementHarvestCount();
        record.incrementHarvestCount();
        records.save(record);

        viewModel.getState().setUsername("tiffany");
        viewModel.notifyStateChanged();

        assertEquals(3, viewModel.getState().getHarvestCount());
    }

    @Test
    void newUserWithoutRecordStartsAtZero() {
        viewModel.getState().setUsername("newbie");
        viewModel.notifyStateChanged();

        assertEquals(0, viewModel.getState().getHarvestCount());
    }

    @Test
    void doesNotOverwriteCountForTheSameUser() {
        viewModel.getState().setUsername("tiffany");
        viewModel.notifyStateChanged();

        viewModel.getState().setHarvestCount(5);
        viewModel.notifyStateChanged();

        assertEquals(5, viewModel.getState().getHarvestCount());
    }

    @Test
    void ignoresStateWithoutUsername() {
        viewModel.getState().setHarvestCount(2);
        viewModel.notifyStateChanged();

        assertEquals(2, viewModel.getState().getHarvestCount());
    }

    private static class FakeRecords implements HarvestRecordDataAccessInterface {
        private final Map<String, HarvestRecord> stored = new HashMap<>();

        @Override
        public HarvestRecord get(String username) {
            return stored.get(username);
        }

        @Override
        public void save(HarvestRecord record) {
            stored.put(record.getUsername(), record);
        }
    }

    private static class FakePlots implements PlotDataAccessInterface {
        private final Map<Integer, FlowerPlot> stored = new HashMap<>();

        @Override
        public FlowerPlot getPlot(int plotId) {
            return stored.get(plotId);
        }

        @Override
        public void savePlot(FlowerPlot plot) {
            stored.put(plot.getPlotID(), plot);
        }
    }
}