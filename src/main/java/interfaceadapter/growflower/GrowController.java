package interfaceadapter.growflower;

import entity.WeatherCondition;
import usecase.growflower.GrowFlowerInputBoundary;
import usecase.growflower.GrowFlowerInputData;

import java.util.Set;

public class GrowController {

  private final GrowFlowerInputBoundary growFlowerUseCase;

  public GrowController(GrowFlowerInputBoundary growFlowerUseCase) {
    this.growFlowerUseCase = growFlowerUseCase;
  }

  public void execute(int plotID) {
    GrowFlowerInputData growRequest = new GrowFlowerInputData(plotID);
    growFlowerUseCase.execute(growRequest);
  }

  public void growInRain(WeatherCondition weather, Set<Integer> plotIds) {
    growFlowerUseCase.growInRain(weather, plotIds);
  }
}
