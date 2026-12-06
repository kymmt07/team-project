package interfaceadapter.leaderboard;

import entity.HarvestRecord;
import entity.LeaderboardEntry;
import interfaceadapter.ViewManagerModel;
import java.util.ArrayList;
import java.util.List;
import usecase.leaderboard.LeaderboardOutputBoundary;
import usecase.leaderboard.LeaderboardOutputData;

/** The presenter for the Leaderboard use case. */
public class LeaderboardPresenter implements LeaderboardOutputBoundary {

  private final LeaderboardViewModel viewModel;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates the presenter for the leaderboard.
   *
   * @param viewModel the view model that holds the leaderboard state
   * @param viewManagerModel switches the window to the leaderboard view
   */
  public LeaderboardPresenter(LeaderboardViewModel viewModel, ViewManagerModel viewManagerModel) {
    this.viewModel = viewModel;
    this.viewManagerModel = viewManagerModel;
  }

  @Override
  public void prepareChoiceNeededView() {
    final LeaderboardState state = viewModel.getState();
    state.setChoiceNeeded(true);
    state.setMessage("");
    viewModel.notifyStateChanged();
    showLeaderboardView();
  }

  @Override
  public void prepareSuccessView(LeaderboardOutputData outputData) {
    final List<String> lines = new ArrayList<>();
    int rank = 1;
    for (LeaderboardEntry entry : outputData.getTopEntries()) {
      lines.add(rank + ". " + entry.getUsername() + " - " + entry.getHarvestCount());
      rank++;
    }

    final LeaderboardState state = viewModel.getState();
    state.setRankLines(lines);
    state.setOwnCountText("Your harvest count: " + outputData.getOwnHarvestCount());
    state.setParticipating(HarvestRecord.PUBLIC.equals(outputData.getOwnVisibility()));
    state.setChoiceNeeded(false);
    state.setMessage(outputData.getMessage());
    viewModel.notifyStateChanged();
    showLeaderboardView();
  }

  private void showLeaderboardView() {
    viewManagerModel.setState(LeaderboardViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }
}
