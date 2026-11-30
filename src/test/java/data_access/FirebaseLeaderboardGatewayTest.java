package data_access;

import entity.LeaderboardEntry;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import use_case.leaderboard.LeaderboardUnavailableException;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirebaseLeaderboardGatewayTest {

    private static final String BASE = "https://example.firebaseio.com";

    private static class FakeHttp implements FirebaseHttpClient {
        private int calls;
        private String method;
        private String url;
        private String body;
        private String response = "null";
        private boolean offline;

        @Override
        public String send(String method, String url, String body) throws IOException {
            calls++;
            this.method = method;
            this.url = url;
            this.body = body;
            if (offline) {
                throw new IOException("offline");
            }
            return response;
        }
    }

    @Test
    void submitSendsPutWithUsernameAndCount() throws Exception {
        final FakeHttp http = new FakeHttp();
        new FirebaseLeaderboardGateway(BASE + "/", http).submit(new LeaderboardEntry("alice", 5));

        assertEquals("PUT", http.method);
        assertEquals(BASE + "/leaderboard/u-alice.json", http.url);
        final JSONObject sent = new JSONObject(http.body);
        assertEquals("alice", sent.getString("username"));
        assertEquals(5, sent.getInt("harvestCount"));
    }

    @Test
    void forbiddenCharactersAreEscapedInTheKey() throws Exception {
        final FakeHttp http = new FakeHttp();
        new FirebaseLeaderboardGateway(BASE, http).submit(new LeaderboardEntry("a.b/c", 1));

        assertEquals(BASE + "/leaderboard/u-a_2Eb_2Fc.json", http.url);
        assertEquals("a.b/c", new JSONObject(http.body).getString("username"));
    }

    @Test
    void removeSendsDeleteWithoutBody() throws Exception {
        final FakeHttp http = new FakeHttp();
        new FirebaseLeaderboardGateway(BASE, http).remove("bob");

        assertEquals("DELETE", http.method);
        assertEquals(BASE + "/leaderboard/u-bob.json", http.url);
        assertNull(http.body);
    }

    @Test
    void getAllReturnsEmptyListWhenFirebaseSaysNull() throws Exception {
        final FakeHttp http = new FakeHttp();
        http.response = "null";

        assertTrue(new FirebaseLeaderboardGateway(BASE, http).getAll().isEmpty());
        assertEquals("GET", http.method);
        assertEquals(BASE + "/leaderboard.json", http.url);
    }

    @Test
    void getAllParsesEntriesAndSkipsBadOnes() throws Exception {
        final FakeHttp http = new FakeHttp();
        http.response = "{\"u-alice\":{\"username\":\"alice\",\"harvestCount\":5},"
                + "\"u-bob\":{\"username\":\"bob\",\"harvestCount\":3},"
                + "\"u-bad\":{\"username\":\"x\"},"
                + "\"junk\":7}";

        final List<LeaderboardEntry> entries = new FirebaseLeaderboardGateway(BASE, http).getAll();

        final Set<String> names = new HashSet<>();
        for (LeaderboardEntry entry : entries) {
            names.add(entry.getUsername() + ":" + entry.getHarvestCount());
        }
        assertEquals(2, entries.size());
        assertTrue(names.contains("alice:5"));
        assertTrue(names.contains("bob:3"));
    }

    @Test
    void networkFailureBecomesUnavailable() {
        final FakeHttp http = new FakeHttp();
        http.offline = true;
        final FirebaseLeaderboardGateway gateway = new FirebaseLeaderboardGateway(BASE, http);

        assertThrows(LeaderboardUnavailableException.class, gateway::getAll);
    }

    @Test
    void unreadableResponseBecomesUnavailable() {
        final FakeHttp http = new FakeHttp();
        http.response = "<html>not json</html>";

        assertThrows(LeaderboardUnavailableException.class,
                () -> new FirebaseLeaderboardGateway(BASE, http).getAll());
    }

    @Test
    void emptyUsernameIsRejectedWithoutSendingAnything() {
        final FakeHttp http = new FakeHttp();
        final FirebaseLeaderboardGateway gateway = new FirebaseLeaderboardGateway(BASE, http);

        assertThrows(LeaderboardUnavailableException.class, () -> gateway.remove(""));
        assertEquals(0, http.calls);
    }
}