package pl.akmf.ksef.sdk.api.http;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A simple HTTP headers wrapper compatible with Java 8.
 * Provides case-insensitive header lookup similar to java.net.http.HttpHeaders.
 */
public class SimpleHttpHeaders {

    private final Map<String, List<String>> headers;

    public SimpleHttpHeaders(Map<String, List<String>> headers) {
        // Create a case-insensitive copy of the headers
        Map<String, List<String>> normalizedHeaders = new LinkedHashMap<>();
        if (headers != null) {
            for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                String key = entry.getKey();
                // HttpURLConnection returns null key for status line
                if (key != null) {
                    String normalizedKey = key.toLowerCase();
                    List<String> values = entry.getValue();
                    if (values != null) {
                        normalizedHeaders.put(normalizedKey,
                            Collections.unmodifiableList(new ArrayList<>(values)));
                    }
                }
            }
        }
        this.headers = Collections.unmodifiableMap(normalizedHeaders);
    }

    /**
     * Returns the first value for the given header name, if present.
     * Header name matching is case-insensitive.
     *
     * @param name the header name
     * @return an Optional containing the first value, or empty if not present
     */
    public Optional<String> firstValue(String name) {
        if (name == null) {
            return Optional.empty();
        }
        List<String> values = headers.get(name.toLowerCase());
        if (values == null || values.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(values.get(0));
    }

    /**
     * Returns all values for the given header name.
     * Header name matching is case-insensitive.
     *
     * @param name the header name
     * @return a list of values (empty if header not present)
     */
    public List<String> allValues(String name) {
        if (name == null) {
            return Collections.emptyList();
        }
        List<String> values = headers.get(name.toLowerCase());
        return values != null ? values : Collections.emptyList();
    }

    /**
     * Returns an unmodifiable map of all headers.
     * Header names are normalized to lowercase.
     *
     * @return map of header names to lists of values
     */
    public Map<String, List<String>> map() {
        return headers;
    }

    @Override
    public String toString() {
        return headers.toString();
    }
}
