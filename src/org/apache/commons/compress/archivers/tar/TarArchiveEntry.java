package org.apache.commons.compress.archivers.tar;

import com.google.common.io.MoreFiles$$ExternalSyntheticApiModelOutline0;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.DosFileAttributes;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.GroupPrincipal;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.UserPrincipal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import kotlin.io.path.PathTreeWalk$$ExternalSyntheticApiModelOutline0;
import org.acra.util.BundleKt$$ExternalSyntheticApiModelOutline0;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.EntryStreamOffsets;
import org.apache.commons.compress.archivers.zip.ZipEncoding;
import org.apache.commons.compress.utils.ArchiveUtils;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.compress.utils.TimeUtils;

/* loaded from: classes3.dex */
public class TarArchiveEntry implements ArchiveEntry, TarConstants, EntryStreamOffsets {
    public static final int DEFAULT_DIR_MODE = 16877;
    public static final int DEFAULT_FILE_MODE = 33188;
    private static final TarArchiveEntry[] EMPTY_TAR_ARCHIVE_ENTRY_ARRAY = new TarArchiveEntry[0];
    public static final int MAX_NAMELEN = 31;

    @Deprecated
    public static final int MILLIS_PER_SECOND = 1000;
    public static final long UNKNOWN = -1;
    private FileTime aTime;
    private FileTime birthTime;
    private FileTime cTime;
    private boolean checkSumOK;
    private long dataOffset;
    private int devMajor;
    private int devMinor;
    private final Map<String, String> extraPaxHeaders;
    private final Path file;
    private long groupId;
    private String groupName;
    private boolean isExtended;
    private byte linkFlag;
    private String linkName;
    private final LinkOption[] linkOptions;
    private FileTime mTime;
    private String magic;
    private int mode;
    private String name;
    private boolean paxGNU1XSparse;
    private boolean paxGNUSparse;
    private final boolean preserveAbsolutePath;
    private long realSize;
    private long size;
    private List<TarArchiveStructSparse> sparseHeaders;
    private boolean starSparse;
    private long userId;
    private String userName;
    private String version;

    @Override // org.apache.commons.compress.archivers.EntryStreamOffsets
    public boolean isStreamContiguous() {
        return true;
    }

    private static FileTime fileTimeFromOptionalSeconds(long j) {
        if (j <= 0) {
            return null;
        }
        return TimeUtils.unixTimeToFileTime(j);
    }

    private static String normalizeFileName(String str, boolean z) {
        String property;
        int indexOf;
        if (!z && (property = System.getProperty("os.name")) != null) {
            String lowerCase = property.toLowerCase(Locale.ROOT);
            if (lowerCase.startsWith("windows")) {
                if (str.length() > 2) {
                    char charAt = str.charAt(0);
                    if (str.charAt(1) == ':' && ((charAt >= 'a' && charAt <= 'z') || (charAt >= 'A' && charAt <= 'Z'))) {
                        str = str.substring(2);
                    }
                }
            } else if (lowerCase.contains("netware") && (indexOf = str.indexOf(58)) != -1) {
                str = str.substring(indexOf + 1);
            }
        }
        String replace = str.replace(File.separatorChar, '/');
        while (!z && replace.startsWith("/")) {
            replace = replace.substring(1);
        }
        return replace;
    }

    private static Instant parseInstantFromDecimalSeconds(String str) {
        Instant ofEpochSecond;
        BigDecimal bigDecimal = new BigDecimal(str);
        ofEpochSecond = Instant.ofEpochSecond(bigDecimal.longValue(), bigDecimal.remainder(BigDecimal.ONE).movePointRight(9).longValue());
        return ofEpochSecond;
    }

    private TarArchiveEntry(boolean z) {
        this.name = "";
        this.linkName = "";
        this.magic = "ustar\u0000";
        this.version = TarConstants.VERSION_POSIX;
        this.groupName = "";
        this.extraPaxHeaders = new HashMap();
        this.dataOffset = -1L;
        String property = System.getProperty("user.name", "");
        this.userName = property.length() > 31 ? property.substring(0, 31) : property;
        this.file = null;
        this.linkOptions = IOUtils.EMPTY_LINK_OPTIONS;
        this.preserveAbsolutePath = z;
    }

    public TarArchiveEntry(byte[] bArr) {
        this(false);
        parseTarHeader(bArr);
    }

    public TarArchiveEntry(byte[] bArr, ZipEncoding zipEncoding) throws IOException {
        this(bArr, zipEncoding, false);
    }

    public TarArchiveEntry(byte[] bArr, ZipEncoding zipEncoding, boolean z) throws IOException {
        this((Map<String, String>) Collections.EMPTY_MAP, bArr, zipEncoding, z);
    }

    public TarArchiveEntry(byte[] bArr, ZipEncoding zipEncoding, boolean z, long j) throws IOException {
        this(bArr, zipEncoding, z);
        setDataOffset(j);
    }

    public TarArchiveEntry(File file) {
        this(file, file.getPath());
    }

    public TarArchiveEntry(File file, String str) {
        Path path;
        FileTime fromMillis;
        this.name = "";
        this.linkName = "";
        this.magic = "ustar\u0000";
        this.version = TarConstants.VERSION_POSIX;
        this.groupName = "";
        this.extraPaxHeaders = new HashMap();
        this.dataOffset = -1L;
        String normalizeFileName = normalizeFileName(str, false);
        path = file.toPath();
        this.file = path;
        this.linkOptions = IOUtils.EMPTY_LINK_OPTIONS;
        try {
            readFileMode(path, normalizeFileName, new LinkOption[0]);
        } catch (IOException unused) {
            if (!file.isDirectory()) {
                this.size = file.length();
            }
        }
        this.userName = "";
        try {
            readOsSpecificProperties(this.file, new LinkOption[0]);
        } catch (IOException unused2) {
            fromMillis = FileTime.fromMillis(file.lastModified());
            this.mTime = fromMillis;
        }
        this.preserveAbsolutePath = false;
    }

    public TarArchiveEntry(Map<String, String> map, byte[] bArr, ZipEncoding zipEncoding, boolean z) throws IOException {
        this(false);
        parseTarHeader(map, bArr, zipEncoding, false, z);
    }

    public TarArchiveEntry(Map<String, String> map, byte[] bArr, ZipEncoding zipEncoding, boolean z, long j) throws IOException {
        this(map, bArr, zipEncoding, z);
        setDataOffset(j);
    }

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public TarArchiveEntry(Path path) throws IOException {
        this(path, r0, new LinkOption[0]);
        String path2;
        path2 = path.toString();
    }

    public TarArchiveEntry(Path path, String str, LinkOption... linkOptionArr) throws IOException {
        this.name = "";
        this.linkName = "";
        this.magic = "ustar\u0000";
        this.version = TarConstants.VERSION_POSIX;
        this.groupName = "";
        this.extraPaxHeaders = new HashMap();
        this.dataOffset = -1L;
        String normalizeFileName = normalizeFileName(str, false);
        this.file = path;
        this.linkOptions = linkOptionArr == null ? IOUtils.EMPTY_LINK_OPTIONS : linkOptionArr;
        readFileMode(path, normalizeFileName, linkOptionArr);
        this.userName = "";
        readOsSpecificProperties(path, new LinkOption[0]);
        this.preserveAbsolutePath = false;
    }

    public TarArchiveEntry(String str) {
        this(str, false);
    }

    public TarArchiveEntry(String str, boolean z) {
        this(z);
        Instant now;
        FileTime from;
        String normalizeFileName = normalizeFileName(str, z);
        boolean endsWith = normalizeFileName.endsWith("/");
        this.name = normalizeFileName;
        this.mode = endsWith ? DEFAULT_DIR_MODE : DEFAULT_FILE_MODE;
        this.linkFlag = endsWith ? TarConstants.LF_DIR : TarConstants.LF_NORMAL;
        now = Instant.now();
        from = FileTime.from(now);
        this.mTime = from;
        this.userName = "";
    }

    public TarArchiveEntry(String str, byte b) {
        this(str, b, false);
    }

    public TarArchiveEntry(String str, byte b, boolean z) {
        this(str, z);
        this.linkFlag = b;
        if (b == 76) {
            this.magic = TarConstants.MAGIC_GNU;
            this.version = TarConstants.VERSION_GNU_SPACE;
        }
    }

    public void addPaxHeader(String str, String str2) {
        try {
            processPaxHeader(str, str2);
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid input", e);
        }
    }

    public void clearExtraPaxHeaders() {
        this.extraPaxHeaders.clear();
    }

    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return equals((TarArchiveEntry) obj);
    }

    public boolean equals(TarArchiveEntry tarArchiveEntry) {
        return tarArchiveEntry != null && getName().equals(tarArchiveEntry.getName());
    }

    private int evaluateType(Map<String, String> map, byte[] bArr) {
        if (ArchiveUtils.matchAsciiBuffer(TarConstants.MAGIC_GNU, bArr, 257, 6)) {
            return 2;
        }
        if (ArchiveUtils.matchAsciiBuffer("ustar\u0000", bArr, 257, 6)) {
            return isXstar(map, bArr) ? 4 : 3;
        }
        return 0;
    }

    private int fill(byte b, int i, byte[] bArr, int i2) {
        for (int i3 = 0; i3 < i2; i3++) {
            bArr[i + i3] = b;
        }
        return i + i2;
    }

    private int fill(int i, int i2, byte[] bArr, int i3) {
        return fill((byte) i, i2, bArr, i3);
    }

    void fillGNUSparse0xData(Map<String, String> map) {
        this.paxGNUSparse = true;
        this.realSize = Integer.parseInt(map.get("GNU.sparse.size"));
        if (map.containsKey("GNU.sparse.name")) {
            this.name = map.get("GNU.sparse.name");
        }
    }

    void fillGNUSparse1xData(Map<String, String> map) throws IOException {
        this.paxGNUSparse = true;
        this.paxGNU1XSparse = true;
        if (map.containsKey("GNU.sparse.name")) {
            this.name = map.get("GNU.sparse.name");
        }
        if (map.containsKey("GNU.sparse.realsize")) {
            try {
                this.realSize = Integer.parseInt(map.get("GNU.sparse.realsize"));
            } catch (NumberFormatException unused) {
                throw new IOException("Corrupted TAR archive. GNU.sparse.realsize header for " + this.name + " contains non-numeric value");
            }
        }
    }

    void fillStarSparseData(Map<String, String> map) throws IOException {
        this.starSparse = true;
        if (map.containsKey("SCHILY.realsize")) {
            try {
                this.realSize = Long.parseLong(map.get("SCHILY.realsize"));
            } catch (NumberFormatException unused) {
                throw new IOException("Corrupted TAR archive. SCHILY.realsize header for " + this.name + " contains non-numeric value");
            }
        }
    }

    public FileTime getCreationTime() {
        return this.birthTime;
    }

    @Override // org.apache.commons.compress.archivers.EntryStreamOffsets
    public long getDataOffset() {
        return this.dataOffset;
    }

    public int getDevMajor() {
        return this.devMajor;
    }

    public int getDevMinor() {
        return this.devMinor;
    }

    public TarArchiveEntry[] getDirectoryEntries() {
        DirectoryStream newDirectoryStream;
        Iterator it;
        if (this.file == null || !isDirectory()) {
            return EMPTY_TAR_ARCHIVE_ENTRY_ARRAY;
        }
        ArrayList arrayList = new ArrayList();
        try {
            newDirectoryStream = Files.newDirectoryStream(this.file);
            try {
                it = newDirectoryStream.iterator();
                while (it.hasNext()) {
                    arrayList.add(new TarArchiveEntry(MoreFiles$$ExternalSyntheticApiModelOutline0.m369m(it.next())));
                }
                if (newDirectoryStream != null) {
                    newDirectoryStream.close();
                }
                return (TarArchiveEntry[]) arrayList.toArray(EMPTY_TAR_ARCHIVE_ENTRY_ARRAY);
            } finally {
            }
        } catch (IOException unused) {
            return EMPTY_TAR_ARCHIVE_ENTRY_ARRAY;
        }
    }

    public String getExtraPaxHeader(String str) {
        return this.extraPaxHeaders.get(str);
    }

    public Map<String, String> getExtraPaxHeaders() {
        return Collections.unmodifiableMap(this.extraPaxHeaders);
    }

    public File getFile() {
        File file;
        Path path = this.file;
        if (path == null) {
            return null;
        }
        file = path.toFile();
        return file;
    }

    @Deprecated
    public int getGroupId() {
        return (int) this.groupId;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public FileTime getLastAccessTime() {
        return this.aTime;
    }

    @Override // org.apache.commons.compress.archivers.ArchiveEntry
    public Date getLastModifiedDate() {
        return getModTime();
    }

    public FileTime getLastModifiedTime() {
        return this.mTime;
    }

    public byte getLinkFlag() {
        return this.linkFlag;
    }

    public String getLinkName() {
        return this.linkName;
    }

    public long getLongGroupId() {
        return this.groupId;
    }

    public long getLongUserId() {
        return this.userId;
    }

    public int getMode() {
        return this.mode;
    }

    public Date getModTime() {
        return TimeUtils.toDate(this.mTime);
    }

    @Override // org.apache.commons.compress.archivers.ArchiveEntry
    public String getName() {
        return this.name;
    }

    public List<TarArchiveStructSparse> getOrderedSparseHeaders() throws IOException {
        Stream stream;
        Stream filter;
        Comparator comparingLong;
        Stream sorted;
        Collector list;
        Object collect;
        List<TarArchiveStructSparse> list2 = this.sparseHeaders;
        if (list2 == null || list2.isEmpty()) {
            return Collections.EMPTY_LIST;
        }
        stream = this.sparseHeaders.stream();
        filter = stream.filter(new Predicate() { // from class: org.apache.commons.compress.archivers.tar.TarArchiveEntry$$ExternalSyntheticLambda21
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return TarArchiveEntry.lambda$getOrderedSparseHeaders$0((TarArchiveStructSparse) obj);
            }
        });
        comparingLong = Comparator.comparingLong(new ToLongFunction() { // from class: org.apache.commons.compress.archivers.tar.TarArchiveEntry$$ExternalSyntheticLambda22
            @Override // java.util.function.ToLongFunction
            public final long applyAsLong(Object obj) {
                return ((TarArchiveStructSparse) obj).getOffset();
            }
        });
        sorted = filter.sorted(comparingLong);
        list = Collectors.toList();
        collect = sorted.collect(list);
        List<TarArchiveStructSparse> list3 = (List) collect;
        int size = list3.size();
        int i = 0;
        while (i < size) {
            TarArchiveStructSparse tarArchiveStructSparse = list3.get(i);
            i++;
            if (i < size && tarArchiveStructSparse.getOffset() + tarArchiveStructSparse.getNumbytes() > list3.get(i).getOffset()) {
                throw new IOException("Corrupted TAR archive. Sparse blocks for " + getName() + " overlap each other.");
            }
            if (tarArchiveStructSparse.getOffset() + tarArchiveStructSparse.getNumbytes() < 0) {
                throw new IOException("Unreadable TAR archive. Offset and numbytes for sparse block in " + getName() + " too large.");
            }
        }
        if (!list3.isEmpty()) {
            TarArchiveStructSparse tarArchiveStructSparse2 = list3.get(size - 1);
            if (tarArchiveStructSparse2.getOffset() + tarArchiveStructSparse2.getNumbytes() > getRealSize()) {
                throw new IOException("Corrupted TAR archive. Sparse block extends beyond real size of the entry");
            }
        }
        return list3;
    }

    static /* synthetic */ boolean lambda$getOrderedSparseHeaders$0(TarArchiveStructSparse tarArchiveStructSparse) {
        return tarArchiveStructSparse.getOffset() > 0 || tarArchiveStructSparse.getNumbytes() > 0;
    }

    public Path getPath() {
        return this.file;
    }

    public long getRealSize() {
        if (!isSparse()) {
            return getSize();
        }
        return this.realSize;
    }

    @Override // org.apache.commons.compress.archivers.ArchiveEntry
    public long getSize() {
        return this.size;
    }

    public List<TarArchiveStructSparse> getSparseHeaders() {
        return this.sparseHeaders;
    }

    public FileTime getStatusChangeTime() {
        return this.cTime;
    }

    @Deprecated
    public int getUserId() {
        return (int) this.userId;
    }

    public String getUserName() {
        return this.userName;
    }

    public int hashCode() {
        return getName().hashCode();
    }

    public boolean isBlockDevice() {
        return this.linkFlag == 52;
    }

    public boolean isCharacterDevice() {
        return this.linkFlag == 51;
    }

    public boolean isCheckSumOK() {
        return this.checkSumOK;
    }

    public boolean isDescendent(TarArchiveEntry tarArchiveEntry) {
        return tarArchiveEntry.getName().startsWith(getName());
    }

    @Override // org.apache.commons.compress.archivers.ArchiveEntry
    public boolean isDirectory() {
        boolean isDirectory;
        Path path = this.file;
        if (path != null) {
            isDirectory = Files.isDirectory(path, this.linkOptions);
            return isDirectory;
        }
        if (this.linkFlag == 53) {
            return true;
        }
        return (isPaxHeader() || isGlobalPaxHeader() || !getName().endsWith("/")) ? false : true;
    }

    public boolean isExtended() {
        return this.isExtended;
    }

    public boolean isFIFO() {
        return this.linkFlag == 54;
    }

    public boolean isFile() {
        boolean isRegularFile;
        Path path = this.file;
        if (path != null) {
            isRegularFile = Files.isRegularFile(path, this.linkOptions);
            return isRegularFile;
        }
        byte b = this.linkFlag;
        if (b == 0 || b == 48) {
            return true;
        }
        return !getName().endsWith("/");
    }

    public boolean isGlobalPaxHeader() {
        return this.linkFlag == 103;
    }

    public boolean isGNULongLinkEntry() {
        return this.linkFlag == 75;
    }

    public boolean isGNULongNameEntry() {
        return this.linkFlag == 76;
    }

    public boolean isGNUSparse() {
        return isOldGNUSparse() || isPaxGNUSparse();
    }

    private boolean isInvalidPrefix(byte[] bArr) {
        byte b = bArr[475];
        if (b == 0) {
            return false;
        }
        if (bArr[156] != 77) {
            return true;
        }
        return (bArr[464] & 128) == 0 && b != 32;
    }

    private boolean isInvalidXtarTime(byte[] bArr, int i, int i2) {
        if ((bArr[i] & 128) == 0) {
            int i3 = i2 - 1;
            for (int i4 = 0; i4 < i3; i4++) {
                byte b = bArr[i + i4];
                if (b < 48 || b > 55) {
                    return true;
                }
            }
            byte b2 = bArr[i + i3];
            if (b2 != 32 && b2 != 0) {
                return true;
            }
        }
        return false;
    }

    public boolean isLink() {
        return this.linkFlag == 49;
    }

    public boolean isOldGNUSparse() {
        return this.linkFlag == 83;
    }

    public boolean isPaxGNU1XSparse() {
        return this.paxGNU1XSparse;
    }

    public boolean isPaxGNUSparse() {
        return this.paxGNUSparse;
    }

    public boolean isPaxHeader() {
        byte b = this.linkFlag;
        return b == 120 || b == 88;
    }

    public boolean isSparse() {
        return isGNUSparse() || isStarSparse();
    }

    public boolean isStarSparse() {
        return this.starSparse;
    }

    public boolean isSymbolicLink() {
        return this.linkFlag == 50;
    }

    private boolean isXstar(Map<String, String> map, byte[] bArr) {
        if (ArchiveUtils.matchAsciiBuffer(TarConstants.MAGIC_XSTAR, bArr, 508, 4)) {
            return true;
        }
        String str = map.get("SCHILY.archtype");
        return str != null ? "xustar".equals(str) || "exustar".equals(str) : (isInvalidPrefix(bArr) || isInvalidXtarTime(bArr, TarConstants.XSTAR_ATIME_OFFSET, 12) || isInvalidXtarTime(bArr, TarConstants.XSTAR_CTIME_OFFSET, 12)) ? false : true;
    }

    private long parseOctalOrBinary(byte[] bArr, int i, int i2, boolean z) {
        if (z) {
            try {
                return TarUtils.parseOctalOrBinary(bArr, i, i2);
            } catch (IllegalArgumentException unused) {
                return -1L;
            }
        }
        return TarUtils.parseOctalOrBinary(bArr, i, i2);
    }

    public void parseTarHeader(byte[] bArr) {
        try {
            try {
                parseTarHeader(bArr, TarUtils.DEFAULT_ENCODING);
            } catch (IOException unused) {
                parseTarHeader(bArr, TarUtils.DEFAULT_ENCODING, true, false);
            }
        } catch (IOException e) {
            throw MoreFiles$$ExternalSyntheticApiModelOutline0.m(e);
        }
    }

    public void parseTarHeader(byte[] bArr, ZipEncoding zipEncoding) throws IOException {
        parseTarHeader(bArr, zipEncoding, false, false);
    }

    private void parseTarHeader(byte[] bArr, ZipEncoding zipEncoding, boolean z, boolean z2) throws IOException {
        parseTarHeader(Collections.EMPTY_MAP, bArr, zipEncoding, z, z2);
    }

    private void parseTarHeader(Map<String, String> map, byte[] bArr, ZipEncoding zipEncoding, boolean z, boolean z2) throws IOException {
        try {
            parseTarHeaderUnwrapped(map, bArr, zipEncoding, z, z2);
        } catch (IllegalArgumentException e) {
            throw new IOException("Corrupted TAR archive.", e);
        }
    }

    private void parseTarHeaderUnwrapped(Map<String, String> map, byte[] bArr, ZipEncoding zipEncoding, boolean z, boolean z2) throws IOException {
        String parseName;
        String parseName2;
        String parseName3;
        String parseName4;
        String parseName5;
        String parseName6;
        if (z) {
            parseName = TarUtils.parseName(bArr, 0, 100);
        } else {
            parseName = TarUtils.parseName(bArr, 0, 100, zipEncoding);
        }
        this.name = parseName;
        this.mode = (int) parseOctalOrBinary(bArr, 100, 8, z2);
        this.userId = (int) parseOctalOrBinary(bArr, 108, 8, z2);
        this.groupId = (int) parseOctalOrBinary(bArr, 116, 8, z2);
        long parseOctalOrBinary = TarUtils.parseOctalOrBinary(bArr, 124, 12);
        this.size = parseOctalOrBinary;
        if (parseOctalOrBinary < 0) {
            throw new IOException("broken archive, entry with negative size");
        }
        this.mTime = TimeUtils.unixTimeToFileTime(parseOctalOrBinary(bArr, 136, 12, z2));
        this.checkSumOK = TarUtils.verifyCheckSum(bArr);
        this.linkFlag = bArr[156];
        if (z) {
            parseName2 = TarUtils.parseName(bArr, 157, 100);
        } else {
            parseName2 = TarUtils.parseName(bArr, 157, 100, zipEncoding);
        }
        this.linkName = parseName2;
        this.magic = TarUtils.parseName(bArr, 257, 6);
        this.version = TarUtils.parseName(bArr, TarConstants.VERSION_OFFSET, 2);
        if (z) {
            parseName3 = TarUtils.parseName(bArr, 265, 32);
        } else {
            parseName3 = TarUtils.parseName(bArr, 265, 32, zipEncoding);
        }
        this.userName = parseName3;
        if (z) {
            parseName4 = TarUtils.parseName(bArr, 297, 32);
        } else {
            parseName4 = TarUtils.parseName(bArr, 297, 32, zipEncoding);
        }
        this.groupName = parseName4;
        byte b = this.linkFlag;
        if (b == 51 || b == 52) {
            this.devMajor = (int) parseOctalOrBinary(bArr, 329, 8, z2);
            this.devMinor = (int) parseOctalOrBinary(bArr, 337, 8, z2);
        }
        int evaluateType = evaluateType(map, bArr);
        if (evaluateType == 2) {
            this.aTime = fileTimeFromOptionalSeconds(parseOctalOrBinary(bArr, TarConstants.XSTAR_PREFIX_OFFSET, 12, z2));
            this.cTime = fileTimeFromOptionalSeconds(parseOctalOrBinary(bArr, 357, 12, z2));
            this.sparseHeaders = new ArrayList(TarUtils.readSparseStructs(bArr, 386, 4));
            this.isExtended = TarUtils.parseBoolean(bArr, 482);
            this.realSize = TarUtils.parseOctal(bArr, 483, 12);
            return;
        }
        if (evaluateType == 4) {
            if (z) {
                parseName5 = TarUtils.parseName(bArr, TarConstants.XSTAR_PREFIX_OFFSET, TarConstants.PREFIXLEN_XSTAR);
            } else {
                parseName5 = TarUtils.parseName(bArr, TarConstants.XSTAR_PREFIX_OFFSET, TarConstants.PREFIXLEN_XSTAR, zipEncoding);
            }
            if (!parseName5.isEmpty()) {
                this.name = parseName5 + "/" + this.name;
            }
            this.aTime = fileTimeFromOptionalSeconds(parseOctalOrBinary(bArr, TarConstants.XSTAR_ATIME_OFFSET, 12, z2));
            this.cTime = fileTimeFromOptionalSeconds(parseOctalOrBinary(bArr, TarConstants.XSTAR_CTIME_OFFSET, 12, z2));
            return;
        }
        if (z) {
            parseName6 = TarUtils.parseName(bArr, TarConstants.XSTAR_PREFIX_OFFSET, TarConstants.PREFIXLEN);
        } else {
            parseName6 = TarUtils.parseName(bArr, TarConstants.XSTAR_PREFIX_OFFSET, TarConstants.PREFIXLEN, zipEncoding);
        }
        if (isDirectory() && !this.name.endsWith("/")) {
            this.name += "/";
        }
        if (parseName6.isEmpty()) {
            return;
        }
        this.name = parseName6 + "/" + this.name;
    }

    private void processPaxHeader(String str, String str2) throws IOException {
        processPaxHeader(str, str2, this.extraPaxHeaders);
    }

    private void processPaxHeader(String str, String str2, Map<String, String> map) throws IOException {
        FileTime from;
        FileTime from2;
        FileTime from3;
        FileTime from4;
        str.hashCode();
        switch (str) {
            case "SCHILY.devmajor":
                int parseInt = Integer.parseInt(str2);
                if (parseInt < 0) {
                    throw new IOException("Corrupted TAR archive. Dev-Major is negative");
                }
                setDevMajor(parseInt);
                return;
            case "SCHILY.devminor":
                int parseInt2 = Integer.parseInt(str2);
                if (parseInt2 < 0) {
                    throw new IOException("Corrupted TAR archive. Dev-Minor is negative");
                }
                setDevMinor(parseInt2);
                return;
            case "GNU.sparse.realsize":
                fillGNUSparse1xData(map);
                return;
            case "GNU.sparse.size":
                fillGNUSparse0xData(map);
                return;
            case "gid":
                setGroupId(Long.parseLong(str2));
                return;
            case "uid":
                setUserId(Long.parseLong(str2));
                return;
            case "path":
                setName(str2);
                return;
            case "size":
                long parseLong = Long.parseLong(str2);
                if (parseLong < 0) {
                    throw new IOException("Corrupted TAR archive. Entry size is negative");
                }
                setSize(parseLong);
                return;
            case "atime":
                from = FileTime.from(parseInstantFromDecimalSeconds(str2));
                setLastAccessTime(from);
                return;
            case "ctime":
                from2 = FileTime.from(parseInstantFromDecimalSeconds(str2));
                setStatusChangeTime(from2);
                return;
            case "gname":
                setGroupName(str2);
                return;
            case "mtime":
                from3 = FileTime.from(parseInstantFromDecimalSeconds(str2));
                setLastModifiedTime(from3);
                return;
            case "uname":
                setUserName(str2);
                return;
            case "LIBARCHIVE.creationtime":
                from4 = FileTime.from(parseInstantFromDecimalSeconds(str2));
                setCreationTime(from4);
                return;
            case "SCHILY.filetype":
                if ("sparse".equals(str2)) {
                    fillStarSparseData(map);
                    return;
                }
                return;
            case "linkpath":
                setLinkName(str2);
                return;
            default:
                this.extraPaxHeaders.put(str, str2);
                return;
        }
    }

    private void readFileMode(Path path, String str, LinkOption... linkOptionArr) throws IOException {
        boolean isDirectory;
        long size;
        isDirectory = Files.isDirectory(path, linkOptionArr);
        if (isDirectory) {
            this.mode = DEFAULT_DIR_MODE;
            this.linkFlag = TarConstants.LF_DIR;
            int length = str.length();
            if (length == 0 || str.charAt(length - 1) != '/') {
                this.name = str + "/";
                return;
            }
            this.name = str;
            return;
        }
        this.mode = DEFAULT_FILE_MODE;
        this.linkFlag = TarConstants.LF_NORMAL;
        this.name = str;
        size = Files.size(path);
        this.size = size;
    }

    private void readOsSpecificProperties(Path path, LinkOption... linkOptionArr) throws IOException {
        FileSystem fileSystem;
        Set supportedFileAttributeViews;
        BasicFileAttributes readAttributes;
        FileTime lastModifiedTime;
        FileTime creationTime;
        FileTime lastAccessTime;
        UserPrincipal owner;
        String name;
        BasicFileAttributes readAttributes2;
        FileTime lastModifiedTime2;
        FileTime creationTime2;
        FileTime lastAccessTime2;
        UserPrincipal owner2;
        String name2;
        BasicFileAttributes readAttributes3;
        FileTime lastModifiedTime3;
        FileTime creationTime3;
        FileTime lastAccessTime3;
        UserPrincipal owner3;
        String name3;
        GroupPrincipal group;
        String name4;
        Object attribute;
        Object attribute2;
        Object attribute3;
        fileSystem = path.getFileSystem();
        supportedFileAttributeViews = fileSystem.supportedFileAttributeViews();
        if (supportedFileAttributeViews.contains("posix")) {
            readAttributes3 = Files.readAttributes(path, (Class<BasicFileAttributes>) BundleKt$$ExternalSyntheticApiModelOutline0.m$2(), linkOptionArr);
            PosixFileAttributes m2133m = BundleKt$$ExternalSyntheticApiModelOutline0.m2133m((Object) readAttributes3);
            lastModifiedTime3 = m2133m.lastModifiedTime();
            setLastModifiedTime(lastModifiedTime3);
            creationTime3 = m2133m.creationTime();
            setCreationTime(creationTime3);
            lastAccessTime3 = m2133m.lastAccessTime();
            setLastAccessTime(lastAccessTime3);
            owner3 = m2133m.owner();
            name3 = owner3.getName();
            this.userName = name3;
            group = m2133m.group();
            name4 = group.getName();
            this.groupName = name4;
            if (supportedFileAttributeViews.contains("unix")) {
                attribute = Files.getAttribute(path, "unix:uid", linkOptionArr);
                this.userId = ((Number) attribute).longValue();
                attribute2 = Files.getAttribute(path, "unix:gid", linkOptionArr);
                this.groupId = ((Number) attribute2).longValue();
                try {
                    attribute3 = Files.getAttribute(path, "unix:ctime", linkOptionArr);
                    setStatusChangeTime(BundleKt$$ExternalSyntheticApiModelOutline0.m2130m(attribute3));
                    return;
                } catch (IllegalArgumentException unused) {
                    return;
                }
            }
            return;
        }
        if (supportedFileAttributeViews.contains("dos")) {
            readAttributes2 = Files.readAttributes(path, (Class<BasicFileAttributes>) BundleKt$$ExternalSyntheticApiModelOutline0.m$3(), linkOptionArr);
            DosFileAttributes m2128m = BundleKt$$ExternalSyntheticApiModelOutline0.m2128m((Object) readAttributes2);
            lastModifiedTime2 = m2128m.lastModifiedTime();
            setLastModifiedTime(lastModifiedTime2);
            creationTime2 = m2128m.creationTime();
            setCreationTime(creationTime2);
            lastAccessTime2 = m2128m.lastAccessTime();
            setLastAccessTime(lastAccessTime2);
            owner2 = Files.getOwner(path, linkOptionArr);
            name2 = owner2.getName();
            this.userName = name2;
            return;
        }
        readAttributes = Files.readAttributes(path, (Class<BasicFileAttributes>) PathTreeWalk$$ExternalSyntheticApiModelOutline0.m(), linkOptionArr);
        lastModifiedTime = readAttributes.lastModifiedTime();
        setLastModifiedTime(lastModifiedTime);
        creationTime = readAttributes.creationTime();
        setCreationTime(creationTime);
        lastAccessTime = readAttributes.lastAccessTime();
        setLastAccessTime(lastAccessTime);
        owner = Files.getOwner(path, linkOptionArr);
        name = owner.getName();
        this.userName = name;
    }

    public void setCreationTime(FileTime fileTime) {
        this.birthTime = fileTime;
    }

    public void setDataOffset(long j) {
        if (j < 0) {
            throw new IllegalArgumentException("The offset can not be smaller than 0");
        }
        this.dataOffset = j;
    }

    public void setDevMajor(int i) {
        if (i < 0) {
            throw new IllegalArgumentException("Major device number is out of range: " + i);
        }
        this.devMajor = i;
    }

    public void setDevMinor(int i) {
        if (i < 0) {
            throw new IllegalArgumentException("Minor device number is out of range: " + i);
        }
        this.devMinor = i;
    }

    public void setGroupId(int i) {
        setGroupId(i);
    }

    public void setGroupId(long j) {
        this.groupId = j;
    }

    public void setGroupName(String str) {
        this.groupName = str;
    }

    public void setIds(int i, int i2) {
        setUserId(i);
        setGroupId(i2);
    }

    public void setLastAccessTime(FileTime fileTime) {
        this.aTime = fileTime;
    }

    public void setLastModifiedTime(FileTime fileTime) {
        this.mTime = BundleKt$$ExternalSyntheticApiModelOutline0.m2130m(Objects.requireNonNull(fileTime, "Time must not be null"));
    }

    public void setLinkName(String str) {
        this.linkName = str;
    }

    public void setMode(int i) {
        this.mode = i;
    }

    public void setModTime(Date date) {
        setLastModifiedTime(TimeUtils.toFileTime(date));
    }

    public void setModTime(FileTime fileTime) {
        setLastModifiedTime(fileTime);
    }

    public void setModTime(long j) {
        FileTime fromMillis;
        fromMillis = FileTime.fromMillis(j);
        setLastModifiedTime(fromMillis);
    }

    public void setName(String str) {
        this.name = normalizeFileName(str, this.preserveAbsolutePath);
    }

    public void setNames(String str, String str2) {
        setUserName(str);
        setGroupName(str2);
    }

    public void setSize(long j) {
        if (j < 0) {
            throw new IllegalArgumentException("Size is out of range: " + j);
        }
        this.size = j;
    }

    public void setSparseHeaders(List<TarArchiveStructSparse> list) {
        this.sparseHeaders = list;
    }

    public void setStatusChangeTime(FileTime fileTime) {
        this.cTime = fileTime;
    }

    public void setUserId(int i) {
        setUserId(i);
    }

    public void setUserId(long j) {
        this.userId = j;
    }

    public void setUserName(String str) {
        this.userName = str;
    }

    void updateEntryFromPaxHeaders(Map<String, String> map) throws IOException {
        for (Map.Entry<String, String> entry : map.entrySet()) {
            processPaxHeader(entry.getKey(), entry.getValue(), map);
        }
    }

    public void writeEntryHeader(byte[] bArr) {
        try {
            try {
                writeEntryHeader(bArr, TarUtils.DEFAULT_ENCODING, false);
            } catch (IOException unused) {
                writeEntryHeader(bArr, TarUtils.FALLBACK_ENCODING, false);
            }
        } catch (IOException e) {
            throw MoreFiles$$ExternalSyntheticApiModelOutline0.m(e);
        }
    }

    public void writeEntryHeader(byte[] bArr, ZipEncoding zipEncoding, boolean z) throws IOException {
        int writeEntryHeaderField = writeEntryHeaderField(TimeUtils.toUnixTime(this.mTime), bArr, writeEntryHeaderField(this.size, bArr, writeEntryHeaderField(this.groupId, bArr, writeEntryHeaderField(this.userId, bArr, writeEntryHeaderField(this.mode, bArr, TarUtils.formatNameBytes(this.name, bArr, 0, 100, zipEncoding), 8, z), 8, z), 8, z), 12, z), 12, z);
        int fill = fill((byte) 32, writeEntryHeaderField, bArr, 8);
        bArr[fill] = this.linkFlag;
        int writeEntryHeaderField2 = writeEntryHeaderField(this.devMinor, bArr, writeEntryHeaderField(this.devMajor, bArr, TarUtils.formatNameBytes(this.groupName, bArr, TarUtils.formatNameBytes(this.userName, bArr, TarUtils.formatNameBytes(this.version, bArr, TarUtils.formatNameBytes(this.magic, bArr, TarUtils.formatNameBytes(this.linkName, bArr, fill + 1, 100, zipEncoding), 6), 2), 32, zipEncoding), 32, zipEncoding), 8, z), 8, z);
        if (z) {
            writeEntryHeaderField2 = fill(0, fill(0, writeEntryHeaderOptionalTimeField(this.cTime, writeEntryHeaderOptionalTimeField(this.aTime, fill(0, writeEntryHeaderField2, bArr, TarConstants.PREFIXLEN_XSTAR), bArr, 12), bArr, 12), bArr, 8), bArr, 4);
        }
        fill(0, writeEntryHeaderField2, bArr, bArr.length - writeEntryHeaderField2);
        TarUtils.formatCheckSumOctalBytes(TarUtils.computeCheckSum(bArr), bArr, writeEntryHeaderField, 8);
    }

    private int writeEntryHeaderField(long j, byte[] bArr, int i, int i2, boolean z) {
        if (!z && (j < 0 || j >= (1 << ((i2 - 1) * 3)))) {
            return TarUtils.formatLongOctalBytes(0L, bArr, i, i2);
        }
        return TarUtils.formatLongOctalOrBinaryBytes(j, bArr, i, i2);
    }

    private int writeEntryHeaderOptionalTimeField(FileTime fileTime, int i, byte[] bArr, int i2) {
        if (fileTime != null) {
            return writeEntryHeaderField(TimeUtils.toUnixTime(fileTime), bArr, i, i2, true);
        }
        return fill(0, i, bArr, i2);
    }
}
