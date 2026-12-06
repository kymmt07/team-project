package usecase.weather;

import entity.WeatherCondition;

/**
 * Gets the current weather from the weather service. If the service cannot be reached, the weather
 * is treated as sunny so the game keeps working offline.
 */
public class GetWeatherInteractor implements GetWeatherInputBoundary {

  private final WeatherGateway gateway;
  private final GetWeatherOutputBoundary presenter;

  /**
   * Creates the interactor that looks up the weather.
   *
   * @param gateway the weather service
   * @param presenter shows the weather to the player
   */
  public GetWeatherInteractor(WeatherGateway gateway, GetWeatherOutputBoundary presenter) {
    this.gateway = gateway;
    this.presenter = presenter;
  }

  @Override
  public void execute() {
    presenter.prepareWeather(currentOrSunny());
  }

  private WeatherCondition currentOrSunny() {
    try {
      return gateway.getCurrentWeather();
    } catch (WeatherUnavailableException ex) {
      return WeatherCondition.SUNNY;
    }
  }
}
