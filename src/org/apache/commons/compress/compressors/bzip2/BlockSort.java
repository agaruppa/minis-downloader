package org.apache.commons.compress.compressors.bzip2;

import java.util.Arrays;
import java.util.BitSet;
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorOutputStream;

/* loaded from: classes3.dex */
class BlockSort {
    private static final int CLEARMASK = -2097153;
    private static final int DEPTH_THRESH = 10;
    private static final int FALLBACK_QSORT_SMALL_THRESH = 10;
    private static final int FALLBACK_QSORT_STACK_SIZE = 100;
    private static final int FTAB_LENGTH = 65537;
    private static final int QSORT_STACK_SIZE = 1000;
    private static final int SETMASK = 2097152;
    private static final int SMALL_THRESH = 20;
    private static final int WORK_FACTOR = 30;
    private int[] eclass;
    private boolean firstAttempt;
    private final int[] ftab;
    private final boolean[] mainSort_bigDone;
    private final int[] mainSort_copy;
    private final int[] mainSort_runningOrder;
    private final char[] quadrant;
    private final int[] stack_dd;
    private final int[] stack_hh;
    private final int[] stack_ll;
    private int workDone;
    private int workLimit;
    private static final int STACK_SIZE = Math.max(1000, 100);
    private static final int[] INCS = {1, 4, 13, 40, 121, 364, 1093, 3280, 9841, 29524, 88573, 265720, 797161, 2391484};

    /* JADX WARN: Removed duplicated region for block: B:4:0x000e A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:6:0x000d A[RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private static int med3(int i, int i2, int i3) {
        if (i < i2) {
            if (i2 >= i3) {
                return i < i3 ? i3 : i;
            }
            return i2;
        }
        if (i2 <= i3) {
            if (i > i3) {
            }
        }
        return i2;
    }

    private static void vswap(int[] iArr, int i, int i2, int i3) {
        int i4 = i3 + i;
        while (i < i4) {
            int i5 = iArr[i];
            iArr[i] = iArr[i2];
            iArr[i2] = i5;
            i2++;
            i++;
        }
    }

    BlockSort(BZip2CompressorOutputStream.Data data) {
        int i = STACK_SIZE;
        this.stack_ll = new int[i];
        this.stack_hh = new int[i];
        this.stack_dd = new int[1000];
        this.mainSort_runningOrder = new int[256];
        this.mainSort_copy = new int[256];
        this.mainSort_bigDone = new boolean[256];
        this.ftab = new int[FTAB_LENGTH];
        this.quadrant = data.sfmap;
    }

    void blockSort(BZip2CompressorOutputStream.Data data, int i) {
        this.workLimit = i * 30;
        this.workDone = 0;
        this.firstAttempt = true;
        if (i + 1 < 10000) {
            fallbackSort(data, i);
        } else {
            mainSort(data, i);
            if (this.firstAttempt && this.workDone > this.workLimit) {
                fallbackSort(data, i);
            }
        }
        int[] iArr = data.fmap;
        data.origPtr = -1;
        for (int i2 = 0; i2 <= i; i2++) {
            if (iArr[i2] == 0) {
                data.origPtr = i2;
                return;
            }
        }
    }

    private void fallbackQSort3(int[] iArr, int[] iArr2, int i, int i2) {
        int i3;
        int[] iArr3 = iArr2;
        char c = 0;
        fpush(0, i, i2);
        long j = 0;
        int i4 = 1;
        long j2 = 0;
        int i5 = 1;
        while (i5 > 0) {
            int i6 = i5 - 1;
            int[] fpop = fpop(i6);
            int i7 = fpop[c];
            int i8 = fpop[i4];
            if (i8 - i7 < 10) {
                fallbackSimpleSort(iArr, iArr3, i7, i8);
                i5 = i6;
            } else {
                j2 = ((j2 * 7621) + 1) % 32768;
                long j3 = j2 % 3;
                if (j3 == j) {
                    i3 = iArr3[iArr[i7]];
                } else if (j3 == 1) {
                    i3 = iArr3[iArr[(i7 + i8) >>> i4]];
                } else {
                    i3 = iArr3[iArr[i8]];
                }
                long j4 = i3;
                int i9 = i8;
                int i10 = i9;
                int i11 = i7;
                int i12 = i11;
                while (true) {
                    if (i12 <= i9) {
                        int i13 = iArr3[iArr[i12]] - ((int) j4);
                        if (i13 == 0) {
                            fswap(iArr, i12, i11);
                            i11++;
                            i12++;
                        } else if (i13 <= 0) {
                            i12++;
                            iArr3 = iArr2;
                        }
                    }
                    while (i12 <= i9) {
                        int i14 = iArr3[iArr[i9]] - ((int) j4);
                        if (i14 == 0) {
                            fswap(iArr, i9, i10);
                            i10--;
                        } else if (i14 < 0) {
                            break;
                        }
                        i9--;
                        iArr3 = iArr2;
                    }
                    if (i12 > i9) {
                        break;
                    }
                    fswap(iArr, i12, i9);
                    i12++;
                    i9--;
                    iArr3 = iArr2;
                }
                if (i10 < i11) {
                    iArr3 = iArr2;
                    i5 = i6;
                } else {
                    int min = Math.min(i11 - i7, i12 - i11);
                    fvswap(iArr, i7, i12 - min, min);
                    int i15 = i8 - i10;
                    int i16 = i10 - i9;
                    int min2 = Math.min(i15, i16);
                    fvswap(iArr, i9 + 1, (i8 - min2) + 1, min2);
                    int i17 = ((i12 + i7) - i11) - 1;
                    int i18 = (i8 - i16) + 1;
                    if (i17 - i7 > i8 - i18) {
                        fpush(i6, i7, i17);
                        fpush(i5, i18, i8);
                        i5++;
                    } else {
                        fpush(i6, i18, i8);
                        fpush(i5, i7, i17);
                        i5++;
                    }
                    iArr3 = iArr2;
                }
                c = 0;
                j = 0;
                i4 = 1;
            }
        }
    }

    private void fallbackSimpleSort(int[] iArr, int[] iArr2, int i, int i2) {
        if (i == i2) {
            return;
        }
        if (i2 - i > 3) {
            for (int i3 = i2 - 4; i3 >= i; i3--) {
                int i4 = iArr[i3];
                int i5 = iArr2[i4];
                int i6 = i3 + 4;
                while (i6 <= i2) {
                    int i7 = iArr[i6];
                    if (i5 > iArr2[i7]) {
                        iArr[i6 - 4] = i7;
                        i6 += 4;
                    }
                }
                iArr[i6 - 4] = i4;
            }
        }
        for (int i8 = i2 - 1; i8 >= i; i8--) {
            int i9 = iArr[i8];
            int i10 = iArr2[i9];
            int i11 = i8 + 1;
            while (i11 <= i2) {
                int i12 = iArr[i11];
                if (i10 > iArr2[i12]) {
                    iArr[i11 - 1] = i12;
                    i11++;
                }
            }
            iArr[i11 - 1] = i9;
        }
    }

    final void fallbackSort(BZip2CompressorOutputStream.Data data, int i) {
        int i2 = i + 1;
        data.block[0] = data.block[i2];
        fallbackSort(data.fmap, data.block, i2);
        for (int i3 = 0; i3 < i2; i3++) {
            data.fmap[i3] = r1[i3] - 1;
        }
        for (int i4 = 0; i4 < i2; i4++) {
            if (data.fmap[i4] == -1) {
                data.fmap[i4] = i;
                return;
            }
        }
    }

    final void fallbackSort(int[] iArr, byte[] bArr, int i) {
        int i2;
        int[] iArr2 = new int[257];
        int[] eclass = getEclass();
        for (int i3 = 0; i3 < i; i3++) {
            eclass[i3] = 0;
        }
        for (int i4 = 0; i4 < i; i4++) {
            int i5 = bArr[i4] & 255;
            iArr2[i5] = iArr2[i5] + 1;
        }
        for (int i6 = 1; i6 < 257; i6++) {
            iArr2[i6] = iArr2[i6] + iArr2[i6 - 1];
        }
        for (int i7 = 0; i7 < i; i7++) {
            int i8 = bArr[i7] & 255;
            int i9 = iArr2[i8] - 1;
            iArr2[i8] = i9;
            iArr[i9] = i7;
        }
        BitSet bitSet = new BitSet(i + 64);
        for (int i10 = 0; i10 < 256; i10++) {
            bitSet.set(iArr2[i10]);
        }
        for (int i11 = 0; i11 < 32; i11++) {
            int i12 = (i11 * 2) + i;
            bitSet.set(i12);
            bitSet.clear(i12 + 1);
        }
        int i13 = 1;
        do {
            int i14 = 0;
            for (int i15 = 0; i15 < i; i15++) {
                if (bitSet.get(i15)) {
                    i14 = i15;
                }
                int i16 = iArr[i15] - i13;
                if (i16 < 0) {
                    i16 += i;
                }
                eclass[i16] = i14;
            }
            int i17 = -1;
            i2 = 0;
            while (true) {
                int nextClearBit = bitSet.nextClearBit(i17 + 1);
                int i18 = nextClearBit - 1;
                if (i18 < i && (i17 = bitSet.nextSetBit(nextClearBit + 1) - 1) < i) {
                    if (i17 > i18) {
                        i2 += (i17 - i18) + 1;
                        fallbackQSort3(iArr, eclass, i18, i17);
                        int i19 = -1;
                        while (i18 <= i17) {
                            int i20 = eclass[iArr[i18]];
                            if (i19 != i20) {
                                bitSet.set(i18);
                                i19 = i20;
                            }
                            i18++;
                        }
                    }
                }
            }
            i13 *= 2;
            if (i13 > i) {
                return;
            }
        } while (i2 != 0);
    }

    private int[] fpop(int i) {
        return new int[]{this.stack_ll[i], this.stack_hh[i]};
    }

    private void fpush(int i, int i2, int i3) {
        this.stack_ll[i] = i2;
        this.stack_hh[i] = i3;
    }

    private void fswap(int[] iArr, int i, int i2) {
        int i3 = iArr[i];
        iArr[i] = iArr[i2];
        iArr[i2] = i3;
    }

    private void fvswap(int[] iArr, int i, int i2, int i3) {
        while (i3 > 0) {
            fswap(iArr, i, i2);
            i++;
            i2++;
            i3--;
        }
    }

    private int[] getEclass() {
        if (this.eclass == null) {
            this.eclass = new int[this.quadrant.length / 2];
        }
        return this.eclass;
    }

    private void mainQSort3(BZip2CompressorOutputStream.Data data, int i, int i2, int i3, int i4) {
        int i5;
        int i6;
        int i7;
        BlockSort blockSort = this;
        BZip2CompressorOutputStream.Data data2 = data;
        int[] iArr = blockSort.stack_ll;
        int[] iArr2 = blockSort.stack_hh;
        int[] iArr3 = blockSort.stack_dd;
        int[] iArr4 = data2.fmap;
        byte[] bArr = data2.block;
        iArr[0] = i;
        iArr2[0] = i2;
        iArr3[0] = i3;
        int i8 = 1;
        while (true) {
            int i9 = i8 - 1;
            if (i9 < 0) {
                return;
            }
            int i10 = i8;
            int i11 = iArr[i9];
            int i12 = iArr2[i9];
            int i13 = iArr3[i9];
            if (i12 - i11 < 20) {
                blockSort = this;
                data2 = data;
                i5 = i4;
            } else if (i13 > 10) {
                i5 = i4;
            } else {
                int i14 = i13 + 1;
                int med3 = med3(bArr[iArr4[i11] + i14] & 255, bArr[iArr4[i12] + i14] & 255, bArr[iArr4[(i11 + i12) >>> 1] + i14] & 255);
                int i15 = i11;
                int i16 = i15;
                int i17 = i12;
                int i18 = i17;
                while (true) {
                    if (i16 <= i17) {
                        int i19 = iArr4[i16];
                        int i20 = (bArr[i19 + i14] & 255) - med3;
                        if (i20 == 0) {
                            iArr4[i16] = iArr4[i15];
                            iArr4[i15] = i19;
                            i15++;
                            i16++;
                        } else if (i20 < 0) {
                            i16++;
                        }
                    }
                    i6 = i18;
                    while (true) {
                        if (i16 > i17) {
                            i7 = i12;
                            break;
                        }
                        int i21 = iArr4[i17];
                        i7 = i12;
                        int i22 = (bArr[i21 + i14] & 255) - med3;
                        if (i22 != 0) {
                            if (i22 <= 0) {
                                break;
                            } else {
                                i17--;
                            }
                        } else {
                            iArr4[i17] = iArr4[i6];
                            iArr4[i6] = i21;
                            i6--;
                            i17--;
                        }
                        i12 = i7;
                    }
                    if (i16 > i17) {
                        break;
                    }
                    int i23 = iArr4[i16];
                    iArr4[i16] = iArr4[i17];
                    iArr4[i17] = i23;
                    i12 = i7;
                    i17--;
                    i16++;
                    i18 = i6;
                }
                if (i6 < i15) {
                    iArr[i9] = i11;
                    iArr2[i9] = i7;
                    iArr3[i9] = i14;
                } else {
                    int min = Math.min(i15 - i11, i16 - i15);
                    vswap(iArr4, i11, i16 - min, min);
                    int i24 = i7 - i6;
                    int i25 = i6 - i17;
                    int min2 = Math.min(i24, i25);
                    vswap(iArr4, i16, (i7 - min2) + 1, min2);
                    int i26 = (i16 + i11) - i15;
                    int i27 = i7 - i25;
                    iArr[i9] = i11;
                    iArr2[i9] = i26 - 1;
                    iArr3[i9] = i13;
                    iArr[i10] = i26;
                    iArr2[i10] = i27;
                    iArr3[i10] = i14;
                    i9 = i10 + 1;
                    iArr[i9] = i27 + 1;
                    iArr2[i9] = i7;
                    iArr3[i9] = i13;
                }
                i9++;
                i8 = i9;
                blockSort = this;
                data2 = data;
            }
            if (blockSort.mainSimpleSort(data2, i11, i12, i13, i5)) {
                return;
            }
            i8 = i9;
            blockSort = this;
            data2 = data;
        }
    }

    private boolean mainSimpleSort(BZip2CompressorOutputStream.Data data, int i, int i2, int i3, int i4) {
        boolean z;
        boolean z2;
        byte[] bArr;
        int[] iArr;
        int i5;
        int i6;
        int i7 = (i2 - i) + 1;
        if (i7 < 2) {
            return this.firstAttempt && this.workDone > this.workLimit;
        }
        int i8 = 0;
        while (INCS[i8] < i7) {
            i8++;
        }
        int[] iArr2 = data.fmap;
        char[] cArr = this.quadrant;
        byte[] bArr2 = data.block;
        int i9 = i4 + 1;
        boolean z3 = this.firstAttempt;
        int i10 = this.workLimit;
        int i11 = this.workDone;
        loop1: while (true) {
            i8--;
            if (i8 < 0) {
                z = true;
                z2 = false;
                break;
            }
            int i12 = INCS[i8];
            int i13 = i + i12;
            int i14 = i13 - 1;
            while (i13 <= i2) {
                int i15 = 3;
                while (i13 <= i2) {
                    i15--;
                    if (i15 < 0) {
                        break;
                    }
                    int i16 = iArr2[i13];
                    int i17 = i16 + i3;
                    int i18 = i13;
                    boolean z4 = false;
                    int i19 = 0;
                    while (true) {
                        if (z4) {
                            iArr2[i18] = i19;
                            i5 = i18 - i12;
                            if (i5 <= i14) {
                                bArr = bArr2;
                                iArr = iArr2;
                                break;
                            }
                            i18 = i5;
                        } else {
                            z4 = true;
                        }
                        int i20 = iArr2[i18 - i12];
                        int i21 = i20 + i3;
                        byte b = bArr2[i21 + 1];
                        bArr = bArr2;
                        byte b2 = bArr[i17 + 1];
                        if (b != b2) {
                            iArr = iArr2;
                            i6 = i20;
                            if ((b & 255) <= (b2 & 255)) {
                                break;
                            }
                            bArr2 = bArr;
                            i19 = i6;
                            iArr2 = iArr;
                        } else {
                            byte b3 = bArr[i21 + 2];
                            byte b4 = bArr[i17 + 2];
                            if (b3 != b4) {
                                iArr = iArr2;
                                i6 = i20;
                                if ((b3 & 255) <= (b4 & 255)) {
                                    break;
                                }
                                bArr2 = bArr;
                                i19 = i6;
                                iArr2 = iArr;
                            } else {
                                byte b5 = bArr[i21 + 3];
                                byte b6 = bArr[i17 + 3];
                                if (b5 != b6) {
                                    iArr = iArr2;
                                    i6 = i20;
                                    if ((b5 & 255) <= (b6 & 255)) {
                                        break;
                                    }
                                    bArr2 = bArr;
                                    i19 = i6;
                                    iArr2 = iArr;
                                } else {
                                    byte b7 = bArr[i21 + 4];
                                    byte b8 = bArr[i17 + 4];
                                    if (b7 != b8) {
                                        iArr = iArr2;
                                        i6 = i20;
                                        if ((b7 & 255) <= (b8 & 255)) {
                                            break;
                                        }
                                        bArr2 = bArr;
                                        i19 = i6;
                                        iArr2 = iArr;
                                    } else {
                                        byte b9 = bArr[i21 + 5];
                                        byte b10 = bArr[i17 + 5];
                                        if (b9 != b10) {
                                            iArr = iArr2;
                                            i6 = i20;
                                            if ((b9 & 255) <= (b10 & 255)) {
                                                break;
                                            }
                                            bArr2 = bArr;
                                            i19 = i6;
                                            iArr2 = iArr;
                                        } else {
                                            int i22 = i21 + 6;
                                            byte b11 = bArr[i22];
                                            int i23 = i17 + 6;
                                            iArr = iArr2;
                                            byte b12 = bArr[i23];
                                            if (b11 != b12) {
                                                i6 = i20;
                                                if ((b11 & 255) <= (b12 & 255)) {
                                                    break;
                                                }
                                                bArr2 = bArr;
                                                i19 = i6;
                                                iArr2 = iArr;
                                            } else {
                                                int i24 = i4;
                                                while (true) {
                                                    if (i24 <= 0) {
                                                        break;
                                                    }
                                                    int i25 = i24 - 4;
                                                    int i26 = i22 + 1;
                                                    byte b13 = bArr[i26];
                                                    int i27 = i23 + 1;
                                                    byte b14 = bArr[i27];
                                                    if (b13 != b14) {
                                                        i6 = i20;
                                                        if ((b13 & 255) <= (b14 & 255)) {
                                                            break;
                                                        }
                                                    } else {
                                                        char c = cArr[i22];
                                                        char c2 = cArr[i23];
                                                        if (c != c2) {
                                                            i6 = i20;
                                                            if (c <= c2) {
                                                                break;
                                                            }
                                                        } else {
                                                            int i28 = i22 + 2;
                                                            byte b15 = bArr[i28];
                                                            int i29 = i23 + 2;
                                                            byte b16 = bArr[i29];
                                                            if (b15 != b16) {
                                                                i6 = i20;
                                                                if ((b15 & 255) <= (b16 & 255)) {
                                                                    break;
                                                                }
                                                            } else {
                                                                char c3 = cArr[i26];
                                                                char c4 = cArr[i27];
                                                                if (c3 != c4) {
                                                                    i6 = i20;
                                                                    if (c3 <= c4) {
                                                                        break;
                                                                    }
                                                                } else {
                                                                    int i30 = i22 + 3;
                                                                    byte b17 = bArr[i30];
                                                                    int i31 = i23 + 3;
                                                                    byte b18 = bArr[i31];
                                                                    if (b17 != b18) {
                                                                        i6 = i20;
                                                                        if ((b17 & 255) <= (b18 & 255)) {
                                                                            break;
                                                                        }
                                                                    } else {
                                                                        char c5 = cArr[i28];
                                                                        char c6 = cArr[i29];
                                                                        if (c5 != c6) {
                                                                            i6 = i20;
                                                                            if (c5 <= c6) {
                                                                                break;
                                                                            }
                                                                        } else {
                                                                            int i32 = i22 + 4;
                                                                            byte b19 = bArr[i32];
                                                                            i23 += 4;
                                                                            i6 = i20;
                                                                            byte b20 = bArr[i23];
                                                                            if (b19 != b20) {
                                                                                if ((b19 & 255) <= (b20 & 255)) {
                                                                                    break;
                                                                                }
                                                                            } else {
                                                                                char c7 = cArr[i30];
                                                                                char c8 = cArr[i31];
                                                                                if (c7 != c8) {
                                                                                    if (c7 <= c8) {
                                                                                        break;
                                                                                    }
                                                                                } else {
                                                                                    if (i32 >= i9) {
                                                                                        i32 -= i9;
                                                                                    }
                                                                                    if (i23 >= i9) {
                                                                                        i23 -= i9;
                                                                                    }
                                                                                    i11++;
                                                                                    i20 = i6;
                                                                                    i22 = i32;
                                                                                    i24 = i25;
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                bArr2 = bArr;
                                                i19 = i6;
                                                iArr2 = iArr;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    i5 = i18;
                    iArr[i5] = i16;
                    i13++;
                    bArr2 = bArr;
                    iArr2 = iArr;
                }
                byte[] bArr3 = bArr2;
                int[] iArr3 = iArr2;
                z = true;
                z2 = false;
                if (z3 && i13 <= i2 && i11 > i10) {
                    break loop1;
                }
                bArr2 = bArr3;
                iArr2 = iArr3;
            }
        }
        this.workDone = i11;
        return (!z3 || i11 <= i10) ? z2 : z;
    }

    final void mainSort(BZip2CompressorOutputStream.Data data, int i) {
        int i2;
        int[] iArr;
        int i3;
        int i4;
        BZip2CompressorOutputStream.Data data2 = data;
        int i5 = i;
        int[] iArr2 = this.mainSort_runningOrder;
        int[] iArr3 = this.mainSort_copy;
        boolean[] zArr = this.mainSort_bigDone;
        int[] iArr4 = this.ftab;
        byte[] bArr = data2.block;
        int[] iArr5 = data2.fmap;
        char[] cArr = this.quadrant;
        int i6 = this.workLimit;
        boolean z = this.firstAttempt;
        Arrays.fill(iArr4, 0);
        for (int i7 = 0; i7 < 20; i7++) {
            bArr[i5 + i7 + 2] = bArr[(i7 % (i5 + 1)) + 1];
        }
        int i8 = i5 + 21;
        while (true) {
            i8--;
            if (i8 < 0) {
                break;
            } else {
                cArr[i8] = 0;
            }
        }
        int i9 = i5 + 1;
        byte b = bArr[i9];
        bArr[0] = b;
        int i10 = 255;
        int i11 = b & 255;
        int i12 = 0;
        while (i12 <= i5) {
            i12++;
            int i13 = bArr[i12] & 255;
            int i14 = (i11 << 8) + i13;
            iArr4[i14] = iArr4[i14] + 1;
            i11 = i13;
        }
        for (int i15 = 1; i15 <= 65536; i15++) {
            iArr4[i15] = iArr4[i15] + iArr4[i15 - 1];
        }
        int i16 = bArr[1] & 255;
        int i17 = 0;
        while (i17 < i5) {
            int i18 = bArr[i17 + 2] & 255;
            int i19 = (i16 << 8) + i18;
            int i20 = iArr4[i19] - 1;
            iArr4[i19] = i20;
            iArr5[i20] = i17;
            i17++;
            i16 = i18;
        }
        int i21 = ((bArr[i9] & 255) << 8) + (bArr[1] & 255);
        int i22 = iArr4[i21] - 1;
        iArr4[i21] = i22;
        iArr5[i22] = i5;
        int i23 = 256;
        while (true) {
            i23--;
            if (i23 < 0) {
                break;
            }
            zArr[i23] = false;
            iArr2[i23] = i23;
        }
        int i24 = 364;
        while (i24 != 1) {
            i24 /= 3;
            int i25 = i24;
            while (i25 <= i10) {
                int i26 = iArr2[i25];
                int i27 = iArr4[(i26 + 1) << 8] - iArr4[i26 << 8];
                int i28 = i24 - 1;
                int i29 = iArr2[i25 - i24];
                int i30 = i25;
                while (true) {
                    i4 = i24;
                    if (iArr4[(i29 + 1) << 8] - iArr4[i29 << 8] > i27) {
                        iArr2[i30] = i29;
                        int i31 = i30 - i4;
                        if (i31 <= i28) {
                            i30 = i31;
                            break;
                        } else {
                            i29 = iArr2[i31 - i4];
                            i30 = i31;
                            i24 = i4;
                        }
                    }
                }
                iArr2[i30] = i26;
                i25++;
                i24 = i4;
                i10 = 255;
            }
        }
        int i32 = 0;
        while (true) {
            if (i32 > 255) {
                return;
            }
            int i33 = iArr2[i32];
            int i34 = 0;
            for (int i35 = 255; i34 <= i35; i35 = 255) {
                int i36 = (i33 << 8) + i34;
                int i37 = iArr4[i36];
                if ((i37 & 2097152) != 2097152) {
                    int i38 = i34;
                    int i39 = i37 & CLEARMASK;
                    int i40 = (iArr4[i36 + 1] & CLEARMASK) - 1;
                    if (i40 > i39) {
                        i3 = 2097152;
                        i2 = i38;
                        iArr = iArr2;
                        mainQSort3(data2, i39, i40, 2, i5);
                        if (z && this.workDone > i6) {
                            return;
                        }
                    } else {
                        i2 = i38;
                        iArr = iArr2;
                        i3 = 2097152;
                    }
                    iArr4[i36] = i37 | i3;
                } else {
                    i2 = i34;
                    iArr = iArr2;
                }
                i34 = i2 + 1;
                data2 = data;
                i5 = i;
                iArr2 = iArr;
            }
            int[] iArr6 = iArr2;
            for (int i41 = 0; i41 <= 255; i41++) {
                iArr3[i41] = iArr4[(i41 << 8) + i33] & CLEARMASK;
            }
            int i42 = i33 << 8;
            int i43 = (i33 + 1) << 8;
            int i44 = iArr4[i43] & CLEARMASK;
            for (int i45 = iArr4[i42] & CLEARMASK; i45 < i44; i45++) {
                int i46 = iArr5[i45];
                int i47 = bArr[i46] & 255;
                if (!zArr[i47]) {
                    iArr5[iArr3[i47]] = i46 == 0 ? i : i46 - 1;
                    iArr3[i47] = iArr3[i47] + 1;
                }
            }
            int i48 = 256;
            while (true) {
                i48--;
                if (i48 < 0) {
                    break;
                }
                int i49 = (i48 << 8) + i33;
                iArr4[i49] = iArr4[i49] | 2097152;
            }
            zArr[i33] = true;
            if (i32 < 255) {
                int i50 = iArr4[i42] & CLEARMASK;
                int i51 = (iArr4[i43] & CLEARMASK) - i50;
                int i52 = 0;
                while ((i51 >> i52) > 65534) {
                    i52++;
                }
                for (int i53 = 0; i53 < i51; i53++) {
                    int i54 = iArr5[i50 + i53];
                    char c = (char) (i53 >> i52);
                    cArr[i54] = c;
                    if (i54 < 20) {
                        cArr[i54 + i + 1] = c;
                    }
                }
            }
            i32++;
            data2 = data;
            i5 = i;
            iArr2 = iArr6;
        }
    }
}
