package com.tachibana.downloader.core.model;

import java.util.ArrayDeque;
import java.util.NoSuchElementException;
import java.util.UUID;

/* loaded from: classes3.dex */
class DownloadQueue {
    private static final String TAG = "DownloadQueue";
    private final ArrayDeque<UUID> queue = new ArrayDeque<>();

    DownloadQueue() {
    }

    public void push(UUID downloadId) {
        if (this.queue.contains(downloadId)) {
            return;
        }
        this.queue.push(downloadId);
    }

    public UUID pop() {
        UUID uuid = null;
        while (uuid == null) {
            try {
                uuid = this.queue.pop();
            } catch (NoSuchElementException unused) {
                return null;
            }
        }
        return uuid;
    }
}
