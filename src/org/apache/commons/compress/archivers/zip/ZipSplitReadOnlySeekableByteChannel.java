package org.apache.commons.compress.archivers.zip;

import com.google.common.io.MoreFiles$$ExternalSyntheticApiModelOutline0;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.FileSystem;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import kotlin.UByte$$ExternalSyntheticBackport0;
import org.acra.util.BundleKt$$ExternalSyntheticApiModelOutline0;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.compressors.CompressorStreamFactory;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.compress.utils.MultiReadOnlySeekableByteChannel;

/* loaded from: classes3.dex */
public class ZipSplitReadOnlySeekableByteChannel extends MultiReadOnlySeekableByteChannel {
    private static final Path[] EMPTY_PATH_ARRAY = new Path[0];
    private static final int ZIP_SPLIT_SIGNATURE_LENGTH = 4;
    private final ByteBuffer zipSplitSignatureByteBuffer;

    private static class ZipSplitSegmentComparator implements Comparator<Path>, Serializable {
        private static final long serialVersionUID = 20200123;

        private ZipSplitSegmentComparator() {
        }

        @Override // java.util.Comparator
        public /* bridge */ /* synthetic */ int compare(Path path, Path path2) {
            return compare2(MoreFiles$$ExternalSyntheticApiModelOutline0.m369m((Object) path), MoreFiles$$ExternalSyntheticApiModelOutline0.m369m((Object) path2));
        }

        /* renamed from: compare, reason: avoid collision after fix types in other method */
        public int compare2(Path path, Path path2) {
            String extension = FileNameUtils.getExtension(path);
            String extension2 = FileNameUtils.getExtension(path2);
            if (!extension.startsWith(CompressorStreamFactory.Z)) {
                return -1;
            }
            if (extension2.startsWith(CompressorStreamFactory.Z)) {
                return Integer.valueOf(Integer.parseInt(extension.substring(1))).compareTo(Integer.valueOf(Integer.parseInt(extension2.substring(1))));
            }
            return 1;
        }
    }

    public static SeekableByteChannel buildFromLastSplitSegment(File file) throws IOException {
        Path path;
        path = file.toPath();
        return buildFromLastSplitSegment(path);
    }

    public static SeekableByteChannel buildFromLastSplitSegment(Path path) throws IOException {
        Path parent;
        FileSystem fileSystem;
        Path path2;
        Stream walk;
        Stream filter;
        Stream filter2;
        Stream sorted;
        Collector collection;
        Object collect;
        if (!FileNameUtils.getExtension(path).equalsIgnoreCase(ArchiveStreamFactory.ZIP)) {
            throw new IllegalArgumentException("The extension of last ZIP split segment should be .zip");
        }
        parent = path.getParent();
        if (UByte$$ExternalSyntheticBackport0.m$1(parent)) {
            path2 = path.getParent();
        } else {
            fileSystem = path.getFileSystem();
            path2 = fileSystem.getPath(".", new String[0]);
        }
        final Pattern compile = Pattern.compile(Pattern.quote(FileNameUtils.getBaseName(path)) + ".[zZ][0-9]+");
        walk = Files.walk(path2, 1, new FileVisitOption[0]);
        try {
            filter = walk.filter(new Predicate() { // from class: org.apache.commons.compress.archivers.zip.ZipSplitReadOnlySeekableByteChannel$$ExternalSyntheticLambda6
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return ZipSplitReadOnlySeekableByteChannel.lambda$buildFromLastSplitSegment$0((Path) obj);
                }
            });
            filter2 = filter.filter(new Predicate() { // from class: org.apache.commons.compress.archivers.zip.ZipSplitReadOnlySeekableByteChannel$$ExternalSyntheticLambda7
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return ZipSplitReadOnlySeekableByteChannel.lambda$buildFromLastSplitSegment$1(compile, (Path) obj);
                }
            });
            sorted = filter2.sorted(new ZipSplitSegmentComparator());
            collection = Collectors.toCollection(new ZipSplitReadOnlySeekableByteChannel$$ExternalSyntheticLambda5());
            collect = sorted.collect(collection);
            ArrayList arrayList = (ArrayList) collect;
            if (walk != null) {
                walk.close();
            }
            return forPaths(path, arrayList);
        } finally {
        }
    }

    static /* synthetic */ boolean lambda$buildFromLastSplitSegment$0(Path path) {
        boolean isRegularFile;
        isRegularFile = Files.isRegularFile(path, new LinkOption[0]);
        return isRegularFile;
    }

    static /* synthetic */ boolean lambda$buildFromLastSplitSegment$1(Pattern pattern, Path path) {
        Path fileName;
        String path2;
        fileName = path.getFileName();
        path2 = fileName.toString();
        return pattern.matcher(path2).matches();
    }

    public static SeekableByteChannel forFiles(File... fileArr) throws IOException {
        Path path;
        ArrayList arrayList = new ArrayList();
        for (File file : (File[]) Objects.requireNonNull(fileArr, "files must not be null")) {
            path = file.toPath();
            arrayList.add(path);
        }
        return forPaths((Path[]) arrayList.toArray(EMPTY_PATH_ARRAY));
    }

    public static SeekableByteChannel forFiles(File file, Iterable<File> iterable) throws IOException {
        Path path;
        Objects.requireNonNull(iterable, "files");
        Objects.requireNonNull(file, "lastSegmentFile");
        final ArrayList arrayList = new ArrayList();
        iterable.forEach(new Consumer() { // from class: org.apache.commons.compress.archivers.zip.ZipSplitReadOnlySeekableByteChannel$$ExternalSyntheticLambda4
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ZipSplitReadOnlySeekableByteChannel.lambda$forFiles$2(arrayList, (File) obj);
            }
        });
        path = file.toPath();
        return forPaths(path, arrayList);
    }

    static /* synthetic */ void lambda$forFiles$2(List list, File file) {
        Path path;
        path = file.toPath();
        list.add(path);
    }

    public static SeekableByteChannel forOrderedSeekableByteChannels(SeekableByteChannel... seekableByteChannelArr) throws IOException {
        if (((SeekableByteChannel[]) Objects.requireNonNull(seekableByteChannelArr, "channels must not be null")).length == 1) {
            return seekableByteChannelArr[0];
        }
        return new ZipSplitReadOnlySeekableByteChannel(Arrays.asList(seekableByteChannelArr));
    }

    public static SeekableByteChannel forOrderedSeekableByteChannels(SeekableByteChannel seekableByteChannel, Iterable<SeekableByteChannel> iterable) throws IOException {
        Objects.requireNonNull(iterable, "channels");
        Objects.requireNonNull(seekableByteChannel, "lastSegmentChannel");
        final ArrayList arrayList = new ArrayList();
        iterable.forEach(new Consumer() { // from class: org.apache.commons.compress.archivers.zip.ZipSplitReadOnlySeekableByteChannel$$ExternalSyntheticLambda8
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                arrayList.add((SeekableByteChannel) obj);
            }
        });
        arrayList.add(seekableByteChannel);
        return forOrderedSeekableByteChannels((SeekableByteChannel[]) arrayList.toArray(new SeekableByteChannel[0]));
    }

    public static SeekableByteChannel forPaths(Path... pathArr) throws IOException {
        StandardOpenOption standardOpenOption;
        SeekableByteChannel newByteChannel;
        ArrayList arrayList = new ArrayList();
        for (Path path : (Path[]) Objects.requireNonNull(pathArr, "paths must not be null")) {
            standardOpenOption = StandardOpenOption.READ;
            newByteChannel = Files.newByteChannel(path, standardOpenOption);
            arrayList.add(newByteChannel);
        }
        if (arrayList.size() == 1) {
            return BundleKt$$ExternalSyntheticApiModelOutline0.m(arrayList.get(0));
        }
        return new ZipSplitReadOnlySeekableByteChannel(arrayList);
    }

    public static SeekableByteChannel forPaths(Path path, Iterable<Path> iterable) throws IOException {
        Objects.requireNonNull(iterable, "paths");
        Objects.requireNonNull(path, "lastSegmentPath");
        final ArrayList arrayList = new ArrayList();
        iterable.forEach(new Consumer() { // from class: org.apache.commons.compress.archivers.zip.ZipSplitReadOnlySeekableByteChannel$$ExternalSyntheticLambda3
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                arrayList.add((Path) obj);
            }
        });
        arrayList.add(path);
        return forPaths((Path[]) arrayList.toArray(EMPTY_PATH_ARRAY));
    }

    public ZipSplitReadOnlySeekableByteChannel(List<SeekableByteChannel> list) throws IOException {
        super(list);
        this.zipSplitSignatureByteBuffer = ByteBuffer.allocate(4);
        assertSplitSignature(list);
    }

    private void assertSplitSignature(List<SeekableByteChannel> list) throws IOException {
        SeekableByteChannel m = BundleKt$$ExternalSyntheticApiModelOutline0.m((Object) list.get(0));
        m.position(0L);
        this.zipSplitSignatureByteBuffer.rewind();
        m.read(this.zipSplitSignatureByteBuffer);
        if (!new ZipLong(this.zipSplitSignatureByteBuffer.array()).equals(ZipLong.DD_SIG)) {
            m.position(0L);
            throw new IOException("The first ZIP split segment does not begin with split ZIP file signature");
        }
        m.position(0L);
    }
}
