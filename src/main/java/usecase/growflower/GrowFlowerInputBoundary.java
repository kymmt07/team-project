package usecase.growflower;

import entity.WeatherCondition;
import java.util.Set;

public interface GrowFlowerInputBoundary {

  void execute(GrowFlowerInputData growRequest);

  void growInRain(WeatherCondition weather, Set<Integer> plotIds);
}
