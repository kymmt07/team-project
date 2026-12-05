package use_case.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.WeatherCondition;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GetWeatherInteractorTest {

  /** Remembers every weather the presenter was asked to show. */
  private static class FakePresenter implements GetWeatherOutputBoundary {
    private final List<WeatherCondition> shown = new ArrayList<>();

    @Override
    public void prepareWeather(WeatherCondition condition) {
      shown.add(condition);
    }
  }

  private static WeatherGateway answering(WeatherCondition condition) {
    return () -> condition;
  }

  private static WeatherGateway failing() {
    return () -> {
      throw new WeatherUnavailableException("offline");
    };
  }

  @Test
  void showsTheWeatherFromTheService() {
    final FakePresenter presenter = new FakePresenter();

    new GetWeatherInteractor(answering(WeatherCondition.RAINY), presenter).execute();

    assertEquals(List.of(WeatherCondition.RAINY), presenter.shown);
  }

  @Test
  void showsEachKindOfWeatherUnchanged() {
    for (WeatherCondition condition : WeatherCondition.values()) {
      final FakePresenter presenter = new FakePresenter();

      new GetWeatherInteractor(answering(condition), presenter).execute();

      assertEquals(List.of(condition), presenter.shown);
    }
  }

  @Test
  void treatsTheWeatherAsSunnyWhenTheServiceIsDown() {
    final FakePresenter presenter = new FakePresenter();

    new GetWeatherInteractor(failing(), presenter).execute();

    assertEquals(List.of(WeatherCondition.SUNNY), presenter.shown);
  }

  @Test
  void looksTheWeatherUpEveryTimeItIsAsked() {
    final FakePresenter presenter = new FakePresenter();
    final GetWeatherInteractor interactor =
        new GetWeatherInteractor(answering(WeatherCondition.SNOWY), presenter);

    interactor.execute();
    interactor.execute();

    assertEquals(2, presenter.shown.size());
  }
}