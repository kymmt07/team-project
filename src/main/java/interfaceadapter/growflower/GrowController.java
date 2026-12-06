package interfaceadapter.growflower;

import usecase.growflower.GrowFlowerInputBoundary;
import usecase.growflower.GrowFlowerInputData;

public class GrowController {

  private final GrowFlowerInputBoundary growFlowerUseCase;

  public GrowController(GrowFlowerInputBoundary growFlowerUseCase) {
    this.growFlowerUseCase = growFlowerUseCase;
  }

  public void execute(int plotID) {
    GrowFlowerInputData growRequest = new GrowFlowerInputData(plotID);
    growFlowerUseCase.execute(growRequest);
  }
}
