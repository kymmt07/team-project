package data_access;

import entity.WeatherCondition;
import java.io.IOException;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.weather.WeatherGateway;
import use_case.weather.WeatherUnavailableException;

/**
 * Current weather from the Open-Meteo REST API (https://open-meteo.com). The service needs no
 * account or API key. It answers with a numeric WMO weather code, which this class turns into a
 * {@link WeatherCondition}.
 */
public class OpenMeteoWeatherGateway implements WeatherGateway {

    private static final String BASE_URL = "https://api.open-meteo.com/v1/forecast";
    // Toronto, where the game is played.
    private static final double TORONTO_LATITUDE = 43.65;
    private static final double TORONTO_LONGITUDE = -79.38;

    private static final int LAST_CLEAR_CODE = 1;
    private static final int FIRST_DRIZZLE_CODE = 51;
    private static final int LAST_RAIN_CODE = 67;
    private static final int FIRST_SNOW_CODE = 71;
    private static final int LAST_SNOW_CODE = 77;
    private static final int FIRST_SHOWER_CODE = 80;
    private static final int LAST_SHOWER_CODE = 82;
    private static final int FIRST_SNOW_SHOWER_CODE = 85;
    private static final int LAST_SNOW_SHOWER_CODE = 86;
    private static final int FIRST_THUNDERSTORM_CODE = 95;
    private static final int LAST_THUNDERSTORM_CODE = 99;

    private final String url;
    private final FirebaseHttpClient http;

    /** Uses the real network and the weather at Toronto. */
    public OpenMeteoWeatherGateway() {
        this(TORONTO_LATITUDE, TORONTO_LONGITUDE, new JavaNetFirebaseHttpClient());
    }

    /**
     * Builds a gateway for any place and any HTTP client (tests pass a fake one).
     *
     * @param latitude the latitude of the place
     * @param longitude the longitude of the place
     * @param http the client used to send the request
     */
    public OpenMeteoWeatherGateway(double latitude, double longitude, FirebaseHttpClient http) {
        this.url =
                BASE_URL + "?latitude=" + latitude + "&longitude=" + longitude + "&current=weather_code";
        this.http = http;
    }

    @Override
    public WeatherCondition getCurrentWeather() throws WeatherUnavailableException {
        final String body;
        try {
            body = http.send("GET", url, null);
        } catch (IOException ex) {
            throw new WeatherUnavailableException("Could not reach the weather service.", ex);
        }
        return parse(body);
    }

    private WeatherCondition parse(String body) throws WeatherUnavailableException {
        if (body == null || body.trim().isEmpty()) {
            throw new WeatherUnavailableException("The weather service sent an empty answer.");
        }
        try {
            final JSONObject current = new JSONObject(body).getJSONObject("current");
            return toCondition(current.getInt("weather_code"));
        } catch (JSONException ex) {
            throw new WeatherUnavailableException("The weather service sent unreadable data.", ex);
        }
    }

    /**
     * Turns a WMO weather code into a game weather condition.
     *
     * @param code the weather code from Open-Meteo
     * @return the matching condition
     * @throws WeatherUnavailableException if the code is not a known WMO code
     */
    static WeatherCondition toCondition(int code) throws WeatherUnavailableException {
        final WeatherCondition result;
        if (code >= 0 && code <= LAST_CLEAR_CODE) {
            result = WeatherCondition.SUNNY;
        } else if (isCloudyCode(code)) {
            result = WeatherCondition.CLOUDY;
        } else if (isBetween(code, FIRST_DRIZZLE_CODE, LAST_RAIN_CODE)
                || isBetween(code, FIRST_SHOWER_CODE, LAST_SHOWER_CODE)
                || isBetween(code, FIRST_THUNDERSTORM_CODE, LAST_THUNDERSTORM_CODE)) {
            result = WeatherCondition.RAINY;
        } else if (isBetween(code, FIRST_SNOW_CODE, LAST_SNOW_CODE)
                || isBetween(code, FIRST_SNOW_SHOWER_CODE, LAST_SNOW_SHOWER_CODE)) {
            result = WeatherCondition.SNOWY;
        } else {
            throw new WeatherUnavailableException("Unknown weather code " + code + ".");
        }
        return result;
    }

    // 2 = partly cloudy, 3 = overcast, 45 and 48 = fog.
    private static boolean isCloudyCode(int code) {
        final int partlyCloudy = 2;
        final int overcast = 3;
        final int fog = 45;
        final int rimeFog = 48;
        return code == partlyCloudy || code == overcast || code == fog || code == rimeFog;
    }

    private static boolean isBetween(int code, int first, int last) {
        return code >= first && code <= last;
    }
}