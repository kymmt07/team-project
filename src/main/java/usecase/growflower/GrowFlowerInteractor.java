package usecase.growflower;

import dataaccess.PlotDataAccessInterface;
import entity.FlowerPlot;
import entity.WeatherCondition;

import java.util.Set;

public class GrowFlowerInteractor implements GrowFlowerInputBoundary {

  private final PlotDataAccessInterface plotDataAccess;
  private final GrowFlowerOutputBoundary growPresenter;

  public GrowFlowerInteractor(
      PlotDataAccessInterface plotDataAccess, GrowFlowerOutputBoundary growPresenter) {
    this.plotDataAccess = plotDataAccess;
    this.growPresenter = growPresenter;
  }

  @Override
  public void execute(GrowFlowerInputData growRequest) {
    int plotID = growRequest.getPlotID();
    FlowerPlot plot = plotDataAccess.getPlot(plotID);

    if (plot == null) {
      growPresenter.prepareFailView("The selected plot does not exist.");
      return;
    }

    if (!FlowerPlot.SMALL.equals(plot.getState())) {
      growPresenter.prepareFailView("Only a small flower can grow.");
      return;
    }

    plot.grow();
    plotDataAccess.savePlot(plot);

    GrowFlowerOutputData growResult = new GrowFlowerOutputData(plotID, plot.getState());

    growPresenter.prepareSuccessView(growResult);
  }

  @Override
  public void growInRain(WeatherCondition weather, Set<Integer> plotIds) {
    if (weather != WeatherCondition.RAINY) {
      return;
    }

    int grownCount = 0;

    for (int plotId : plotIds) {
      final FlowerPlot plot = plotDataAccess.getPlot(plotId);

      if (plot != null && FlowerPlot.SMALL.equals(plot.getState())) {
        execute(new GrowFlowerInputData(plotId));
        grownCount++;
      }
    }

    if (grownCount > 0) {
      growPresenter.prepareRainGrowthView(grownCount);
    }
  }
}
