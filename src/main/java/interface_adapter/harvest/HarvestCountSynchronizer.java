package interface_adapter.harvest;

import entity.HarvestRecord;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import use_case.harvest.HarvestRecordDataAccessInterface;

/**
 * Loads the saved harvest count into the logged-in state when a different user logs in.
 */
public class HarvestCountSynchronizer implements LoggedInViewModelListener {

    private final LoggedInViewModel loggedInViewModel;
    private final HarvestRecordDataAccessInterface recordDataAccess;
    private String lastUsername;

    public HarvestCountSynchronizer(LoggedInViewModel loggedInViewModel,
                                    HarvestRecordDataAccessInterface recordDataAccess) {
        this.loggedInViewModel = loggedInViewModel;
        this.recordDataAccess = recordDataAccess;
    }

    @Override
    public void stateChanged() {
        final LoggedInState state = loggedInViewModel.getState();
        final String username = state.getUsername();

        if (username == null || username.isEmpty() || username.equals(lastUsername)) {
            return;
        }
        lastUsername = username;

        final HarvestRecord record = recordDataAccess.get(username);
        state.setHarvestCount(record == null ? 0 : record.getHarvestCount());
        loggedInViewModel.notifyStateChanged();
    }
}