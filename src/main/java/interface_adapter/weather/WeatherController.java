package interface_adapter.weather;

import use_case.weather.GetWeatherInputBoundary;

/** Starts the Get Weather use case. */
public class WeatherController {

  private final GetWeatherInputBoundary weatherUseCase;

  public WeatherController(GetWeatherInputBoundary weatherUseCase) {
    this.weatherUseCase = weatherUseCase;
  }

  /** Looks up the current weather. */
  public void execute() {
    weatherUseCase.execute();
  }
}