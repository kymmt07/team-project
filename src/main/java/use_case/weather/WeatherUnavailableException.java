package use_case.weather;

/** Thrown when the weather service cannot be reached or gives an unusable answer. */
public class WeatherUnavailableException extends Exception {
    public WeatherUnavailableException(String message) {
        super(message);
    }

    public WeatherUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}