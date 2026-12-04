package use_case.weather;

import entity.WeatherCondition;

/** Gives the game the current weather from an outside weather service. */
public interface WeatherGateway {

    /**
     * Looks up the weather outside right now.
     *
     * @return the current weather condition
     * @throws WeatherUnavailableException if the service cannot be reached or its answer is unusable
     */
    WeatherCondition getCurrentWeather() throws WeatherUnavailableException;
}