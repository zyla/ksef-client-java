package pl.akmf.ksef.sdk.api.http;

/**
 * A simple HTTP response wrapper compatible with Java 8.
 * Mirrors the essential API of java.net.http.HttpResponse.
 *
 * @param <T> the type of the response body
 */
public class SimpleHttpResponse<T> {

    private final int statusCode;
    private final SimpleHttpHeaders headers;
    private final T body;

    public SimpleHttpResponse(int statusCode, SimpleHttpHeaders headers, T body) {
        this.statusCode = statusCode;
        this.headers = headers;
        this.body = body;
    }

    /**
     * Returns the HTTP status code of this response.
     *
     * @return the status code
     */
    public int statusCode() {
        return statusCode;
    }

    /**
     * Returns the response headers.
     *
     * @return the headers
     */
    public SimpleHttpHeaders headers() {
        return headers;
    }

    /**
     * Returns the body of this response.
     *
     * @return the response body
     */
    public T body() {
        return body;
    }

    @Override
    public String toString() {
        return "SimpleHttpResponse{statusCode=" + statusCode + ", headers=" + headers + "}";
    }
}
