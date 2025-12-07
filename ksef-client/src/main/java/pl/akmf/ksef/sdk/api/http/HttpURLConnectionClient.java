package pl.akmf.ksef.sdk.api.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.util.Map;

/**
 * An HTTP client implementation based on {@link HttpURLConnection}.
 * Compatible with Java 8.
 */
public class HttpURLConnectionClient implements SimpleHttpClient {

    private static final int DEFAULT_BUFFER_SIZE = 8192;

    private final int connectTimeoutMs;
    private final int readTimeoutMs;
    private final Proxy proxy;

    /**
     * Creates a new HttpURLConnectionClient with the specified configuration.
     *
     * @param connectTimeoutMs connection timeout in milliseconds (0 = infinite)
     * @param readTimeoutMs read timeout in milliseconds (0 = infinite)
     * @param proxy the proxy to use, or null for direct connection
     */
    public HttpURLConnectionClient(int connectTimeoutMs, int readTimeoutMs, Proxy proxy) {
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
        this.proxy = proxy;
    }

    @Override
    public SimpleHttpResponse<byte[]> send(SimpleHttpRequest request) throws IOException {
        URL url = request.uri().toURL();
        HttpURLConnection conn = openConnection(url);

        try {
            configureConnection(conn, request);
            writeRequestBody(conn, request);
            return readResponse(conn);
        } finally {
            conn.disconnect();
        }
    }

    private HttpURLConnection openConnection(URL url) throws IOException {
        if (proxy != null) {
            return (HttpURLConnection) url.openConnection(proxy);
        }
        return (HttpURLConnection) url.openConnection();
    }

    private void configureConnection(HttpURLConnection conn, SimpleHttpRequest request) throws IOException {
        // Set timeouts: prefer request-level timeout, fall back to client defaults
        int timeout = request.timeoutMillis() > 0
            ? (int) request.timeoutMillis()
            : connectTimeoutMs;
        conn.setConnectTimeout(timeout);
        conn.setReadTimeout(timeout > 0 ? timeout : readTimeoutMs);

        // Set method
        conn.setRequestMethod(request.method());
        conn.setDoInput(true);

        // Set headers
        for (Map.Entry<String, String> header : request.headers().entrySet()) {
            conn.setRequestProperty(header.getKey(), header.getValue());
        }
    }

    private void writeRequestBody(HttpURLConnection conn, SimpleHttpRequest request) throws IOException {
        byte[] body = request.body();
        if (body != null && body.length > 0) {
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body);
                os.flush();
            }
        }
    }

    private SimpleHttpResponse<byte[]> readResponse(HttpURLConnection conn) throws IOException {
        int statusCode = conn.getResponseCode();
        SimpleHttpHeaders headers = new SimpleHttpHeaders(conn.getHeaderFields());

        // Use error stream for 4xx/5xx responses
        InputStream inputStream = null;
        try {
            if (statusCode >= 400) {
                inputStream = conn.getErrorStream();
            } else {
                inputStream = conn.getInputStream();
            }
            byte[] responseBody = readAllBytes(inputStream);
            return new SimpleHttpResponse<>(statusCode, headers, responseBody);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException ignored) {
                    // Ignore close exceptions
                }
            }
        }
    }

    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return new byte[0];
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[DEFAULT_BUFFER_SIZE];
        int bytesRead;
        while ((bytesRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, bytesRead);
        }
        return buffer.toByteArray();
    }

    /**
     * Creates a new builder for HttpURLConnectionClient.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for HttpURLConnectionClient.
     */
    public static class Builder {
        private int connectTimeoutMs = 30000; // 30 seconds default
        private int readTimeoutMs = 30000;    // 30 seconds default
        private Proxy proxy;

        Builder() {
        }

        /**
         * Sets the connection timeout in milliseconds.
         *
         * @param millis the timeout in milliseconds
         * @return this builder
         */
        public Builder connectTimeout(long millis) {
            this.connectTimeoutMs = (int) millis;
            return this;
        }

        /**
         * Sets the read timeout in milliseconds.
         *
         * @param millis the timeout in milliseconds
         * @return this builder
         */
        public Builder readTimeout(long millis) {
            this.readTimeoutMs = (int) millis;
            return this;
        }

        /**
         * Sets the proxy to use for connections.
         *
         * @param proxy the proxy, or null for direct connection
         * @return this builder
         */
        public Builder proxy(Proxy proxy) {
            this.proxy = proxy;
            return this;
        }

        /**
         * Builds the HttpURLConnectionClient.
         *
         * @return a new HttpURLConnectionClient instance
         */
        public HttpURLConnectionClient build() {
            return new HttpURLConnectionClient(connectTimeoutMs, readTimeoutMs, proxy);
        }
    }
}
