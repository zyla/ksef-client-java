package pl.akmf.ksef.sdk.util;

import java.net.Proxy;

public class HttpClientConfig {
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 30000;
    private Proxy proxy;

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public HttpClientConfig setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
        return this;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public HttpClientConfig setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
        return this;
    }

    public Proxy getProxy() {
        return proxy;
    }

    public HttpClientConfig setProxy(Proxy proxy) {
        this.proxy = proxy;
        return this;
    }
}
