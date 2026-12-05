package interface_adapter.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.WeatherCondition;
import interface_adapter.logged_in.LoggedInViewModel;
import org.junit.jupiter.api.Test;

class WeatherPresenterTest {

  private final LoggedInViewModel viewModel = new LoggedInViewModel();
  private final WeatherPresenter presenter = new WeatherPresenter(viewModel);

  @Test
  void weatherIsSunnyUntilTheFirstLookUp() {
    assertEquals(WeatherCondition.SUNNY, viewModel.getState().getWeather());
  }

  @Test
  void putsTheWeatherIntoTheState() {
    presenter.prepareWeather(WeatherCondition.RAINY);

    assertEquals(WeatherCondition.RAINY, viewModel.getState().getWeather());
  }

  @Test
  void tellsTheViewsThatTheStateChanged() {
    final int[] notifications = {0};
    viewModel.addListener(() -> notifications[0]++);

    presenter.prepareWeather(WeatherCondition.SNOWY);

    assertEquals(1, notifications[0]);
  }

  @Test
  void laterWeatherReplacesEarlierWeather() {
    presenter.prepareWeather(WeatherCondition.CLOUDY);
    presenter.prepareWeather(WeatherCondition.SUNNY);

    assertEquals(WeatherCondition.SUNNY, viewModel.getState().getWeather());
  }
}