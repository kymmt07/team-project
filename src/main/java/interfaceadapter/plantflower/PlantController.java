package interfaceadapter.plantflower;

import usecase.plantflower.PlantFlowerInputBoundary;
import usecase.plantflower.PlantFlowerInputData;

public class PlantController {

  private final PlantFlowerInputBoundary plantFlowerUseCase;

  public PlantController(PlantFlowerInputBoundary plantFlowerUseCase) {
    this.plantFlowerUseCase = plantFlowerUseCase;
  }

  public void execute(int plotID, int flowerVariant) {
    PlantFlowerInputData plantRequest = new PlantFlowerInputData(plotID, flowerVariant);
    plantFlowerUseCase.execute(plantRequest);
  }
}
