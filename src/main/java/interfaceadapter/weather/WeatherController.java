package interfaceadapter.weather;

import usecase.weather.GetWeatherInputBoundary;

/** Starts the Get Weather use case. */
public class WeatherController {

  private final GetWeatherInputBoundary weatherUseCase;

  /**
   * Creates the controller for the weather.
   *
   * @param weatherUseCase the weather use case to start
   */
  public WeatherController(GetWeatherInputBoundary weatherUseCase) {
    this.weatherUseCase = weatherUseCase;
  }

  /** Looks up the current weather. */
  public void execute() {
    weatherUseCase.execute();
  }
}
