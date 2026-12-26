package org.apache.commons.compress.compressors.pack200;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import org.apache.commons.compress.java.util.jar.Pack200;

/* loaded from: classes3.dex */
public class Pack200Utils {
    public static void normalize(File file) throws IOException {
        normalize(file, file, null);
    }

    public static void normalize(File file, File file2) throws IOException {
        normalize(file, file2, null);
    }

    public static void normalize(File file, File file2, Map<String, String> map) throws IOException {
        Path createTempFile;
        OutputStream newOutputStream;
        Path path;
        OutputStream newOutputStream2;
        File file3;
        if (map == null) {
            map = new HashMap<>();
        }
        map.put(Pack200.Packer.SEGMENT_LIMIT, "-1");
        createTempFile = Files.createTempFile("commons-compress", "pack200normalize", new FileAttribute[0]);
        try {
            newOutputStream = Files.newOutputStream(createTempFile, new OpenOption[0]);
            try {
                JarFile jarFile = new JarFile(file);
                try {
                    Pack200.Packer newPacker = Pack200.newPacker();
                    newPacker.properties().putAll(map);
                    newPacker.pack(jarFile, newOutputStream);
                    jarFile.close();
                    if (newOutputStream != null) {
                        newOutputStream.close();
                    }
                    Pack200.Unpacker newUnpacker = Pack200.newUnpacker();
                    path = file2.toPath();
                    newOutputStream2 = Files.newOutputStream(path, new OpenOption[0]);
                    JarOutputStream jarOutputStream = new JarOutputStream(newOutputStream2);
                    try {
                        file3 = createTempFile.toFile();
                        newUnpacker.unpack(file3, jarOutputStream);
                        jarOutputStream.close();
                    } finally {
                    }
                } finally {
                }
            } finally {
            }
        } finally {
            Files.delete(createTempFile);
        }
    }

    public static void normalize(File file, Map<String, String> map) throws IOException {
        normalize(file, file, map);
    }

    private Pack200Utils() {
    }
}
