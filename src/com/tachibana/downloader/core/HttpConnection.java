package com.tachibana.downloader.core;

import android.webkit.CookieManager;
import com.google.common.net.HttpHeaders;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.GeneralSecurityException;
import javax.net.ssl.HttpsURLConnection;

/* loaded from: classes3.dex */
public class HttpConnection implements Runnable {
    public static final int DEFAULT_TIMEOUT = 20000;
    public static final int HTTP_PERMANENT_REDIRECT = 308;
    public static final int HTTP_TEMPORARY_REDIRECT = 307;
    private static final int MAX_REDIRECTS = 5;
    private Listener listener;
    private String referer;
    private URL url;
    private int timeout = 20000;
    private boolean contentRangeLength = false;
    private final TLSSocketFactory socketFactory = new TLSSocketFactory();

    public interface Listener {
        void onConnectionCreated(HttpURLConnection conn);

        void onIOException(IOException e);

        void onMoved(String newUrl, boolean permanently);

        void onResponseHandle(HttpURLConnection conn, int code, String message);

        void onTooManyRedirects();
    }

    public HttpConnection(String url) throws MalformedURLException, GeneralSecurityException {
        this.url = new URL(url);
    }

    public void setReferer(String referer) {
        this.referer = referer;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void contentRangeLength(boolean contentRangeLength) {
        this.contentRangeLength = contentRangeLength;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    @Override // java.lang.Runnable
    public void run() {
        HttpURLConnection connection = null;
        int responseCode = 0;
        int i = 0;
        boolean rangeRequest = false;
        while (true) {
            int next = i + 1;
            if (i >= 5) {
                Listener listener = this.listener;
                if (listener != null) {
                    listener.onTooManyRedirects();
                }
                return;
            }
            try {
                connection = (HttpURLConnection) this.url.openConnection();
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(this.timeout);
                connection.setReadTimeout(this.timeout);
                connection.setRequestProperty(HttpHeaders.ACCEPT_ENCODING, "identity");
                String cookie = CookieManager.getInstance().getCookie(this.url.toString());
                if (cookie != null) {
                    connection.setRequestProperty(HttpHeaders.COOKIE, cookie);
                }
                String str = this.referer;
                if (str != null && !str.isEmpty()) {
                    connection.setRequestProperty(HttpHeaders.REFERER, this.referer);
                }
                if (rangeRequest) {
                    connection.setRequestProperty(HttpHeaders.RANGE, "bytes=0-");
                }
                if (connection instanceof HttpsURLConnection) {
                    ((HttpsURLConnection) connection).setSSLSocketFactory(this.socketFactory);
                }
                Listener listener2 = this.listener;
                if (listener2 != null) {
                    listener2.onConnectionCreated(connection);
                }
                responseCode = connection.getResponseCode();
                if (responseCode == 301 || responseCode == 302 || responseCode == 303
                        || responseCode == 307 || responseCode == 308) {
                    URL url = new URL(this.url, connection.getHeaderField(HttpHeaders.LOCATION));
                    this.url = url;
                    Listener listener3 = this.listener;
                    if (listener3 != null) {
                        listener3.onMoved(url.toString(), responseCode == 301 || responseCode == 308);
                    }
                    if (connection != null) {
                        connection.disconnect();
                    }
                    i = next;
                    continue;
                }
                boolean handled;
                if (rangeRequest) {
                    handled = responseCode == 200 || responseCode == 206;
                } else if (!this.contentRangeLength) {
                    handled = true;
                } else {
                    boolean noContentLength = connection.getHeaderField("content-length") == null;
                    boolean chunked = "chunked".equals(connection.getHeaderField(HttpHeaders.TRANSFER_ENCODING));
                    if (chunked && noContentLength) {
                        if (connection != null) {
                            connection.disconnect();
                        }
                        i = next;
                        rangeRequest = true;
                        continue;
                    }
                    handled = true;
                }
                if (handled) {
                    Listener listener4 = this.listener;
                    if (listener4 != null) {
                        listener4.onResponseHandle(connection, responseCode, connection.getResponseMessage());
                    }
                    if (connection != null) {
                        connection.disconnect();
                    }
                    return;
                }
                if (connection != null) {
                    connection.disconnect();
                }
                i = next;
                rangeRequest = false;
            } catch (IOException e) {
                Listener listener5 = this.listener;
                if (listener5 != null) {
                    listener5.onIOException(e);
                }
                if (connection != null) {
                    connection.disconnect();
                }
                return;
            } catch (Throwable th) {
                if (connection != null) {
                    connection.disconnect();
                }
                throw new RuntimeException(th);
            }
        }
    }
}
