package interfaceadapter.weather;

import entity.WeatherCondition;
import interfaceadapter.loggedin.LoggedInViewModel;
import usecase.weather.GetWeatherOutputBoundary;

/** Puts the current weather into the logged in state and tells the views. */
public class WeatherPresenter implements GetWeatherOutputBoundary {

  private final LoggedInViewModel loggedInViewModel;

  /**
   * Creates the presenter for the weather.
   *
   * @param loggedInViewModel the view model that holds the weather
   */
  public WeatherPresenter(LoggedInViewModel loggedInViewModel) {
    this.loggedInViewModel = loggedInViewModel;
  }

  @Override
  public void prepareWeather(WeatherCondition condition) {
    loggedInViewModel.getState().setWeather(condition);
    loggedInViewModel.notifyStateChanged();
  }
}
