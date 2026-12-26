package com.tachibana.downloader.core.model.data.entity;

import java.util.UUID;

/* loaded from: classes3.dex */
public class Header {
    public long id;
    public UUID infoId;
    public String name;
    public String value;

    public Header(UUID infoId, String name, String value) {
        this.infoId = infoId;
        this.name = name;
        this.value = value;
    }
}
