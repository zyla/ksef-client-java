package pl.akmf.ksef.sdk.api.http;

import java.net.URI;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A simple HTTP request representation compatible with Java 8.
 * Mirrors the essential API of java.net.http.HttpRequest.
 */
public class SimpleHttpRequest {

    private static final String GET = "GET";
    private static final String POST = "POST";
    private static final String PUT = "PUT";
    private static final String DELETE = "DELETE";

    private final URI uri;
    private final String method;
    private final Map<String, String> headers;
    private final byte[] body;
    private final long timeoutMillis;

    private SimpleHttpRequest(URI uri, String method, Map<String, String> headers,
                              byte[] body, long timeoutMillis) {
        this.uri = Objects.requireNonNull(uri, "URI must not be null");
        this.method = Objects.requireNonNull(method, "Method must not be null");
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(headers));
        this.body = body;
        this.timeoutMillis = timeoutMillis;
    }

    /**
     * Returns the request URI.
     *
     * @return the URI
     */
    public URI uri() {
        return uri;
    }

    /**
     * Returns the HTTP method (GET, POST, PUT, DELETE, etc.).
     *
     * @return the method
     */
    public String method() {
        return method;
    }

    /**
     * Returns an unmodifiable map of request headers.
     *
     * @return the headers
     */
    public Map<String, String> headers() {
        return headers;
    }

    /**
     * Returns the request body, or null if none.
     *
     * @return the body bytes or null
     */
    public byte[] body() {
        return body;
    }

    /**
     * Returns the timeout in milliseconds, or 0 if no timeout is set.
     *
     * @return timeout in milliseconds
     */
    public long timeoutMillis() {
        return timeoutMillis;
    }

    /**
     * Creates a new request builder.
     *
     * @return a new Builder instance
     */
    public static Builder newBuilder() {
        return new Builder();
    }

    @Override
    public String toString() {
        return "SimpleHttpRequest{method=" + method + ", uri=" + uri + "}";
    }

    /**
     * Builder for SimpleHttpRequest.
     */
    public static class Builder {
        private URI uri;
        private String method = GET;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private byte[] body;
        private long timeoutMillis;

        Builder() {
        }

        /**
         * Sets the request URI.
         *
         * @param uri the URI
         * @return this builder
         */
        public Builder uri(URI uri) {
            this.uri = uri;
            return this;
        }

        /**
         * Sets the HTTP method and body.
         *
         * @param method the HTTP method
         * @param body the body bytes (may be null)
         * @return this builder
         */
        public Builder method(String method, byte[] body) {
            this.method = Objects.requireNonNull(method, "Method must not be null");
            this.body = body;
            return this;
        }

        /**
         * Sets the request method to GET with no body.
         *
         * @return this builder
         */
        public Builder GET() {
            this.method = GET;
            this.body = null;
            return this;
        }

        /**
         * Sets the request method to POST with the given body.
         *
         * @param body the body bytes
         * @return this builder
         */
        public Builder POST(byte[] body) {
            this.method = POST;
            this.body = body;
            return this;
        }

        /**
         * Sets the request method to PUT with the given body.
         *
         * @param body the body bytes
         * @return this builder
         */
        public Builder PUT(byte[] body) {
            this.method = PUT;
            this.body = body;
            return this;
        }

        /**
         * Sets the request method to DELETE with no body.
         *
         * @return this builder
         */
        public Builder DELETE() {
            this.method = DELETE;
            this.body = null;
            return this;
        }

        /**
         * Adds a header to the request.
         *
         * @param name the header name
         * @param value the header value
         * @return this builder
         */
        public Builder header(String name, String value) {
            this.headers.put(name, value);
            return this;
        }

        /**
         * Sets the request timeout in milliseconds.
         *
         * @param millis the timeout in milliseconds
         * @return this builder
         */
        public Builder timeout(long millis) {
            this.timeoutMillis = millis;
            return this;
        }

        /**
         * Builds the request.
         *
         * @return a new SimpleHttpRequest instance
         */
        public SimpleHttpRequest build() {
            return new SimpleHttpRequest(uri, method, headers, body, timeoutMillis);
        }
    }
}
