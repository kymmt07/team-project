package interfaceadapter.harvest;

import interfaceadapter.loggedin.LoggedInState;
import interfaceadapter.loggedin.LoggedInViewModel;
import usecase.harvest.HarvestFlowerOutputBoundary;
import usecase.harvest.HarvestFlowerOutputData;

/** Shows the result of a harvest in the garden state. */
public class HarvestPresenter implements HarvestFlowerOutputBoundary {

  private final LoggedInViewModel loggedInViewModel;

  /**
   * Creates the presenter for harvesting.
   *
   * @param loggedInViewModel the view model that holds the garden state
   */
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
