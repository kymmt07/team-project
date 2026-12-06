package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.WeatherCondition;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import usecase.weather.WeatherUnavailableException;

class OpenMeteoWeatherGatewayTest {

    /** Stands in for the network: returns a prepared answer and remembers the request. */
    private static class FakeHttp implements FirebaseHttpClient {
        private final String response;
        private final IOException failure;
        private String lastMethod;
        private String lastUrl;

        FakeHttp(String response, IOException failure) {
            this.response = response;
            this.failure = failure;
        }

        @Override
        public String send(String method, String url, String body) throws IOException {
            lastMethod = method;
            lastUrl = url;
            if (failure != null) {
                throw failure;
            }
            return response;
        }
    }

    private static String reply(int code) {
        return "{\"latitude\":43.65,\"longitude\":-79.38,"
                + "\"current_units\":{\"weather_code\":\"wmo code\"},"
                + "\"current\":{\"time\":\"2026-12-03T20:00\",\"interval\":900,\"weather_code\":"
                + code
                + "}}";
    }

    private static WeatherCondition lookUp(String response) throws WeatherUnavailableException {
        return new OpenMeteoWeatherGateway(43.65, -79.38, new FakeHttp(response, null))
                .getCurrentWeather();
    }

    private static void assertCode(int code, WeatherCondition expected) throws Exception {
        assertEquals(expected, lookUp(reply(code)), "weather code " + code);
    }

    @Test
    void clearSkyIsSunny() throws Exception {
        assertCode(0, WeatherCondition.SUNNY);
        assertCode(1, WeatherCondition.SUNNY);
    }

    @Test
    void cloudsAndFogAreCloudy() throws Exception {
        assertCode(2, WeatherCondition.CLOUDY);
        assertCode(3, WeatherCondition.CLOUDY);
        assertCode(45, WeatherCondition.CLOUDY);
        assertCode(48, WeatherCondition.CLOUDY);
    }

    @Test
    void drizzleRainShowersAndThunderstormsAreRainy() throws Exception {
        assertCode(51, WeatherCondition.RAINY);
        assertCode(61, WeatherCondition.RAINY);
        assertCode(67, WeatherCondition.RAINY);
        assertCode(80, WeatherCondition.RAINY);
        assertCode(95, WeatherCondition.RAINY);
        assertCode(99, WeatherCondition.RAINY);
    }

    @Test
    void snowAndSnowShowersAreSnowy() throws Exception {
        assertCode(71, WeatherCondition.SNOWY);
        assertCode(75, WeatherCondition.SNOWY);
        assertCode(77, WeatherCondition.SNOWY);
        assertCode(85, WeatherCondition.SNOWY);
        assertCode(86, WeatherCondition.SNOWY);
    }

    @Test
    void asksOpenMeteoForTheCurrentWeatherCodeAtThePlaceWithGet() throws Exception {
        final FakeHttp http = new FakeHttp(reply(0), null);
        new OpenMeteoWeatherGateway(43.65, -79.38, http).getCurrentWeather();
        assertEquals("GET", http.lastMethod);
        assertTrue(http.lastUrl.startsWith("https://api.open-meteo.com/v1/forecast?"));
        assertTrue(http.lastUrl.contains("latitude=43.65"));
        assertTrue(http.lastUrl.contains("longitude=-79.38"));
        assertTrue(http.lastUrl.contains("current=weather_code"));
        assertTrue(http.lastUrl.contains("models=gem_seamless"));
    }

    @Test
    void networkFailureIsReportedAsUnavailable() {
        final OpenMeteoWeatherGateway gateway =
                new OpenMeteoWeatherGateway(43.65, -79.38, new FakeHttp(null, new IOException("offline")));
        assertThrows(WeatherUnavailableException.class, gateway::getCurrentWeather);
    }

    @Test
    void unreadableAnswerIsReportedAsUnavailable() {
        assertThrows(WeatherUnavailableException.class, () -> lookUp("this is not json"));
    }

    @Test
    void emptyOrMissingAnswerIsReportedAsUnavailable() {
        assertThrows(WeatherUnavailableException.class, () -> lookUp(null));
        assertThrows(WeatherUnavailableException.class, () -> lookUp("  "));
    }

    @Test
    void answerWithoutAWeatherCodeIsReportedAsUnavailable() {
        assertThrows(
                WeatherUnavailableException.class, () -> lookUp("{\"current\":{\"time\":\"now\"}}"));
        assertThrows(WeatherUnavailableException.class, () -> lookUp("{\"error\":true}"));
    }

    @Test
    void unknownWeatherCodeIsReportedAsUnavailable() {
        assertThrows(WeatherUnavailableException.class, () -> lookUp(reply(4)));
        assertThrows(WeatherUnavailableException.class, () -> lookUp(reply(-1)));
        assertThrows(WeatherUnavailableException.class, () -> lookUp(reply(100)));
    }
}