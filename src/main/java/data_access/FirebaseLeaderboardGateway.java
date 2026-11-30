package data_access;

import entity.LeaderboardEntry;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.leaderboard.LeaderboardGateway;
import use_case.leaderboard.LeaderboardUnavailableException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * The online leaderboard, stored in a Firebase Realtime Database through its REST API.
 * Only usernames and harvest counts are stored.
 */
public class FirebaseLeaderboardGateway implements LeaderboardGateway {

    private static final String PATH = "leaderboard";
    // The "u-" prefix stops Firebase from turning keys like "0", "1" into an array.
    private static final String KEY_PREFIX = "u-";
    // Firebase keys may be at most 768 bytes; stay safely below that.
    private static final int MAX_KEY_LENGTH = 700;
    private static final String HEX = "0123456789ABCDEF";
    private static final int BYTE_MASK = 0xFF;
    private static final int NIBBLE_MASK = 0xF;
    private static final int NIBBLE_BITS = 4;

    private final String databaseUrl;
    private final FirebaseHttpClient http;

    public FirebaseLeaderboardGateway(String databaseUrl) {
        this(databaseUrl, new JavaNetFirebaseHttpClient());
    }

    public FirebaseLeaderboardGateway(String databaseUrl, FirebaseHttpClient http) {
        this.databaseUrl = databaseUrl.replaceAll("/+$", "");
        this.http = http;
    }

    @Override
    public void submit(LeaderboardEntry entry) throws LeaderboardUnavailableException {
        final JSONObject json = new JSONObject();
        json.put("username", entry.getUsername());
        json.put("harvestCount", entry.getHarvestCount());
        send("PUT", entryUrl(entry.getUsername()), json.toString());
    }

    @Override
    public void remove(String username) throws LeaderboardUnavailableException {
        send("DELETE", entryUrl(username), null);
    }

    @Override
    public List<LeaderboardEntry> getAll() throws LeaderboardUnavailableException {
        final String body = send("GET", databaseUrl + "/" + PATH + ".json", null);
        return parse(body);
    }

    private List<LeaderboardEntry> parse(String body) throws LeaderboardUnavailableException {
        final List<LeaderboardEntry> entries = new ArrayList<>();
        // Firebase answers "null" when nothing is stored yet.
        if (body == null || body.trim().isEmpty() || "null".equals(body.trim())) {
            return entries;
        }
        try {
            final JSONObject root = new JSONObject(body);
            for (String key : root.keySet()) {
                final JSONObject value = root.optJSONObject(key);
                if (value == null) {
                    continue;
                }
                final String username = value.optString("username", "");
                final int count = value.optInt("harvestCount", -1);
                if (!username.isEmpty() && count >= 0) {
                    entries.add(new LeaderboardEntry(username, count));
                }
            }
        }
        catch (JSONException ex) {
            throw new LeaderboardUnavailableException(
                    "The online leaderboard sent unreadable data.", ex);
        }
        return entries;
    }

    private String send(String method, String url, String body)
            throws LeaderboardUnavailableException {
        try {
            return http.send(method, url, body);
        }
        catch (IOException ex) {
            throw new LeaderboardUnavailableException(
                    "Could not reach the online leaderboard.", ex);
        }
    }

    private String entryUrl(String username) throws LeaderboardUnavailableException {
        if (username == null || username.isEmpty()) {
            throw new LeaderboardUnavailableException("Invalid username for the online leaderboard.");
        }
        final String key = KEY_PREFIX + encodeKey(username);
        if (key.length() > MAX_KEY_LENGTH) {
            throw new LeaderboardUnavailableException("Username is too long for the online leaderboard.");
        }
        return databaseUrl + "/" + PATH + "/" + key + ".json";
    }

    /**
     * Keeps letters, digits and '-', and writes every other byte as '_' plus two hex digits,
     * so characters Firebase forbids in keys (. $ # [ ] /) never appear.
     * @param username the in-game username
     * @return a key that is safe to use in a Firebase path
     */
    static String encodeKey(String username) {
        final StringBuilder sb = new StringBuilder();
        for (byte b : username.getBytes(StandardCharsets.UTF_8)) {
            final char c = (char) (b & BYTE_MASK);
            final boolean safe = c >= 'a' && c <= 'z'
                    || c >= 'A' && c <= 'Z'
                    || c >= '0' && c <= '9'
                    || c == '-';
            if (safe) {
                sb.append(c);
            }
            else {
                sb.append('_')
                        .append(HEX.charAt(b >> NIBBLE_BITS & NIBBLE_MASK))
                        .append(HEX.charAt(b & NIBBLE_MASK));
            }
        }
        return sb.toString();
    }
}