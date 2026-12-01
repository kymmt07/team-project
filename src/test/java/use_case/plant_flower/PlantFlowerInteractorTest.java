package use_case.plant_flower;

import data_access.PlotDataAccessInterface;
import entity.FlowerPlot;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class PlantFlowerInteractorTest {

    @ Test
    void successTest() {
        PlantFlowerInputData inputData = new PlantFlowerInputData(1, 1);
        FakePlotDataAccess fakePlotDataAccess = new FakePlotDataAccess();

        // for the success test, we need to add an empty plot to the DAO
        fakePlotDataAccess.savePlot(new FlowerPlot(1, FlowerPlot.EMPTY));

        final boolean[] successCalled = {false};

        // creates an anonymous successPresenter that tests whether the test case is as we expect
        PlantFlowerOutputBoundary successPresenter = new PlantFlowerOutputBoundary() {
            @ Override
            public void prepareSuccessView(PlantFlowerOutputData result) {
                successCalled[0] = true;
                assertEquals(FlowerPlot.SMALL, result.getState());
                assertEquals(1, result.getFlowerVariant());
            }

            @Override
            public void prepareFailView(String error) {
                fail("use case failure is unexpected");
            }
        };

        PlantFlowerInteractor interactor = new PlantFlowerInteractor(fakePlotDataAccess, successPresenter);

        // test begins
        interactor.execute(inputData);

        assertTrue(successCalled[0]);

        assertEquals(
                FlowerPlot.SMALL,
                fakePlotDataAccess.getPlot(1).getState());

    }

    @ Test
    void failureAlreadyOccupiedTest() {
        PlantFlowerInputData inputData = new PlantFlowerInputData(1, 1);
        FakePlotDataAccess fakePlotDataAccess = new FakePlotDataAccess();

        fakePlotDataAccess.savePlot(new FlowerPlot(1, FlowerPlot.SMALL));

        final boolean[] failCalled = {false};

        PlantFlowerOutputBoundary failPresenter = new PlantFlowerOutputBoundary() {
            @ Override
            public void prepareSuccessView(PlantFlowerOutputData result) {
                fail("use case success if unexpected.");
            }
            @Override
            public void prepareFailView(String error) {
                failCalled[0] = true;

                assertEquals("The selected plot is already occupied", error);
            }
        };

        PlantFlowerInteractor interactor = new PlantFlowerInteractor(fakePlotDataAccess, failPresenter);
        interactor.execute(inputData);

        assertTrue(failCalled[0]);
    }


    /** In-memory stand-in for the real DAO, so no file is touched. */
    private static class FakePlotDataAccess implements PlotDataAccessInterface {


        private final Map<Integer, FlowerPlot> plots = new HashMap<>();

        @Override
        public FlowerPlot getPlot(int plotID) {
            return plots.get(plotID);
        }

        @Override
        public void savePlot(FlowerPlot plot) {
            plots.put(plot.getPlotID(), plot);
        }
    }

}
