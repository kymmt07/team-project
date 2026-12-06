package usecase.plantflower;

import dataaccess.PlotDataAccessInterface;
import entity.FlowerPlot;
import entity.WeatherCondition;

/**
 * Interactor for the Plant Flower use case (Use Case 2).
 * Attempts to plant a flower in the selected plot. Planting succeeds only
 * if the weather is not rainy, the plot exists, and the plot is empty.
 * On success, the updated plot is saved.
 * On failure, the presenter is given an appropriate error message.
 */
public class PlantFlowerInteractor implements PlantFlowerInputBoundary {

  private final PlotDataAccessInterface plotDataAccess;
  private final PlantFlowerOutputBoundary plantPresenter;

  /**
   * Creates a PlantFlowerInteractor.
   *
   * @param plotDataAccess allows the use case to retrieve and save plots
   * @param plantPresenter presents the result of the use case
   */
  public PlantFlowerInteractor(
      PlotDataAccessInterface plotDataAccess, PlantFlowerOutputBoundary plantPresenter) {
    this.plotDataAccess = plotDataAccess;
    this.plantPresenter = plantPresenter;
  }

  /**
   * Attempts to plant a flower in the selected plot.
   * The request fails if the weather is rainy, the plot does not exist,
   * or if the plot is already occupied. Otherwise, the plot is updated from
   * EMPTY to SMALL, saved through the data access object, and the presenter
   * is notified of the successful planting.
   *
   ** @param plantRequest the plot selection, flower choice, and current weather
   */
  @Override
  public void execute(PlantFlowerInputData plantRequest) {
    int plotID = plantRequest.getPlotID();

    FlowerPlot plot = plotDataAccess.getPlot(plotID);

    if (plantRequest.getWeather() == WeatherCondition.RAINY) {
      plantPresenter.prepareFailView("You can't plant while it's rainy.");
      return;
    }

    if (plot == null) {
      plantPresenter.prepareFailView("The selected plot does not exist.");
      return;
    }

    if (!"EMPTY".equals(plot.getState())) {
      plantPresenter.prepareFailView("The selected plot is already occupied");
      return;
    }

    plot.plant();
    plotDataAccess.savePlot(plot);

    PlantFlowerOutputData plantResult =
        new PlantFlowerOutputData(plotID, plot.getState(), plantRequest.getFlowerVariant());

    plantPresenter.prepareSuccessView(plantResult);
  }
}
