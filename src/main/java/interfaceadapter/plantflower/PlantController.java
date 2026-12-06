package interfaceadapter.plantflower;

import entity.WeatherCondition;
import usecase.plantflower.PlantFlowerInputBoundary;
import usecase.plantflower.PlantFlowerInputData;

/**
 * Controller for the Plant Flower use case.
 * Receives user input from the view, creates a
 * PlantFlowerInputData object, and passes it to the
 * Plant Flower use case.
 */
public class PlantController {

  private final PlantFlowerInputBoundary plantFlowerUseCase;

  /**
   * Creates a PlantController
   *
   * @param plantFlowerUseCase The plant flower use case
   */
  public PlantController(PlantFlowerInputBoundary plantFlowerUseCase) {
    this.plantFlowerUseCase = plantFlowerUseCase;
  }

  /**
   * Creates a plant flower request and passes it to the use case/
   *
   * @param plotID The ID of the plot selected by the player
   * @param flowerVariant The flower color chosen by the player
   * @param weather The current weather condition
   */
  public void execute(int plotID, int flowerVariant, WeatherCondition weather) {
    PlantFlowerInputData plantRequest = new PlantFlowerInputData(plotID, flowerVariant, weather);
    plantFlowerUseCase.execute(plantRequest);
  }
}
