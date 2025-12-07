package pl.akmf.ksef.sdk.api.http;

import java.io.IOException;

/**
 * A simple HTTP client interface compatible with Java 8.
 * Implementations handle the actual HTTP communication.
 */
public interface SimpleHttpClient {

    /**
     * Sends the given HTTP request and returns the response.
     * This is a synchronous (blocking) operation.
     *
     * @param request the request to send
     * @return the HTTP response with body as byte array
     * @throws IOException if an I/O error occurs during the request
     */
    SimpleHttpResponse<byte[]> send(SimpleHttpRequest request) throws IOException;
}
