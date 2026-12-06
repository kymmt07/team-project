package usecase.weather;

/** Input boundary for the Get Weather use case. */
public interface GetWeatherInputBoundary {

  /** Looks up the current weather and gives it to the presenter. */
  void execute();
}
