package data_access;

import java.io.IOException;

/**
 * Sends one HTTP request to Firebase and returns the response body.
 * Kept as an interface so tests can use a fake instead of the network.
 */
public interface FirebaseHttpClient {

    /**
     * Sends a request.
     * @param method the HTTP method, e.g. "GET", "PUT", "DELETE"
     * @param url the full URL
     * @param body the request body, or null for none
     * @return the response body
     * @throws IOException if the network fails or the status is not 2xx
     */
    String send(String method, String url, String body) throws IOException;
}