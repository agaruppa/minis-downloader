package com.tachibana.downloader.core.system;

import java.io.Closeable;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;

/* loaded from: classes3.dex */
public interface FileDescriptorWrapper extends Closeable {
    FileDescriptor open(String mode) throws FileNotFoundException;
}
