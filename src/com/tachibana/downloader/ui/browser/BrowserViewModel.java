package com.tachibana.downloader.ui.browser;

import android.app.Application;
import android.graphics.Bitmap;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.databinding.ObservableBoolean;
import androidx.databinding.ObservableField;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.storage.BrowserRepository;
import com.tachibana.downloader.core.utils.Utils;
import io.reactivex.Maybe;
import io.reactivex.Observable;
import io.reactivex.Single;
import io.reactivex.functions.Function;
import io.reactivex.subjects.PublishSubject;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes3.dex */
public class BrowserViewModel extends AndroidViewModel {
    private static final String DESKTOP_DEVICE = "X11; Linux x86_64";
    private static final String DESKTOP_USER_AGENT_FALLBACK = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/37.0.2049.0 Safari/537.36";
    private static final String HEADER_DNT = "DNT";
    private static final String PATTERN_USER_AGENT = "([^)]+ \\()([^)]+)(\\) .*)";
    private static final String TAG = "BrowserViewModel";
    private String desktopUserAgent;
    private final DownloadListener downloadListener;
    public PublishSubject<DownloadRequest> downloadRequestEvent;
    private boolean isDesktopMode;
    public ObservableBoolean isSecureConnection;
    private String mobileUserAgent;
    public SettingsRepository pref;
    public BrowserRepository repo;
    private final HashMap<String, String> requestHeaders;
    private boolean requestStop;
    public ObservableField<String> title;
    public ObservableField<String> url;
    private final MutableLiveData<UrlFetchState> urlFetchState;
    private final WebChromeClient webChromeClient;
    private final WebViewClient webViewClient;

    static /* synthetic */ BrowserBookmark lambda$addBookmark$0(BrowserBookmark browserBookmark, Long l) throws Exception {
        return browserBookmark;
    }

    public enum UrlFetchState {
        UNKNOWN,
        PAGE_STARTED,
        FETCHING,
        PAGE_FINISHED;

        private int progress = 0;

        UrlFetchState() {
        }

        public UrlFetchState progress(int progress) {
            this.progress = progress;
            return this;
        }

        public int progress() {
            return this.progress;
        }
    }

    public BrowserViewModel(Application application) {
        super(application);
        this.urlFetchState = new MutableLiveData<>(UrlFetchState.UNKNOWN);
        this.url = new ObservableField<>();
        this.title = new ObservableField<>();
        this.isSecureConnection = new ObservableBoolean(false);
        this.downloadRequestEvent = PublishSubject.create();
        this.requestStop = false;
        this.isDesktopMode = false;
        this.webViewClient = new WebViewClient() { // from class: com.tachibana.downloader.ui.browser.BrowserViewModel.1
            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return validateAndLoad(view, request.getUrl().toString());
            }

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return validateAndLoad(view, url);
            }

            private boolean validateAndLoad(WebView view, String url) {
                if (!Patterns.WEB_URL.matcher(url).matches()) {
                    return false;
                }
                view.loadUrl(url);
                return true;
            }

            @Override // android.webkit.WebViewClient
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                BrowserViewModel.this.url.set(url);
                BrowserViewModel.this.isSecureConnection.set(url != null && url.startsWith("https"));
                if (BrowserViewModel.this.requestStop) {
                    return;
                }
                BrowserViewModel.this.urlFetchState.postValue(UrlFetchState.PAGE_STARTED);
            }

            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                String title = view.getTitle();
                if (!TextUtils.isEmpty(title)) {
                    url = title;
                }
                BrowserViewModel.this.title.set(url);
                if (BrowserViewModel.this.requestStop) {
                    return;
                }
                BrowserViewModel.this.urlFetchState.postValue(UrlFetchState.PAGE_FINISHED);
            }

            @Override // android.webkit.WebViewClient
            public void onLoadResource(WebView view, String url) {
                super.onLoadResource(view, url);
                view.evaluateJavascript("var v = document.querySelector('meta[name=\"viewport\"]');if (v) v.setAttribute('content', 'width=1024, initial-scale=' + (window.screen.width / 1024));", null);
            }
        };
        this.webChromeClient = new WebChromeClient() { // from class: com.tachibana.downloader.ui.browser.BrowserViewModel.2
            @Override // android.webkit.WebChromeClient
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                if (BrowserViewModel.this.requestStop) {
                    return;
                }
                BrowserViewModel.this.urlFetchState.postValue(UrlFetchState.FETCHING.progress(newProgress));
            }
        };
        this.downloadListener = new DownloadListener() { // from class: com.tachibana.downloader.ui.browser.BrowserViewModel.3
            @Override // android.webkit.DownloadListener
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
                BrowserViewModel.this.downloadRequestEvent.onNext(new DownloadRequest(url));
            }
        };
        this.pref = RepositoryHelper.getSettingsRepository(application);
        this.repo = RepositoryHelper.getBrowserRepository(application);
        this.requestHeaders = new HashMap<>();
    }

    void initWebView(WebView webView) {
        webView.setWebViewClient(this.webViewClient);
        webView.setWebChromeClient(this.webChromeClient);
        webView.setDownloadListener(this.downloadListener);
        WebSettings settings = webView.getSettings();
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NORMAL);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setGeolocationEnabled(false);
        settings.setMixedContentMode(2);
        initUserAgent(settings);
        applyPrefs(webView);
    }

    private void initUserAgent(WebSettings settings) {
        String userAgentString = settings.getUserAgentString();
        Matcher matcher = Pattern.compile(PATTERN_USER_AGENT).matcher(userAgentString);
        if (matcher.matches()) {
            String replace = matcher.group(2).replace("; wv", "");
            this.mobileUserAgent = matcher.group(1) + replace + matcher.group(3);
            this.desktopUserAgent = matcher.group(1) + DESKTOP_DEVICE + matcher.group(3).replace(" Mobile ", " ");
            settings.setUserAgentString(replace);
            return;
        }
        Log.e(TAG, "Couldn't parse the user agent: " + userAgentString);
        this.mobileUserAgent = settings.getUserAgentString();
        this.desktopUserAgent = DESKTOP_USER_AGENT_FALLBACK;
    }

    void applyPrefs(WebView webView) {
        if (this.pref.browserDoNotTrack()) {
            this.requestHeaders.put("DNT", "1");
        } else {
            this.requestHeaders.remove("DNT");
        }
        allowJavaScript(webView, this.pref.browserAllowJavaScript());
        enableCookies(this.pref.browserEnableCookies());
        enableCaching(webView, this.pref.browserEnableCaching());
        allowPopupWindows(webView, this.pref.browserAllowPopupWindows());
        enableDesktopMode(webView, this.isDesktopMode);
    }

    private void allowJavaScript(WebView webView, boolean enable) {
        webView.getSettings().setJavaScriptEnabled(enable);
    }

    private void enableCaching(WebView webView, boolean enable) {
        WebSettings settings = webView.getSettings();
        if (enable) {
            settings.setCacheMode(-1);
            settings.setDatabaseEnabled(true);
            settings.setDomStorageEnabled(true);
        } else {
            settings.setCacheMode(2);
            settings.setDatabaseEnabled(false);
            settings.setDomStorageEnabled(false);
            WebStorage.getInstance().deleteAllData();
            webView.clearCache(true);
        }
    }

    private void allowPopupWindows(WebView webView, boolean enable) {
        WebSettings settings = webView.getSettings();
        if (enable) {
            settings.setSupportMultipleWindows(true);
            settings.setJavaScriptCanOpenWindowsAutomatically(true);
        } else {
            settings.setSupportMultipleWindows(false);
            settings.setJavaScriptCanOpenWindowsAutomatically(false);
        }
    }

    private void enableCookies(boolean enable) {
        CookieManager.getInstance().setAcceptCookie(enable);
        if (enable) {
            return;
        }
        Utils.deleteCookies();
    }

    void enableDesktopMode(WebView webView, boolean enable) {
        this.isDesktopMode = enable;
        WebSettings settings = webView.getSettings();
        settings.setUserAgentString(enable ? this.desktopUserAgent : this.mobileUserAgent);
        settings.setUseWideViewPort(enable);
        settings.setLoadWithOverviewMode(enable);
    }

    boolean isDesktopMode() {
        return this.isDesktopMode;
    }

    public LiveData<UrlFetchState> observeUrlFetchState() {
        return this.urlFetchState;
    }

    void loadUrl(WebView webView) {
        this.requestStop = false;
        String str = this.url.get();
        if (TextUtils.isEmpty(str)) {
            return;
        }
        String smartUrlFilter = Utils.smartUrlFilter(str);
        if (smartUrlFilter == null) {
            smartUrlFilter = Utils.getFormattedSearchUrl(this.pref.browserSearchEngine(), str);
        }
        this.url.set(smartUrlFilter);
        webView.loadUrl(smartUrlFilter, this.requestHeaders);
    }

    void stopLoading(WebView webView) {
        webView.stopLoading();
        this.requestStop = true;
        this.urlFetchState.postValue(UrlFetchState.UNKNOWN);
    }

    void loadStartPage(WebView webView) {
        this.url.set(this.pref.browserStartPage());
        loadUrl(webView);
    }

    Single<BrowserBookmark> addBookmark() {
        String str = this.url.get();
        if (TextUtils.isEmpty(str)) {
            return Single.error(new NullPointerException("Url is empty or null"));
        }
        String str2 = this.title.get();
        if (TextUtils.isEmpty(str2)) {
            str2 = str;
        }
        final BrowserBookmark browserBookmark = new BrowserBookmark(str, str2, System.currentTimeMillis());
        return this.repo.addBookmark(browserBookmark).map(new Function() { // from class: com.tachibana.downloader.ui.browser.BrowserViewModel$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                return BrowserViewModel.lambda$addBookmark$0(browserBookmark, (Long) obj);
            }
        });
    }

    Maybe<BrowserBookmark> getBookmarkForCurrentPage() {
        String str = this.url.get();
        if (TextUtils.isEmpty(str)) {
            return Maybe.error(new NullPointerException("url is null"));
        }
        return this.repo.getBookmarkByUrlSingle(str).toMaybe();
    }

    Maybe<Boolean> isCurrentPageBookmarked() {
        return getBookmarkForCurrentPage().map(new Function() { // from class: com.tachibana.downloader.ui.browser.BrowserViewModel$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) {
                Boolean valueOf;
                valueOf = Boolean.valueOf(obj != null);
                return valueOf;
            }
        });
    }

    Observable<DownloadRequest> observeDownloadRequests() {
        return this.downloadRequestEvent;
    }

    public static class DownloadRequest {
        private final String url;

        private DownloadRequest(String url) {
            this.url = url;
        }

        public String getUrl() {
            return this.url;
        }
    }
}
