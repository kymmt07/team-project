package interface_adapter.weather;

import entity.WeatherCondition;
import interface_adapter.logged_in.LoggedInViewModel;
import use_case.weather.GetWeatherOutputBoundary;

/** Puts the current weather into the logged in state and tells the views. */
public class WeatherPresenter implements GetWeatherOutputBoundary {

  private final LoggedInViewModel loggedInViewModel;

  public WeatherPresenter(LoggedInViewModel loggedInViewModel) {
    this.loggedInViewModel = loggedInViewModel;
  }

  @Override
  public void prepareWeather(WeatherCondition condition) {
    loggedInViewModel.getState().setWeather(condition);
    loggedInViewModel.notifyStateChanged();
  }
}