package com.tachibana.downloader.ui.browser.bookmarks;

import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;

/* loaded from: classes3.dex */
public class BrowserBookmarkItem extends BrowserBookmark implements Comparable<BrowserBookmarkItem> {
    public BrowserBookmarkItem(BrowserBookmark bookmark) {
        super(bookmark.url, bookmark.name, bookmark.dateAdded);
    }

    @Override // java.lang.Comparable
    public int compareTo(BrowserBookmarkItem o) {
        return Long.compare(o.dateAdded, this.dateAdded);
    }

    public boolean equalsContent(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BrowserBookmark browserBookmark = (BrowserBookmark) o;
        if (this.dateAdded == browserBookmark.dateAdded && this.url.equals(browserBookmark.url)) {
            return this.name.equals(browserBookmark.name);
        }
        return false;
    }
}
