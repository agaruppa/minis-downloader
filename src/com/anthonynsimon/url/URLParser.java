package com.anthonynsimon.url;

import com.anthonynsimon.url.exceptions.MalformedURLException;

/* loaded from: classes.dex */
interface URLParser {
    URL parse(String str) throws MalformedURLException;
}
