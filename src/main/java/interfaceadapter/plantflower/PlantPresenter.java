package interfaceadapter.plantflower;

import interfaceadapter.loggedin.LoggedInState;
import interfaceadapter.loggedin.LoggedInViewModel;
import javax.swing.JOptionPane;
import usecase.plantflower.PlantFlowerOutputBoundary;
import usecase.plantflower.PlantFlowerOutputData;

public class PlantPresenter implements PlantFlowerOutputBoundary {

  private final LoggedInViewModel loggedInViewModel;

  public PlantPresenter(LoggedInViewModel loggedInViewModel) {
    this.loggedInViewModel = loggedInViewModel;
  }

  @Override
  public void prepareSuccessView(PlantFlowerOutputData result) {
    LoggedInState state = loggedInViewModel.getState();
    state.setPlotState(result.getPlotID(), result.getState());
    state.setFlowerVariant(result.getPlotID(), result.getFlowerVariant());

    loggedInViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    JOptionPane.showMessageDialog(null, errorMessage);
  }
}
