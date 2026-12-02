package interface_adapter.harvest;

import data_access.PlotDataAccessInterface;
import entity.FlowerPlot;
import entity.HarvestRecord;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import use_case.harvest.HarvestRecordDataAccessInterface;

import java.util.HashSet;
import java.util.Set;

/**
 * Loads the saved harvest count into the logged-in state when a different user logs in.
 */
public class HarvestCountSynchronizer implements LoggedInViewModelListener {

    private final LoggedInViewModel loggedInViewModel;
    private final HarvestRecordDataAccessInterface recordDataAccess;
    private final PlotDataAccessInterface plotDataAccess;
    private String lastUsername;

    public HarvestCountSynchronizer(LoggedInViewModel loggedInViewModel,
                                    HarvestRecordDataAccessInterface recordDataAccess,
                                    PlotDataAccessInterface plotDataAccess) {
        this.loggedInViewModel = loggedInViewModel;
        this.recordDataAccess = recordDataAccess;
        this.plotDataAccess = plotDataAccess;
    }

    @Override
    public void stateChanged() {
        final LoggedInState state = loggedInViewModel.getState();
        final String username = state.getUsername();

        if (username == null || username.isEmpty()) {
            lastUsername = null;
            return;
        }

        if (!username.equals(lastUsername)){
            lastUsername = username;
            final HarvestRecord record = recordDataAccess.get(username);
            state.setHarvestCount(record == null ? 0 : record.getHarvestCount());
            loadPlots(state, record);
            loggedInViewModel.notifyStateChanged();
            return;
        }

        savePlots(state, username);
    }

    private void loadPlots(LoggedInState state, HarvestRecord record) {
        // Collect every plot id we know about before clearing, so plots left over from
        // a previous user in this session are reset to empty as well.
        final Set<Integer> plotIds = state.getPlotIds();
        if (record != null) {
            plotIds.addAll(record.getPlotStates().keySet());
        }

        state.clearPlots();
        for (int plotId : plotIds) {
            final String plotState = record == null ? FlowerPlot.EMPTY : record.getPlotState(plotId);
            final int variant = record == null ? 0 : record.getFlowerVariant(plotId);

            state.setPlotState(plotId, plotState);
            state.setFlowerVariant(plotId, variant);
            plotDataAccess.savePlot(new FlowerPlot(plotId, plotState));
        }
    }

    private void savePlots(LoggedInState state, String username) {
        final Set<Integer> plotIds = new HashSet<>(state.getPlotIds());
        HarvestRecord record = recordDataAccess.get(username);
        if (record == null) {
            if (plotIds.isEmpty()) {
                return;
            }
            record = new HarvestRecord(username);
        }

        // Covering the union of both sets means a plot that was emptied is cleared too.
        plotIds.addAll(record.getPlotStates().keySet());
        for (int plotId : plotIds) {
            record.setPlot(plotId, state.getPlotState(plotId), state.getFlowerVariant(plotId));
        }
        recordDataAccess.save(record);
    }
}