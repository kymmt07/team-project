package usecase.weather;

import entity.WeatherCondition;

/** Output boundary for the Get Weather use case. */
public interface GetWeatherOutputBoundary {

  /**
   * Shows the weather to the player.
   *
   * @param condition the weather outside right now
   */
  void prepareWeather(WeatherCondition condition);
}
