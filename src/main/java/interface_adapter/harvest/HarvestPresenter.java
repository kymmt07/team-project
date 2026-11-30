package interface_adapter.harvest;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import use_case.harvest.HarvestFlowerOutputBoundary;
import use_case.harvest.HarvestFlowerOutputData;

public class HarvestPresenter implements HarvestFlowerOutputBoundary {

    private final LoggedInViewModel loggedInViewModel;

    public HarvestPresenter(LoggedInViewModel loggedInViewModel) {
        this.loggedInViewModel = loggedInViewModel;
    }

    @Override
    public void prepareSuccessView(HarvestFlowerOutputData harvestResult) {
        final LoggedInState state = loggedInViewModel.getState();

        state.setPlotState(harvestResult.getPlotID(), harvestResult.getState());
        state.setHarvestCount(harvestResult.getHarvestCount());
        state.setPlotError(null);

        loggedInViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LoggedInState state = loggedInViewModel.getState();

        state.setPlotError(errorMessage);

        loggedInViewModel.notifyStateChanged();
    }
}