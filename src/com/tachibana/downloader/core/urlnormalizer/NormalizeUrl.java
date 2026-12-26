package com.tachibana.downloader.core.urlnormalizer;

import com.anthonynsimon.url.URL;
import com.anthonynsimon.url.exceptions.MalformedURLException;
import com.tachibana.downloader.core.exception.NormalizeUrlException;
import com.tachibana.downloader.core.utils.Utils;
import java.net.IDN;
import java.util.HashMap;

/* loaded from: classes3.dex */
public class NormalizeUrl {
    private static final HashMap<String, Integer> DEFAULT_PORT_LIST;

    public static class Options {
        public boolean normalizeProtocol = true;
        public String defaultProtocol = Utils.HTTP_PREFIX;
        public boolean removeWWW = false;
        public boolean removeTrailingSlash = true;
        public String[] removeDirectoryIndex = new String[0];
        public boolean removeAuthentication = true;
        public boolean sortQueryParameters = true;
        public boolean removeHash = false;
        public boolean removeProtocol = false;
        public boolean forceHttp = false;
        public boolean forceHttps = false;
        public boolean decodeIDN = true;
    }

    static {
        HashMap<String, Integer> hashMap = new HashMap<>();
        DEFAULT_PORT_LIST = hashMap;
        hashMap.put(Utils.HTTP_PREFIX, 80);
        hashMap.put("https", 443);
        hashMap.put("ftp", 21);
    }

    public static String normalize(String url) throws NormalizeUrlException {
        return normalize(url, null);
    }

    public static String normalize(String url, Options options) throws NormalizeUrlException {
        try {
            return doNormalize(url, options);
        } catch (Exception e) {
            throw new NormalizeUrlException("Cannot normalize URL", e);
        }
    }

    private static String doNormalize(String url, Options options) throws MalformedURLException {
        String host;
        if (url == null || url.isEmpty()) {
            return url;
        }
        if (options == null) {
            options = new Options();
        }
        String trim = url.trim();
        boolean startsWith = trim.startsWith("//");
        if (startsWith || !trim.matches("^.*/")) {
            trim = trim.replaceFirst("^(?!(?:\\w+:)?//)|^//", options.defaultProtocol + "://");
        }
        URL parse = URL.parse(trim);
        String scheme = parse.getScheme();
        String fragment = parse.getFragment();
        String username = parse.getUsername();
        String password = parse.getPassword();
        String query = parse.getQuery();
        String rawPath = parse.getRawPath();
        if (options.decodeIDN) {
            host = IDN.toUnicode(parse.getHost());
        } else {
            host = parse.getHost();
        }
        if (host != null) {
            host = host.replaceFirst("\\.$", "");
            Integer num = DEFAULT_PORT_LIST.get(scheme);
            if (num != null) {
                host = host.replaceFirst(":" + num + "$", "");
            }
            if (options.removeWWW && host.matches("www\\.([a-z\\-\\d]{2,63})\\.([a-z.]{2,5})$")) {
                host = host.replaceFirst("^www\\.", "");
            }
        }
        if (rawPath != null) {
            rawPath = PathResolver.resolve(rawPath, rawPath).replaceAll("(?<!:)/{2,}", "/");
            if (options.removeTrailingSlash) {
                rawPath = rawPath.replaceFirst("/$", "");
            }
        }
        String urlToString = urlToString(scheme, username, password, host, rawPath, query, fragment);
        return (!startsWith || options.normalizeProtocol) ? urlToString : urlToString.replaceFirst("^(?:https?:)?//", "//");
    }

    private static String urlToString(String protocol, String user, String password, String host, String path, String query, String hash) {
        StringBuilder sb = new StringBuilder();
        sb.append(protocol);
        sb.append("://");
        if (user != null && !user.isEmpty()) {
            sb.append(makeUserInfo(user, password));
            sb.append('@');
        }
        if (host != null) {
            sb.append(host);
        }
        if (path != null && !path.isEmpty()) {
            sb.append(path);
        } else if ((query != null && !query.isEmpty()) || (hash != null && !hash.isEmpty())) {
            sb.append("/");
        }
        if (query != null && !query.isEmpty()) {
            sb.append('?');
            sb.append(query);
        }
        if (hash != null && !hash.isEmpty()) {
            sb.append('#');
            sb.append(hash);
        }
        return sb.toString();
    }

    private static String makeUserInfo(String user, String password) {
        return password == null ? user : String.format("%s:%s", user, password);
    }
}
