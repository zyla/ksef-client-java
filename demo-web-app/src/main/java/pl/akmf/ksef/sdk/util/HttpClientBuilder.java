package pl.akmf.ksef.sdk.util;

import pl.akmf.ksef.sdk.api.http.HttpURLConnectionClient;
import pl.akmf.ksef.sdk.api.http.SimpleHttpClient;

public class HttpClientBuilder {

    private HttpClientBuilder() {
    }

    public static SimpleHttpClient createHttpClient(HttpClientConfig config) {
        HttpURLConnectionClient.Builder builder = HttpURLConnectionClient.builder()
                .connectTimeout(config.getConnectTimeoutMs())
                .readTimeout(config.getReadTimeoutMs());

        if (config.getProxy() != null) {
            builder.proxy(config.getProxy());
        }

        return builder.build();
    }
}
