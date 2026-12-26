package com.tachibana.downloader.ui.main.drawer;

import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class DrawerGroup {
    public static final long DEFAULT_SELECTED_ID = 0;
    private final boolean defaultExpandState;
    public long id;
    public String name;
    public List<DrawerGroupItem> items = new ArrayList();
    private long selectedItemId = 0;

    public DrawerGroup(long id, String name, boolean defaultExpandState) {
        this.id = id;
        this.name = name;
        this.defaultExpandState = defaultExpandState;
    }

    public void selectItem(long itemId) {
        this.selectedItemId = itemId;
    }

    public boolean isItemSelected(long itemId) {
        return itemId == this.selectedItemId;
    }

    public long getSelectedItemId() {
        return this.selectedItemId;
    }

    public boolean getDefaultExpandState() {
        return this.defaultExpandState;
    }
}
