package com.tachibana.downloader.control;

import android.util.Log;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.tachibana.downloader.control.ControlApi;
import com.tachibana.downloader.core.model.data.StatusCode;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Locale;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class ControlHttpServer {
    private static final int BACKLOG = 8;
    private static final String LOOPBACK = "127.0.0.1";
    private static final int MAX_BODY_SIZE = 65536;
    private static final int MAX_HEADERS = 100;
    private static final int MAX_LINE_SIZE = 8192;
    private static final int SOCKET_TIMEOUT = 15000;
    private static final String TAG = "ControlHttpServer";
    private Thread acceptThread;
    private final ControlApi api;
    private int port = -1;
    private volatile boolean running;
    private ServerSocket serverSocket;
    private final String token;

    public ControlHttpServer(String token, ControlApi api) {
        this.token = token;
        this.api = api;
    }

    public synchronized boolean isRunning() {
        return this.running;
    }

    public synchronized int getPort() {
        return this.port;
    }

    public synchronized void start(int newPort) throws IOException {
        stop();
        ServerSocket serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new InetSocketAddress(InetAddress.getByName(LOOPBACK), newPort), 8);
        this.serverSocket = serverSocket;
        this.port = newPort;
        this.running = true;
        Thread thread = new Thread(new Runnable() { // from class: com.tachibana.downloader.control.ControlHttpServer$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                ControlHttpServer.this.acceptLoop();
            }
        }, "control-http-accept");
        this.acceptThread = thread;
        thread.setDaemon(true);
        this.acceptThread.start();
        Log.i(TAG, "Control server started on 127.0.0.1:" + newPort);
    }

    public synchronized void stop() {
        this.running = false;
        ServerSocket serverSocket = this.serverSocket;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException unused) {
            }
            this.serverSocket = null;
        }
        Thread thread = this.acceptThread;
        this.acceptThread = null;
        if (thread != null) {
            try {
                thread.join(2000L);
            } catch (InterruptedException unused2) {
                Thread.currentThread().interrupt();
            }
        }
        this.port = -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void acceptLoop() {
        while (this.running) {
            try {
                final Socket accept = this.serverSocket.accept();
                Thread thread = new Thread(new Runnable() { // from class: com.tachibana.downloader.control.ControlHttpServer$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        ControlHttpServer.this.lambda$acceptLoop$0(accept);
                    }
                }, "control-http-conn");
                thread.setDaemon(true);
                thread.start();
            } catch (IOException e) {
                if (this.running) {
                    Log.w(TAG, "Accept error: " + Log.getStackTraceString(e));
                    return;
                }
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:74:? A[RETURN, SYNTHETIC] */
    /* renamed from: handleConnection, reason: merged with bridge method [inline-methods] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void lambda$acceptLoop$0(Socket socket) {
        try {
            try {
                socket.setSoTimeout(SOCKET_TIMEOUT);
                InputStream inputStream = socket.getInputStream();
                OutputStream outputStream = socket.getOutputStream();
                String readLine = readLine(inputStream);
                if (readLine == null || readLine.isEmpty()) {
                    return;
                }
                String[] split = readLine.split(" ");
                if (split.length < 2) {
                    writeResponse(outputStream, StatusCode.STATUS_BAD_REQUEST, errorBody("bad request"));
                    return;
                }
                String upperCase = split[0].toUpperCase(Locale.ROOT);
                String str = split[1];
                int indexOf = str.indexOf(63);
                if (indexOf >= 0) {
                    str = str.substring(0, indexOf);
                }
                HashMap hashMap = new HashMap();
                int i = 0;
                while (true) {
                    String readLine2 = readLine(inputStream);
                    if (readLine2 == null || readLine2.isEmpty()) {
                        break;
                    }
                    i = i + 1;
                    if (i > MAX_HEADERS) {
                        break;
                    }
                    int indexOf2 = readLine2.indexOf(58);
                    if (indexOf2 > 0) {
                        hashMap.put(readLine2.substring(0, indexOf2).trim().toLowerCase(Locale.ROOT), readLine2.substring(indexOf2 + 1).trim());
                    }
                }
                if (!checkAuth((String) hashMap.get("authorization"))) {
                    writeResponse(outputStream, 401, errorBody("unauthorized"));
                    return;
                }
                String str2 = (String) hashMap.get("content-length");
                int parseInt = 0;
                if (str2 != null) {
                    try {
                        parseInt = Integer.parseInt(str2);
                    } catch (NumberFormatException unused) {
                    }
                }
                if (parseInt < 0 || parseInt > MAX_BODY_SIZE) {
                    writeResponse(outputStream, 413, errorBody("request body too large"));
                    return;
                }
                byte[] bArr = new byte[parseInt];
                int i2 = 0;
                while (i2 < parseInt) {
                    int read = inputStream.read(bArr, i2, parseInt - i2);
                    if (read < 0) {
                        break;
                    }
                    i2 += read;
                }
                JSONObject jSONObject = new JSONObject();
                if (i2 > 0) {
                    String trim = new String(bArr, 0, i2, StandardCharsets.UTF_8).trim();
                    if (!trim.isEmpty()) {
                        try {
                            jSONObject = new JSONObject(trim);
                        } catch (Exception unused2) {
                            writeResponse(outputStream, StatusCode.STATUS_BAD_REQUEST, errorBody("invalid json body"));
                            return;
                        }
                    }
                }
                ControlApi.Response handle = this.api.handle(upperCase, str, jSONObject);
                writeResponse(outputStream, handle.code, handle.body);
            } finally {
                if (socket != null) {
                    socket.close();
                }
            }
        } catch (Throwable th) {
            Log.w(TAG, "Connection error: " + Log.getStackTraceString(th));
        }
    }

    private boolean checkAuth(String header) {
        if (header != null && header.length() > 7 && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return MessageDigest.isEqual(this.token.getBytes(StandardCharsets.UTF_8), header.substring(7).trim().getBytes(StandardCharsets.UTF_8));
        }
        return false;
    }

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        while (true) {
            int read = in.read();
            if (read == -1) {
                if (byteArrayOutputStream.size() == 0) {
                    return null;
                }
                return byteArrayOutputStream.toString("UTF-8");
            }
            if (read == 10 || byteArrayOutputStream.size() >= MAX_LINE_SIZE) {
                return byteArrayOutputStream.toString("UTF-8");
            }
            if (read != 13) {
                byteArrayOutputStream.write(read);
            }
        }
    }

    private static void writeResponse(OutputStream out, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        out.write(("HTTP/1.1 " + code + ' ' + reason(code) + "\r\nContent-Type: application/json; charset=utf-8\r\nContent-Length: " + bytes.length + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(bytes);
        out.flush();
    }

    private static String reason(int code) {
        if (code == 200) {
            return "OK";
        }
        if (code == 201) {
            return "Created";
        }
        if (code == 403) {
            return "Forbidden";
        }
        if (code == 409) {
            return "Conflict";
        }
        if (code == 422) {
            return "Unprocessable Entity";
        }
        if (code == 413) {
            return "Payload Too Large";
        }
        if (code == 400) {
            return "Bad Request";
        }
        if (code == 401) {
            return "Unauthorized";
        }
        if (code == 404) {
            return "Not Found";
        }
        if (code == 405) {
            return "Method Not Allowed";
        }
        return "Internal Server Error";
    }

    private static String errorBody(String message) {
        return "{\"ok\":false,\"error\":\"" + message + "\"}";
    }
}
