package interfaceadapter.growflower;

import interfaceadapter.loggedin.LoggedInState;
import interfaceadapter.loggedin.LoggedInViewModel;
import usecase.growflower.GrowFlowerOutputBoundary;
import usecase.growflower.GrowFlowerOutputData;

public class GrowPresenter implements GrowFlowerOutputBoundary {

  private final LoggedInViewModel loggedInViewModel;

  public GrowPresenter(LoggedInViewModel loggedInViewModel) {
    this.loggedInViewModel = loggedInViewModel;
  }

  @Override
  public void prepareSuccessView(GrowFlowerOutputData growResult) {
    final LoggedInState state = loggedInViewModel.getState();

    state.setPlotState(growResult.getPlotID(), growResult.getState());
    state.setPlotError(null);

    loggedInViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final LoggedInState state = loggedInViewModel.getState();

    state.setPlotError(errorMessage);

    loggedInViewModel.notifyStateChanged();
  }

  @Override
  public void prepareRainGrowthView(int grownCount) {
    final LoggedInState state = loggedInViewModel.getState();

    state.setGrowthMessage("It's raining! " + grownCount + " small flower(s) have automatically grown!");

    loggedInViewModel.notifyStateChanged();
  }
}
