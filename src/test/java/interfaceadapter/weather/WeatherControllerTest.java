package interfaceadapter.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import usecase.weather.GetWeatherInputBoundary;

class WeatherControllerTest {

  @Test
  void executeStartsTheUseCaseOnce() {
    final int[] calls = {0};
    final GetWeatherInputBoundary useCase = () -> calls[0]++;

    new WeatherController(useCase).execute();

    assertEquals(1, calls[0]);
  }
}