package org.apache.commons.compress.harmony.pack200;

import com.google.common.util.concurrent.AtomicLongMap$$ExternalSyntheticLambda12;
import com.tachibana.downloader.core.model.data.StatusCode;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.mozilla.universalchardet.prober.HebrewProber;

/* loaded from: classes3.dex */
public abstract class BandSet {
    private static final int[] effortThresholds = {0, 0, 1000, 500, 100, 100, 100, 100, 100, 0};
    private long[] canonicalLargest;
    private long[] canonicalSmallest;
    final int effort;
    protected final SegmentHeader segmentHeader;

    public abstract void pack(OutputStream outputStream) throws IOException, Pack200Exception;

    public class BandAnalysisResults {
        private Codec betterCodec;
        private byte[] encodedBand;
        private int[] extraMetadata;
        private int numCodecsTried = 0;
        private int saved = 0;

        public BandAnalysisResults() {
        }

        static /* synthetic */ int access$408(BandAnalysisResults bandAnalysisResults) {
            int i = bandAnalysisResults.numCodecsTried;
            bandAnalysisResults.numCodecsTried = i + 1;
            return i;
        }
    }

    public class BandData {
        private final int[] band;
        private Map<Integer, Integer> distinctValues;
        private int largest;
        private int largestDelta;
        private int smallest;
        private int smallestDelta;
        private int deltaIsAscending = 0;
        private int smallDeltaCount = 0;
        private double averageAbsoluteDelta = 0.0d;
        private double averageAbsoluteValue = 0.0d;

        public BandData(int[] iArr) {
            Integer valueOf;
            this.smallest = Integer.MAX_VALUE;
            this.largest = Integer.MIN_VALUE;
            this.band = iArr;
            for (int i = 0; i < iArr.length; i++) {
                int i2 = iArr[i];
                if (i2 < this.smallest) {
                    this.smallest = i2;
                }
                if (i2 > this.largest) {
                    this.largest = i2;
                }
                if (i != 0) {
                    int i3 = i2 - iArr[i - 1];
                    if (i3 < this.smallestDelta) {
                        this.smallestDelta = i3;
                    }
                    if (i3 > this.largestDelta) {
                        this.largestDelta = i3;
                    }
                    if (i3 >= 0) {
                        this.deltaIsAscending++;
                    }
                    this.averageAbsoluteDelta += Math.abs(i3) / (iArr.length - 1);
                    if (Math.abs(i3) < 256) {
                        this.smallDeltaCount++;
                    }
                } else {
                    int i4 = iArr[0];
                    this.smallestDelta = i4;
                    this.largestDelta = i4;
                }
                this.averageAbsoluteValue += Math.abs(iArr[i]) / iArr.length;
                if (BandSet.this.effort > 3) {
                    if (this.distinctValues == null) {
                        this.distinctValues = new HashMap();
                    }
                    Integer valueOf2 = Integer.valueOf(iArr[i]);
                    Integer num = this.distinctValues.get(valueOf2);
                    if (num == null) {
                        valueOf = 1;
                    } else {
                        valueOf = Integer.valueOf(num.intValue() + 1);
                    }
                    this.distinctValues.put(valueOf2, valueOf);
                }
            }
        }

        public boolean anyNegatives() {
            return this.smallest < 0;
        }

        public boolean mainlyPositiveDeltas() {
            return ((float) this.deltaIsAscending) / ((float) this.band.length) > 0.95f;
        }

        public boolean mainlySmallDeltas() {
            return ((float) this.smallDeltaCount) / ((float) this.band.length) > 0.7f;
        }

        public int numDistinctValues() {
            Map<Integer, Integer> map = this.distinctValues;
            if (map == null) {
                return this.band.length;
            }
            return map.size();
        }

        public boolean wellCorrelated() {
            return this.averageAbsoluteDelta * 3.1d < this.averageAbsoluteValue;
        }
    }

    public BandSet(int i, SegmentHeader segmentHeader) {
        this.effort = i;
        this.segmentHeader = segmentHeader;
    }

    /* JADX WARN: Code restructure failed: missing block: B:30:0x009f, code lost:
    
        if (r0 >= 0.04d) goto L32;
     */
    /* JADX WARN: Code restructure failed: missing block: B:32:0x00ac, code lost:
    
        if (timeToStop(r5) != false) goto L56;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private BandAnalysisResults analyseBand(String str, int[] iArr, BHSDCodec bHSDCodec) throws Pack200Exception {
        BandSet bandSet;
        String str2;
        int[] iArr2;
        BHSDCodec bHSDCodec2;
        BandAnalysisResults bandAnalysisResults = new BandAnalysisResults();
        if (this.canonicalLargest == null) {
            this.canonicalLargest = new long[116];
            this.canonicalSmallest = new long[116];
            int i = 1;
            while (true) {
                long[] jArr = this.canonicalLargest;
                if (i >= jArr.length) {
                    break;
                }
                jArr[i] = CodecEncoding.getCanonicalCodec(i).largest();
                this.canonicalSmallest[i] = CodecEncoding.getCanonicalCodec(i).smallest();
                i++;
            }
        }
        BandData bandData = new BandData(iArr);
        byte[] encode = bHSDCodec.encode(iArr);
        bandAnalysisResults.encodedBand = encode;
        if (encode.length > (iArr.length + 23) - (this.effort * 2)) {
            if (!bandData.anyNegatives() && bandData.largest <= Codec.BYTE1.largest()) {
                bandAnalysisResults.encodedBand = Codec.BYTE1.encode(iArr);
                bandAnalysisResults.betterCodec = Codec.BYTE1;
                return bandAnalysisResults;
            }
            if (this.effort > 3 && !str.equals("POPULATION")) {
                int numDistinctValues = bandData.numDistinctValues();
                float length = numDistinctValues / iArr.length;
                if (numDistinctValues >= 100) {
                    double d = length;
                    if (d >= 0.02d) {
                        if (this.effort > 6) {
                        }
                    }
                }
                bandSet = this;
                str2 = str;
                iArr2 = iArr;
                bHSDCodec2 = bHSDCodec;
                bandSet.encodeWithPopulationCodec(str2, iArr2, bHSDCodec2, bandData, bandAnalysisResults);
            }
            bandSet = this;
            str2 = str;
            iArr2 = iArr;
            bHSDCodec2 = bHSDCodec;
            ArrayList arrayList = new ArrayList();
            if (bandData.mainlyPositiveDeltas() && bandData.mainlySmallDeltas()) {
                arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs2);
            }
            if (bandData.wellCorrelated()) {
                if (bandData.mainlyPositiveDeltas()) {
                    arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs1);
                    arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs3);
                    arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs4);
                    arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs5);
                    arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs1);
                    arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs3);
                    arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs4);
                    arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs5);
                    arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs2);
                } else {
                    arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs1);
                    arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs3);
                    arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs2);
                    arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs4);
                    arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs5);
                    arrayList.add(CanonicalCodecFamilies.nonDeltaSignedCodecs1);
                    arrayList.add(CanonicalCodecFamilies.nonDeltaSignedCodecs2);
                }
            } else if (bandData.anyNegatives()) {
                arrayList.add(CanonicalCodecFamilies.nonDeltaSignedCodecs1);
                arrayList.add(CanonicalCodecFamilies.nonDeltaSignedCodecs2);
                arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs1);
                arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs2);
                arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs3);
                arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs4);
                arrayList.add(CanonicalCodecFamilies.deltaSignedCodecs5);
            } else {
                arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs1);
                arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs3);
                arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs4);
                arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs5);
                arrayList.add(CanonicalCodecFamilies.nonDeltaUnsignedCodecs2);
                arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs1);
                arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs3);
                arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs4);
                arrayList.add(CanonicalCodecFamilies.deltaUnsignedCodecs5);
            }
            if (str2.equalsIgnoreCase("cpint")) {
                System.out.print("");
            }
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                bandSet.tryCodecs(str2, iArr2, bHSDCodec2, bandData, bandAnalysisResults, encode, (BHSDCodec[]) it.next());
                if (timeToStop(bandAnalysisResults)) {
                    break;
                }
            }
        }
        return bandAnalysisResults;
    }

    protected int[] cpEntryListToArray(List<? extends ConstantPoolEntry> list) {
        int size = list.size();
        int[] iArr = new int[size];
        for (int i = 0; i < size; i++) {
            int index = list.get(i).getIndex();
            iArr[i] = index;
            if (index < 0) {
                throw new IllegalArgumentException("Index should be > 0");
            }
        }
        return iArr;
    }

    protected int[] cpEntryOrNullListToArray(List<? extends ConstantPoolEntry> list) {
        int size = list.size();
        int[] iArr = new int[size];
        for (int i = 0; i < size; i++) {
            ConstantPoolEntry constantPoolEntry = list.get(i);
            iArr[i] = constantPoolEntry == null ? 0 : constantPoolEntry.getIndex() + 1;
            if (constantPoolEntry != null && constantPoolEntry.getIndex() < 0) {
                throw new IllegalArgumentException("Index should be > 0");
            }
        }
        return iArr;
    }

    public byte[] encodeBandInt(String str, int[] iArr, BHSDCodec bHSDCodec) throws Pack200Exception {
        byte[] bArr;
        IntStream of;
        int i = this.effort;
        if (i <= 1 || iArr.length < effortThresholds[i]) {
            bArr = null;
        } else {
            BandAnalysisResults analyseBand = analyseBand(str, iArr, bHSDCodec);
            Codec codec = analyseBand.betterCodec;
            bArr = analyseBand.encodedBand;
            if (codec != null) {
                if (codec instanceof BHSDCodec) {
                    int[] specifier = CodecEncoding.getSpecifier(codec, bHSDCodec);
                    int i2 = specifier[0];
                    if (specifier.length > 1) {
                        for (int i3 = 1; i3 < specifier.length; i3++) {
                            this.segmentHeader.appendBandCodingSpecifier(specifier[i3]);
                        }
                    }
                    byte[] encode = bHSDCodec.encode(new int[]{bHSDCodec.isSigned() ? (-1) - i2 : i2 + bHSDCodec.getL()});
                    byte[] bArr2 = new byte[encode.length + bArr.length];
                    System.arraycopy(encode, 0, bArr2, 0, encode.length);
                    System.arraycopy(bArr, 0, bArr2, encode.length, bArr.length);
                    return bArr2;
                }
                if (codec instanceof PopulationCodec) {
                    of = IntStream.of(analyseBand.extraMetadata);
                    final SegmentHeader segmentHeader = this.segmentHeader;
                    segmentHeader.getClass();
                    of.forEach(new IntConsumer() { // from class: org.apache.commons.compress.harmony.pack200.BandSet$$ExternalSyntheticLambda6
                        @Override // java.util.function.IntConsumer
                        public final void accept(int i4) {
                            SegmentHeader.this.appendBandCodingSpecifier(i4);
                        }
                    });
                    return bArr;
                }
                boolean z = codec instanceof RunCodec;
            }
        }
        if (iArr.length > 0) {
            if (bArr == null) {
                bArr = bHSDCodec.encode(iArr);
            }
            int i4 = iArr[0];
            if (bHSDCodec.getB() != 1) {
                if (bHSDCodec.isSigned() && i4 >= -256 && i4 <= -1) {
                    byte[] encode2 = bHSDCodec.encode(new int[]{(-1) - CodecEncoding.getSpecifierForDefaultCodec(bHSDCodec)});
                    byte[] bArr3 = new byte[encode2.length + bArr.length];
                    System.arraycopy(encode2, 0, bArr3, 0, encode2.length);
                    System.arraycopy(bArr, 0, bArr3, encode2.length, bArr.length);
                    return bArr3;
                }
                if (!bHSDCodec.isSigned() && i4 >= bHSDCodec.getL() && i4 <= bHSDCodec.getL() + 255) {
                    byte[] encode3 = bHSDCodec.encode(new int[]{CodecEncoding.getSpecifierForDefaultCodec(bHSDCodec) + bHSDCodec.getL()});
                    byte[] bArr4 = new byte[encode3.length + bArr.length];
                    System.arraycopy(encode3, 0, bArr4, 0, encode3.length);
                    System.arraycopy(bArr, 0, bArr4, encode3.length, bArr.length);
                    return bArr4;
                }
            }
            return bArr;
        }
        return new byte[0];
    }

    protected byte[] encodeFlags(String str, final long[] jArr, BHSDCodec bHSDCodec, BHSDCodec bHSDCodec2, boolean z) throws Pack200Exception {
        if (!z) {
            int[] iArr = new int[jArr.length];
            Arrays.setAll(iArr, new IntUnaryOperator() { // from class: org.apache.commons.compress.harmony.pack200.BandSet$$ExternalSyntheticLambda7
                @Override // java.util.function.IntUnaryOperator
                public final int applyAsInt(int i) {
                    return BandSet.lambda$encodeFlags$0(jArr, i);
                }
            });
            return encodeBandInt(str, iArr, bHSDCodec);
        }
        int[] iArr2 = new int[jArr.length];
        int[] iArr3 = new int[jArr.length];
        for (int i = 0; i < jArr.length; i++) {
            long j = jArr[i];
            iArr2[i] = (int) (j >> 32);
            iArr3[i] = (int) j;
        }
        byte[] encodeBandInt = encodeBandInt(str, iArr2, bHSDCodec2);
        byte[] encodeBandInt2 = encodeBandInt(str, iArr3, bHSDCodec);
        byte[] bArr = new byte[encodeBandInt.length + encodeBandInt2.length];
        System.arraycopy(encodeBandInt, 0, bArr, 0, encodeBandInt.length);
        System.arraycopy(encodeBandInt2, 0, bArr, encodeBandInt.length + 1, encodeBandInt2.length);
        return bArr;
    }

    static /* synthetic */ int lambda$encodeFlags$0(long[] jArr, int i) {
        return (int) jArr[i];
    }

    protected byte[] encodeFlags(String str, long[][] jArr, BHSDCodec bHSDCodec, BHSDCodec bHSDCodec2, boolean z) throws Pack200Exception {
        return encodeFlags(str, flatten(jArr), bHSDCodec, bHSDCodec2, z);
    }

    public byte[] encodeScalar(int i, BHSDCodec bHSDCodec) throws Pack200Exception {
        return bHSDCodec.encode(i);
    }

    public byte[] encodeScalar(int[] iArr, BHSDCodec bHSDCodec) throws Pack200Exception {
        return bHSDCodec.encode(iArr);
    }

    /* JADX WARN: Code restructure failed: missing block: B:59:0x00e9, code lost:
    
        if (new org.apache.commons.compress.harmony.pack200.BHSDCodec(r11 - 1, r15).largest() >= r6) goto L46;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void encodeWithPopulationCodec(String str, int[] iArr, BHSDCodec bHSDCodec, BandData bandData, BandAnalysisResults bandAnalysisResults) throws Pack200Exception {
        Codec codec;
        int l;
        byte[] bArr;
        byte[] bArr2;
        int i;
        IntStream of;
        IntStream of2;
        IntStream of3;
        bandAnalysisResults.numCodecsTried += 3;
        final Map map = bandData.distinctValues;
        final ArrayList arrayList = new ArrayList();
        map.forEach(new BiConsumer() { // from class: org.apache.commons.compress.harmony.pack200.BandSet$$ExternalSyntheticLambda3
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                BandSet.lambda$encodeWithPopulationCodec$1(map, arrayList, (Integer) obj, (Integer) obj2);
            }
        });
        if (map.size() > 255) {
            arrayList.sort(new Comparator() { // from class: org.apache.commons.compress.harmony.pack200.BandSet$$ExternalSyntheticLambda5
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    int compareTo;
                    compareTo = ((Integer) r0.get((Integer) obj2)).compareTo((Integer) map.get((Integer) obj));
                    return compareTo;
                }
            });
        }
        HashMap hashMap = new HashMap();
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            hashMap.put(arrayList.get(i2), Integer.valueOf(i2));
        }
        IntList intList = new IntList();
        int[] iArr2 = new int[iArr.length];
        int i3 = 0;
        while (true) {
            if (i3 >= iArr.length) {
                break;
            }
            Integer num = (Integer) hashMap.get(Integer.valueOf(iArr[i3]));
            if (num == null) {
                iArr2[i3] = 0;
                intList.add(iArr[i3]);
            } else {
                iArr2[i3] = num.intValue() + 1;
            }
            i3++;
        }
        arrayList.add(arrayList.get(arrayList.size() - 1));
        int[] integerListToArray = integerListToArray(arrayList);
        int[] array = intList.toArray();
        BandAnalysisResults analyseBand = analyseBand("POPULATION", integerListToArray, bHSDCodec);
        BandAnalysisResults analyseBand2 = analyseBand("POPULATION", array, bHSDCodec);
        int size = arrayList.size() - 1;
        if (size < 256) {
            bArr2 = Codec.BYTE1.encode(iArr2);
            codec = null;
            i = 1;
            l = 0;
        } else {
            BandAnalysisResults analyseBand3 = analyseBand("POPULATION", iArr2, bHSDCodec);
            codec = analyseBand3.betterCodec;
            byte[] bArr3 = analyseBand3.encodedBand;
            if (codec == null) {
                codec = bHSDCodec;
            }
            BHSDCodec bHSDCodec2 = (BHSDCodec) codec;
            l = bHSDCodec2.getL();
            int h = bHSDCodec2.getH();
            int s = bHSDCodec2.getS();
            int b = bHSDCodec2.getB();
            boolean isDelta = bHSDCodec2.isDelta();
            if (s == 0 && !isDelta) {
                if (b > 1) {
                    bArr = bArr3;
                } else {
                    bArr = bArr3;
                }
                switch (l) {
                    case 4:
                        bArr2 = bArr;
                        i = 1;
                        break;
                    case 8:
                        bArr2 = bArr;
                        i = 2;
                        break;
                    case 16:
                        bArr2 = bArr;
                        i = 3;
                        break;
                    case 32:
                        i = 4;
                        bArr2 = bArr;
                        break;
                    case 64:
                        i = 5;
                        bArr2 = bArr;
                        break;
                    case 128:
                        i = 6;
                        bArr2 = bArr;
                        break;
                    case StatusCode.STATUS_RUNNING /* 192 */:
                        i = 7;
                        bArr2 = bArr;
                        break;
                    case 224:
                        i = 8;
                        bArr2 = bArr;
                        break;
                    case HebrewProber.NORMAL_NUN /* 240 */:
                        i = 9;
                        bArr2 = bArr;
                        break;
                    case 248:
                        i = 10;
                        bArr2 = bArr;
                        break;
                    case 252:
                        i = 11;
                        bArr2 = bArr;
                        break;
                }
            } else {
                bArr = bArr3;
            }
            bArr2 = bArr;
            i = 0;
        }
        byte[] bArr4 = analyseBand.encodedBand;
        byte[] bArr5 = analyseBand2.encodedBand;
        Codec codec2 = analyseBand.betterCodec;
        Codec codec3 = analyseBand2.betterCodec;
        int i4 = (codec2 != null ? 0 : 1) + 141 + (i * 4) + (codec3 == null ? 2 : 0);
        final IntList intList2 = new IntList(3);
        if (codec2 != null) {
            of3 = IntStream.of(CodecEncoding.getSpecifier(codec2, null));
            of3.forEach(new IntConsumer() { // from class: org.apache.commons.compress.harmony.pack200.BandSet$$ExternalSyntheticLambda4
                @Override // java.util.function.IntConsumer
                public final void accept(int i5) {
                    IntList.this.add(i5);
                }
            });
        }
        if (i == 0) {
            of2 = IntStream.of(CodecEncoding.getSpecifier(codec, null));
            of2.forEach(new IntConsumer() { // from class: org.apache.commons.compress.harmony.pack200.BandSet$$ExternalSyntheticLambda4
                @Override // java.util.function.IntConsumer
                public final void accept(int i5) {
                    IntList.this.add(i5);
                }
            });
        }
        if (codec3 != null) {
            of = IntStream.of(CodecEncoding.getSpecifier(codec3, null));
            of.forEach(new IntConsumer() { // from class: org.apache.commons.compress.harmony.pack200.BandSet$$ExternalSyntheticLambda4
                @Override // java.util.function.IntConsumer
                public final void accept(int i5) {
                    IntList.this.add(i5);
                }
            });
        }
        int[] array2 = intList2.toArray();
        byte[] encode = Codec.UNSIGNED5.encode(array2);
        byte[] encode2 = bHSDCodec.encode(new int[]{bHSDCodec.isSigned() ? (-1) - i4 : bHSDCodec.getL() + i4});
        int length = encode2.length + bArr4.length + bArr2.length + bArr5.length;
        if (encode.length + length < bandAnalysisResults.encodedBand.length) {
            bandAnalysisResults.saved += bandAnalysisResults.encodedBand.length - (encode.length + length);
            byte[] bArr6 = new byte[length];
            System.arraycopy(encode2, 0, bArr6, 0, encode2.length);
            System.arraycopy(bArr4, 0, bArr6, encode2.length, bArr4.length);
            System.arraycopy(bArr2, 0, bArr6, encode2.length + bArr4.length, bArr2.length);
            System.arraycopy(bArr5, 0, bArr6, encode2.length + bArr4.length + bArr2.length, bArr5.length);
            bandAnalysisResults.encodedBand = bArr6;
            bandAnalysisResults.extraMetadata = array2;
            if (l != 0) {
                bandAnalysisResults.betterCodec = new PopulationCodec(codec2, l, codec3);
            } else {
                bandAnalysisResults.betterCodec = new PopulationCodec(codec2, codec, codec3);
            }
        }
    }

    static /* synthetic */ void lambda$encodeWithPopulationCodec$1(Map map, List list, Integer num, Integer num2) {
        if (num2.intValue() > 2 || map.size() < 256) {
            list.add(num);
        }
    }

    private long[] flatten(long[][] jArr) {
        int i = 0;
        for (long[] jArr2 : jArr) {
            i += jArr2.length;
        }
        long[] jArr3 = new long[i];
        int i2 = 0;
        for (long[] jArr4 : jArr) {
            for (long j : jArr4) {
                jArr3[i2] = j;
                i2++;
            }
        }
        return jArr3;
    }

    protected int[] integerListToArray(List<Integer> list) {
        Stream stream;
        IntStream mapToInt;
        int[] array;
        stream = list.stream();
        mapToInt = stream.mapToInt(new ToIntFunction() { // from class: org.apache.commons.compress.harmony.pack200.BandSet$$ExternalSyntheticLambda8
            @Override // java.util.function.ToIntFunction
            public final int applyAsInt(Object obj) {
                return ((Integer) obj).intValue();
            }
        });
        array = mapToInt.toArray();
        return array;
    }

    protected long[] longListToArray(List<Long> list) {
        Stream stream;
        LongStream mapToLong;
        long[] array;
        stream = list.stream();
        mapToLong = stream.mapToLong(new AtomicLongMap$$ExternalSyntheticLambda12());
        array = mapToLong.toArray();
        return array;
    }

    private boolean timeToStop(BandAnalysisResults bandAnalysisResults) {
        return this.effort > 6 ? bandAnalysisResults.numCodecsTried >= this.effort * 2 : bandAnalysisResults.numCodecsTried >= this.effort;
    }

    private void tryCodecs(String str, int[] iArr, BHSDCodec bHSDCodec, BandData bandData, BandAnalysisResults bandAnalysisResults, byte[] bArr, BHSDCodec[] bHSDCodecArr) throws Pack200Exception {
        for (BHSDCodec bHSDCodec2 : bHSDCodecArr) {
            if (bHSDCodec2.equals(bHSDCodec)) {
                return;
            }
            if (bHSDCodec2.isDelta()) {
                if (bHSDCodec2.largest() >= bandData.largestDelta && bHSDCodec2.smallest() <= bandData.smallestDelta && bHSDCodec2.largest() >= bandData.largest && bHSDCodec2.smallest() <= bandData.smallest) {
                    byte[] encode = bHSDCodec2.encode(iArr);
                    BandAnalysisResults.access$408(bandAnalysisResults);
                    int length = (bArr.length - encode.length) - bHSDCodec.encode(CodecEncoding.getSpecifier(bHSDCodec2, null)).length;
                    if (length > bandAnalysisResults.saved) {
                        bandAnalysisResults.betterCodec = bHSDCodec2;
                        bandAnalysisResults.encodedBand = encode;
                        bandAnalysisResults.saved = length;
                    }
                }
            } else if (bHSDCodec2.largest() >= bandData.largest && bHSDCodec2.smallest() <= bandData.smallest) {
                byte[] encode2 = bHSDCodec2.encode(iArr);
                BandAnalysisResults.access$408(bandAnalysisResults);
                int length2 = (bArr.length - encode2.length) - bHSDCodec.encode(CodecEncoding.getSpecifier(bHSDCodec2, null)).length;
                if (length2 > bandAnalysisResults.saved) {
                    bandAnalysisResults.betterCodec = bHSDCodec2;
                    bandAnalysisResults.encodedBand = encode2;
                    bandAnalysisResults.saved = length2;
                }
            }
            if (timeToStop(bandAnalysisResults)) {
                return;
            }
        }
    }
}
