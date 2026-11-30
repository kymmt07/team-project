package interface_adapter.harvest;

import interface_adapter.logged_in.LoggedInViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.harvest.HarvestFlowerOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HarvestPresenterTest {

    private final LoggedInViewModel viewModel = new LoggedInViewModel();
    private final HarvestPresenter presenter = new HarvestPresenter(viewModel);
    private int notifications;

    @BeforeEach
    void listen() {
        viewModel.addListener(() -> notifications++);
    }

    @Test
    void successUpdatesPlotAndCountAndClearsError() {
        viewModel.getState().setPlotError("old error");
        viewModel.getState().setPlotState(2, "BIG");

        presenter.prepareSuccessView(new HarvestFlowerOutputData(2, "EMPTY", 3));

        assertEquals("EMPTY", viewModel.getState().getPlotState(2));
        assertEquals(3, viewModel.getState().getHarvestCount());
        assertNull(viewModel.getState().getPlotError());
        assertEquals(1, notifications);
    }

    @Test
    void failShowsErrorAndKeepsPlotAndCount() {
        viewModel.getState().setPlotState(2, "BIG");

        presenter.prepareFailView("Only a big flower can be harvested.");

        assertEquals("Only a big flower can be harvested.", viewModel.getState().getPlotError());
        assertEquals("BIG", viewModel.getState().getPlotState(2));
        assertEquals(0, viewModel.getState().getHarvestCount());
        assertEquals(1, notifications);
    }
}