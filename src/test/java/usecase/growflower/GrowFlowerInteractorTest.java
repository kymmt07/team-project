package usecase.growflower;

import static org.junit.jupiter.api.Assertions.*;

import dataaccess.PlotDataAccess;
import entity.FlowerPlot;
import entity.WeatherCondition;
import org.junit.jupiter.api.Test;
import java.util.Set;

public class GrowFlowerInteractorTest {

  @Test
  void emptyPlotCannotGrow() {
    // Prepare an empty plot.
    PlotDataAccess plotDataAccess = new PlotDataAccess();
    plotDataAccess.savePlot(new FlowerPlot(2, FlowerPlot.EMPTY));

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor = new GrowFlowerInteractor(plotDataAccess, presenter);

    // Attempt to grow a flower in the empty plot.
    interactor.execute(new GrowFlowerInputData(2));

    // Check that the plot remains empty.
    FlowerPlot savedPlot = plotDataAccess.getPlot(2);
    assertNotNull(savedPlot);
    assertEquals(FlowerPlot.EMPTY, savedPlot.getState());

    // Check that failure was reported.
    assertNotNull(presenter.errorMessage);
    assertNull(presenter.growResult);
  }

  @Test
  void smallFlowerGrowsToBig() {
    // Prepare a small flower.
    PlotDataAccess plotDataAccess = new PlotDataAccess();
    plotDataAccess.savePlot(new FlowerPlot(3, FlowerPlot.SMALL));

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor = new GrowFlowerInteractor(plotDataAccess, presenter);

    // Ask the use case to grow the flower in plot 3.
    interactor.execute(new GrowFlowerInputData(3));

    // Check the saved state.
    FlowerPlot savedPlot = plotDataAccess.getPlot(3);
    assertNotNull(savedPlot);
    assertEquals(FlowerPlot.BIG, savedPlot.getState());

    // Check the result sent to the presenter.
    assertNotNull(presenter.growResult);
    assertEquals(3, presenter.growResult.getPlotID());
    assertEquals(FlowerPlot.BIG, presenter.growResult.getState());
    assertNull(presenter.errorMessage);
  }

  @Test
  void bigFlowerCannotGrow() {
    // Prepare a big flower.
    PlotDataAccess plotDataAccess = new PlotDataAccess();
    plotDataAccess.savePlot(new FlowerPlot(4, FlowerPlot.BIG));

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor = new GrowFlowerInteractor(plotDataAccess, presenter);

    // Attempt to grow the big flower.
    interactor.execute(new GrowFlowerInputData(4));

    // Check that the saved state remains BIG.
    FlowerPlot savedPlot = plotDataAccess.getPlot(4);
    assertNotNull(savedPlot);
    assertEquals(FlowerPlot.BIG, savedPlot.getState());

    // Check that failure was reported.
    assertNotNull(presenter.errorMessage);
    assertNull(presenter.growResult);
  }

  @Test
  void nonexistentPlotCannotGrow() {
    // Create storage without adding any plots.
    PlotDataAccess plotDataAccess = new PlotDataAccess();

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor = new GrowFlowerInteractor(plotDataAccess, presenter);

    // Attempt to grow a flower in the nonexistent plot.
    interactor.execute(new GrowFlowerInputData(3));

    // Check that no plot was created.
    assertNull(plotDataAccess.getPlot(3));

    // Check that failure was reported.
    assertNotNull(presenter.errorMessage);
    assertNull(presenter.growResult);
  }

  @Test
  void smallFlowersGrowInRain() {
    PlotDataAccess plotDataAccess = new PlotDataAccess();
    plotDataAccess.savePlot(new FlowerPlot(1, FlowerPlot.SMALL));
    plotDataAccess.savePlot(new FlowerPlot(2, FlowerPlot.SMALL));

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor =
            new GrowFlowerInteractor(plotDataAccess, presenter);

    interactor.growInRain(WeatherCondition.RAINY, Set.of(1, 2));

    assertEquals(FlowerPlot.BIG, plotDataAccess.getPlot(1).getState());
    assertEquals(FlowerPlot.BIG, plotDataAccess.getPlot(2).getState());

    assertEquals(2, presenter.grownCount);
    assertEquals(1, presenter.rainGrowthCalls);
    assertNull(presenter.errorMessage);
  }

  @Test
  void flowersDoNotAutomaticallyGrowInOtherWeather() {
    PlotDataAccess plotDataAccess = new PlotDataAccess();
    plotDataAccess.savePlot(new FlowerPlot(1, FlowerPlot.SMALL));

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor =
            new GrowFlowerInteractor(plotDataAccess, presenter);

    interactor.growInRain(WeatherCondition.SUNNY, Set.of(1));
    interactor.growInRain(WeatherCondition.CLOUDY, Set.of(1));
    interactor.growInRain(WeatherCondition.SNOWY, Set.of(1));

    assertEquals(FlowerPlot.SMALL, plotDataAccess.getPlot(1).getState());

    assertEquals(0, presenter.grownCount);
    assertEquals(0, presenter.rainGrowthCalls);
    assertNull(presenter.growResult);
    assertNull(presenter.errorMessage);
  }

  @Test
  void onlySmallFlowersGrowInRain() {
    PlotDataAccess plotDataAccess = new PlotDataAccess();
    plotDataAccess.savePlot(new FlowerPlot(1, FlowerPlot.EMPTY));
    plotDataAccess.savePlot(new FlowerPlot(2, FlowerPlot.SMALL));
    plotDataAccess.savePlot(new FlowerPlot(3, FlowerPlot.BIG));

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor =
            new GrowFlowerInteractor(plotDataAccess, presenter);

    interactor.growInRain(WeatherCondition.RAINY, Set.of(1, 2, 3, 4));

    assertEquals(FlowerPlot.EMPTY, plotDataAccess.getPlot(1).getState());
    assertEquals(FlowerPlot.BIG, plotDataAccess.getPlot(2).getState());
    assertEquals(FlowerPlot.BIG, plotDataAccess.getPlot(3).getState());
    assertNull(plotDataAccess.getPlot(4));

    assertEquals(1, presenter.grownCount);
    assertEquals(1, presenter.rainGrowthCalls);
    assertNull(presenter.errorMessage);
  }

  @Test
  void noRainGrowthMessageWithoutSmallFlowers() {
    PlotDataAccess plotDataAccess = new PlotDataAccess();
    plotDataAccess.savePlot(new FlowerPlot(1, FlowerPlot.EMPTY));
    plotDataAccess.savePlot(new FlowerPlot(2, FlowerPlot.BIG));

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor =
            new GrowFlowerInteractor(plotDataAccess, presenter);

    interactor.growInRain(WeatherCondition.RAINY, Set.of(1, 2));

    assertEquals(0, presenter.grownCount);
    assertEquals(0, presenter.rainGrowthCalls);
    assertNull(presenter.growResult);
    assertNull(presenter.errorMessage);
  }

  @Test
  void repeatedRainDoesNotTriggerAnotherGrowthMessage() {
    PlotDataAccess plotDataAccess = new PlotDataAccess();
    plotDataAccess.savePlot(new FlowerPlot(1, FlowerPlot.SMALL));

    TestPresenter presenter = new TestPresenter();
    GrowFlowerInteractor interactor =
            new GrowFlowerInteractor(plotDataAccess, presenter);

    interactor.growInRain(WeatherCondition.RAINY, Set.of(1));
    interactor.growInRain(WeatherCondition.RAINY, Set.of(1));

    assertEquals(FlowerPlot.BIG, plotDataAccess.getPlot(1).getState());

    assertEquals(1, presenter.grownCount);
    assertEquals(1, presenter.rainGrowthCalls);
    assertNull(presenter.errorMessage);
  }

  private static class TestPresenter implements GrowFlowerOutputBoundary {
    private GrowFlowerOutputData growResult;
    private String errorMessage;
    private int grownCount;
    private int rainGrowthCalls;

    @Override
    public void prepareSuccessView(GrowFlowerOutputData growResult) {
      this.growResult = growResult;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      this.errorMessage = errorMessage;
    }

    @Override
    public void prepareRainGrowthView(int growCount) {
      this.grownCount = growCount;
      rainGrowthCalls++;
    }
  }
}
