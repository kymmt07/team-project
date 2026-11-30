package data_access;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * The real network client, built on java.net.http.
 */
public class JavaNetFirebaseHttpClient implements FirebaseHttpClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final int HTTP_OK_MIN = 200;
    private static final int HTTP_OK_MAX = 299;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .build();

    @Override
    public String send(String method, String url, String body) throws IOException {
        final HttpRequest.BodyPublisher publisher;
        if (body == null) {
            publisher = HttpRequest.BodyPublishers.noBody();
        }
        else {
            publisher = HttpRequest.BodyPublishers.ofString(body);
        }

        final HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/json")
                .method(method, publisher)
                .build();

        try {
            final HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());
            final int status = response.statusCode();
            if (status < HTTP_OK_MIN || status > HTTP_OK_MAX) {
                throw new IOException("Firebase returned HTTP " + status);
            }
            return response.body();
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("Request was interrupted", ex);
        }
    }
}