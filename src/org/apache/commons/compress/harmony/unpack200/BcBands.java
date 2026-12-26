package org.apache.commons.compress.harmony.unpack200;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.commons.compress.harmony.pack200.Codec;
import org.apache.commons.compress.harmony.pack200.Pack200Exception;
import org.apache.commons.compress.harmony.unpack200.bytecode.Attribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.BCIRenumberedAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.ByteCode;
import org.apache.commons.compress.harmony.unpack200.bytecode.CodeAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.ExceptionTableEntry;
import org.apache.commons.compress.harmony.unpack200.bytecode.NewAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.OperandManager;
import org.mozilla.universalchardet.prober.HebrewProber;

/* loaded from: classes3.dex */
public class BcBands extends BandSet {
    private int[] bcByte;
    private int[] bcCaseCount;
    private int[] bcCaseValue;
    private int[] bcClassRef;
    private int[] bcDoubleRef;
    private int[][] bcEscByte;
    private int[] bcEscRef;
    private int[] bcEscRefSize;
    private int[] bcEscSize;
    private int[] bcFieldRef;
    private int[] bcFloatRef;
    private int[] bcIMethodRef;
    private int[] bcInitRef;
    private int[] bcIntRef;
    private int[] bcLabel;
    private int[] bcLocal;
    private int[] bcLongRef;
    private int[] bcMethodRef;
    private int[] bcShort;
    private int[] bcStringRef;
    private int[] bcSuperField;
    private int[] bcSuperMethod;
    private int[] bcThisField;
    private int[] bcThisMethod;
    private byte[][][] methodByteCodePacked;
    private List<Integer> wideByteCodes;

    private boolean endsWithLoad(int i) {
        return i >= 21 && i <= 25;
    }

    private boolean endsWithStore(int i) {
        return i >= 54 && i <= 58;
    }

    private boolean startsWithIf(int i) {
        return (i >= 153 && i <= 166) || i == 198 || i == 199;
    }

    public BcBands(Segment segment) {
        super(segment);
    }

    public int[] getBcByte() {
        return this.bcByte;
    }

    public int[] getBcCaseCount() {
        return this.bcCaseCount;
    }

    public int[] getBcCaseValue() {
        return this.bcCaseValue;
    }

    public int[] getBcClassRef() {
        return this.bcClassRef;
    }

    public int[] getBcDoubleRef() {
        return this.bcDoubleRef;
    }

    public int[] getBcFieldRef() {
        return this.bcFieldRef;
    }

    public int[] getBcFloatRef() {
        return this.bcFloatRef;
    }

    public int[] getBcIMethodRef() {
        return this.bcIMethodRef;
    }

    public int[] getBcInitRef() {
        return this.bcInitRef;
    }

    public int[] getBcIntRef() {
        return this.bcIntRef;
    }

    public int[] getBcLabel() {
        return this.bcLabel;
    }

    public int[] getBcLocal() {
        return this.bcLocal;
    }

    public int[] getBcLongRef() {
        return this.bcLongRef;
    }

    public int[] getBcMethodRef() {
        return this.bcMethodRef;
    }

    public int[] getBcShort() {
        return this.bcShort;
    }

    public int[] getBcStringRef() {
        return this.bcStringRef;
    }

    public int[] getBcSuperField() {
        return this.bcSuperField;
    }

    public int[] getBcSuperMethod() {
        return this.bcSuperMethod;
    }

    public int[] getBcThisField() {
        return this.bcThisField;
    }

    public int[] getBcThisMethod() {
        return this.bcThisMethod;
    }

    public byte[][][] getMethodByteCodePacked() {
        return this.methodByteCodePacked;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x0112, code lost:
    
        if (startsWithIf(r4) != false) goto L62;
     */
    /* JADX WARN: Failed to find 'out' block for switch in B:35:0x00f2. Please report as an issue. */
    /* JADX WARN: Failed to find 'out' block for switch in B:36:0x00f5. Please report as an issue. */
    /* JADX WARN: Failed to find 'out' block for switch in B:37:0x00f8. Please report as an issue. */
    /* JADX WARN: Failed to find 'out' block for switch in B:38:0x00fb. Please report as an issue. */
    /* JADX WARN: Failed to find 'out' block for switch in B:39:0x00fe. Please report as an issue. */
    /* JADX WARN: Removed duplicated region for block: B:64:0x0147 A[PHI: r10
      0x0147: PHI (r10v7 int) = (r10v4 int), (r10v8 int), (r10v4 int), (r10v4 int) binds: [B:36:0x00f5, B:61:0x0141, B:39:0x00fe, B:45:0x0112] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:68:0x0153  */
    @Override // org.apache.commons.compress.harmony.unpack200.BandSet
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void read(InputStream inputStream) throws IOException, Pack200Exception {
        AttributeLayout attributeLayout;
        int i;
        AttributeLayoutMap attributeDefinitionMap = this.segment.getAttrDefinitionBands().getAttributeDefinitionMap();
        int classCount = this.header.getClassCount();
        long[][] methodFlags = this.segment.getClassBands().getMethodFlags();
        AttributeLayout attributeLayout2 = attributeDefinitionMap.getAttributeLayout(AttributeLayout.ACC_ABSTRACT, 2);
        AttributeLayout attributeLayout3 = attributeDefinitionMap.getAttributeLayout(AttributeLayout.ACC_NATIVE, 2);
        this.methodByteCodePacked = new byte[classCount][][];
        ArrayList arrayList = new ArrayList();
        this.wideByteCodes = new ArrayList();
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        int i8 = 0;
        int i9 = 0;
        int i10 = 0;
        int i11 = 0;
        int i12 = 0;
        int i13 = 0;
        int i14 = 0;
        int i15 = 0;
        int i16 = 0;
        int i17 = 0;
        int i18 = 0;
        int i19 = 0;
        int i20 = 0;
        int i21 = 0;
        int i22 = 0;
        int i23 = 0;
        while (i3 < classCount) {
            int length = methodFlags[i3].length;
            int i24 = classCount;
            this.methodByteCodePacked[i3] = new byte[length][];
            int i25 = 0;
            while (i25 < length) {
                int i26 = i25;
                long[][] jArr = methodFlags;
                long j = methodFlags[i3][i26];
                if (attributeLayout2.matches(j) || attributeLayout3.matches(j)) {
                    attributeLayout = attributeLayout3;
                } else {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    while (true) {
                        byte read = (byte) (inputStream.read() & 255);
                        attributeLayout = attributeLayout3;
                        if (read != -1) {
                            byteArrayOutputStream.write(read);
                            attributeLayout3 = attributeLayout;
                        } else {
                            this.methodByteCodePacked[i3][i26] = byteArrayOutputStream.toByteArray();
                            byte[] bArr = this.methodByteCodePacked[i3][i26];
                            int length2 = bArr.length;
                            int length3 = bArr.length;
                            int[] iArr = new int[length3];
                            int i27 = 0;
                            while (i27 < length3) {
                                iArr[i27] = this.methodByteCodePacked[i3][i26][i27] & 255;
                                i27++;
                                length3 = length3;
                            }
                            int i28 = 0;
                            while (true) {
                                byte[] bArr2 = this.methodByteCodePacked[i3][i26];
                                if (i28 < bArr2.length) {
                                    int i29 = bArr2[i28] & 255;
                                    int i30 = i28;
                                    if (i29 != 132) {
                                        if (i29 != 192 && i29 != 193) {
                                            if (i29 == 196) {
                                                int i31 = i30 + 1;
                                                int i32 = bArr2[i31] & 255;
                                                i30 = i31;
                                                this.wideByteCodes.add(Integer.valueOf(i32));
                                                if (i32 == 132) {
                                                    i7++;
                                                    i6++;
                                                } else if (endsWithLoad(i32) || endsWithStore(i32) || i32 == 169) {
                                                    i7++;
                                                } else {
                                                    this.segment.log(2, "Found unhandled " + ByteCode.getByteCode(i32));
                                                }
                                            } else if (i29 != 197) {
                                                if (i29 == 253) {
                                                    i23++;
                                                } else if (i29 != 254) {
                                                    switch (i29) {
                                                        case 16:
                                                            i5++;
                                                            break;
                                                        case 17:
                                                            i6++;
                                                            break;
                                                        case 18:
                                                        case 19:
                                                            i12++;
                                                            break;
                                                        case 20:
                                                            i10++;
                                                            break;
                                                        default:
                                                            switch (i29) {
                                                                case 167:
                                                                case 168:
                                                                    i8++;
                                                                    break;
                                                                case 169:
                                                                    i7++;
                                                                    break;
                                                                case 170:
                                                                    arrayList.add(Boolean.TRUE);
                                                                    i4++;
                                                                    i8++;
                                                                    break;
                                                                case 171:
                                                                    arrayList.add(Boolean.FALSE);
                                                                    i4++;
                                                                    i8++;
                                                                    break;
                                                                default:
                                                                    switch (i29) {
                                                                        case 178:
                                                                        case 179:
                                                                        case 180:
                                                                        case 181:
                                                                            i14++;
                                                                            break;
                                                                        case 182:
                                                                        case 183:
                                                                        case 184:
                                                                            i15++;
                                                                            break;
                                                                        case 185:
                                                                            i16++;
                                                                            break;
                                                                        default:
                                                                            switch (i29) {
                                                                                case 187:
                                                                                case 189:
                                                                                    break;
                                                                                case 188:
                                                                                    break;
                                                                                default:
                                                                                    switch (i29) {
                                                                                        case 200:
                                                                                        case 201:
                                                                                            break;
                                                                                        case 202:
                                                                                        case 203:
                                                                                        case 204:
                                                                                        case 205:
                                                                                        case 209:
                                                                                        case 210:
                                                                                        case 211:
                                                                                        case 212:
                                                                                            i17++;
                                                                                            break;
                                                                                        case 206:
                                                                                        case 207:
                                                                                        case 208:
                                                                                        case 213:
                                                                                        case 214:
                                                                                        case 215:
                                                                                            i19++;
                                                                                            break;
                                                                                        case 216:
                                                                                        case 217:
                                                                                        case 218:
                                                                                        case 219:
                                                                                        case 223:
                                                                                        case 224:
                                                                                        case 225:
                                                                                        case 226:
                                                                                            i18++;
                                                                                            break;
                                                                                        case 220:
                                                                                        case 221:
                                                                                        case 222:
                                                                                        case 227:
                                                                                        case 228:
                                                                                        case 229:
                                                                                            i20++;
                                                                                            break;
                                                                                        case 230:
                                                                                        case 231:
                                                                                        case 232:
                                                                                            i21++;
                                                                                            break;
                                                                                        case 233:
                                                                                        case 236:
                                                                                            break;
                                                                                        case HebrewProber.FINAL_KAF /* 234 */:
                                                                                        case HebrewProber.FINAL_MEM /* 237 */:
                                                                                            i9++;
                                                                                            break;
                                                                                        case HebrewProber.NORMAL_KAF /* 235 */:
                                                                                        case HebrewProber.NORMAL_MEM /* 238 */:
                                                                                            i2++;
                                                                                            break;
                                                                                        case 239:
                                                                                            i11++;
                                                                                            break;
                                                                                        default:
                                                                                            if (!endsWithLoad(i29) && !endsWithStore(i29)) {
                                                                                                break;
                                                                                            }
                                                                                            i7++;
                                                                                            break;
                                                                                    }
                                                                            }
                                                                    }
                                                            }
                                                    }
                                                    i28 = i + 1;
                                                } else {
                                                    i22++;
                                                }
                                                i = i30;
                                                i28 = i + 1;
                                            } else {
                                                i5++;
                                            }
                                        }
                                        i13++;
                                    } else {
                                        i7++;
                                        i5++;
                                    }
                                    i = i30;
                                    i28 = i + 1;
                                }
                            }
                        }
                    }
                }
                i25 = i26 + 1;
                attributeLayout3 = attributeLayout;
                methodFlags = jArr;
            }
            i3++;
            classCount = i24;
            methodFlags = methodFlags;
        }
        this.bcCaseCount = decodeBandInt("bc_case_count", inputStream, Codec.UNSIGNED5, i4);
        int i33 = 0;
        for (int i34 = 0; i34 < this.bcCaseCount.length; i34++) {
            i33 = ((Boolean) arrayList.get(i34)).booleanValue() ? i33 + 1 : i33 + this.bcCaseCount[i34];
        }
        this.bcCaseValue = decodeBandInt("bc_case_value", inputStream, Codec.DELTA5, i33);
        for (int i35 = 0; i35 < i4; i35++) {
            i8 += this.bcCaseCount[i35];
        }
        this.bcByte = decodeBandInt("bc_byte", inputStream, Codec.BYTE1, i5);
        this.bcShort = decodeBandInt("bc_short", inputStream, Codec.DELTA5, i6);
        this.bcLocal = decodeBandInt("bc_local", inputStream, Codec.UNSIGNED5, i7);
        this.bcLabel = decodeBandInt("bc_label", inputStream, Codec.BRANCH5, i8);
        this.bcIntRef = decodeBandInt("bc_intref", inputStream, Codec.DELTA5, i9);
        this.bcFloatRef = decodeBandInt("bc_floatref", inputStream, Codec.DELTA5, i2);
        this.bcLongRef = decodeBandInt("bc_longref", inputStream, Codec.DELTA5, i10);
        this.bcDoubleRef = decodeBandInt("bc_doubleref", inputStream, Codec.DELTA5, i11);
        this.bcStringRef = decodeBandInt("bc_stringref", inputStream, Codec.DELTA5, i12);
        this.bcClassRef = decodeBandInt("bc_classref", inputStream, Codec.UNSIGNED5, i13);
        this.bcFieldRef = decodeBandInt("bc_fieldref", inputStream, Codec.DELTA5, i14);
        this.bcMethodRef = decodeBandInt("bc_methodref", inputStream, Codec.UNSIGNED5, i15);
        this.bcIMethodRef = decodeBandInt("bc_imethodref", inputStream, Codec.DELTA5, i16);
        this.bcThisField = decodeBandInt("bc_thisfield", inputStream, Codec.UNSIGNED5, i17);
        this.bcSuperField = decodeBandInt("bc_superfield", inputStream, Codec.UNSIGNED5, i18);
        this.bcThisMethod = decodeBandInt("bc_thismethod", inputStream, Codec.UNSIGNED5, i19);
        this.bcSuperMethod = decodeBandInt("bc_supermethod", inputStream, Codec.UNSIGNED5, i20);
        this.bcInitRef = decodeBandInt("bc_initref", inputStream, Codec.UNSIGNED5, i21);
        int i36 = i23;
        this.bcEscRef = decodeBandInt("bc_escref", inputStream, Codec.UNSIGNED5, i36);
        this.bcEscRefSize = decodeBandInt("bc_escrefsize", inputStream, Codec.UNSIGNED5, i36);
        this.bcEscSize = decodeBandInt("bc_escsize", inputStream, Codec.UNSIGNED5, i22);
        this.bcEscByte = decodeBandInt("bc_escbyte", inputStream, Codec.BYTE1, this.bcEscSize);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:45:0x0249  */
    /* JADX WARN: Type inference failed for: r30v2 */
    /* JADX WARN: Type inference failed for: r30v3 */
    /* JADX WARN: Type inference failed for: r30v4 */
    /* JADX WARN: Type inference failed for: r5v8 */
    /* JADX WARN: Type inference failed for: r5v9, types: [java.util.List] */
    @Override // org.apache.commons.compress.harmony.unpack200.BandSet
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void unpack() throws Pack200Exception {
        int i;
        Attribute[][] r30;
        String[][] strArr;
        AttributeLayout attributeLayout;
        int i2;
        List<Attribute> list;
        int classCount = this.header.getClassCount();
        long[][] methodFlags = this.segment.getClassBands().getMethodFlags();
        int[] codeMaxNALocals = this.segment.getClassBands().getCodeMaxNALocals();
        int[] codeMaxStack = this.segment.getClassBands().getCodeMaxStack();
        ArrayList<Attribute>[][] methodAttributes = this.segment.getClassBands().getMethodAttributes();
        String[][] methodDescr = this.segment.getClassBands().getMethodDescr();
        AttributeLayoutMap attributeDefinitionMap = this.segment.getAttrDefinitionBands().getAttributeDefinitionMap();
        AttributeLayout attributeLayout2 = attributeDefinitionMap.getAttributeLayout(AttributeLayout.ACC_ABSTRACT, 2);
        AttributeLayout attributeLayout3 = attributeDefinitionMap.getAttributeLayout(AttributeLayout.ACC_NATIVE, 2);
        AttributeLayout attributeLayout4 = attributeDefinitionMap.getAttributeLayout(AttributeLayout.ACC_STATIC, 2);
        int size = this.wideByteCodes.size();
        int[] iArr = new int[size];
        for (int i3 = 0; i3 < size; i3++) {
            iArr[i3] = this.wideByteCodes.get(i3).intValue();
        }
        OperandManager operandManager = new OperandManager(this.bcCaseCount, this.bcCaseValue, this.bcByte, this.bcShort, this.bcLocal, this.bcLabel, this.bcIntRef, this.bcFloatRef, this.bcLongRef, this.bcDoubleRef, this.bcStringRef, this.bcClassRef, this.bcFieldRef, this.bcMethodRef, this.bcIMethodRef, this.bcThisField, this.bcSuperField, this.bcThisMethod, this.bcSuperMethod, this.bcInitRef, iArr);
        operandManager.setSegment(this.segment);
        ArrayList<List<Attribute>> orderedCodeAttributes = this.segment.getClassBands().getOrderedCodeAttributes();
        int[] codeHandlerCount = this.segment.getClassBands().getCodeHandlerCount();
        int[][] codeHandlerStartP = this.segment.getClassBands().getCodeHandlerStartP();
        int[][] codeHandlerEndPO = this.segment.getClassBands().getCodeHandlerEndPO();
        int[][] codeHandlerCatchPO = this.segment.getClassBands().getCodeHandlerCatchPO();
        int[][] codeHandlerClassRCN = this.segment.getClassBands().getCodeHandlerClassRCN();
        boolean hasAllCodeFlags = this.segment.getSegmentHeader().getOptions().hasAllCodeFlags();
        boolean[] codeHasAttributes = this.segment.getClassBands().getCodeHasAttributes();
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        while (i4 < classCount) {
            int i7 = classCount;
            int length = methodFlags[i4].length;
            int[] iArr2 = codeMaxNALocals;
            int i8 = 0;
            while (i8 < length) {
                int i9 = i8;
                int[] iArr3 = codeMaxStack;
                long j = methodFlags[i4][i9];
                if (attributeLayout2.matches(j) || attributeLayout3.matches(j)) {
                    i = length;
                    r30 = methodAttributes;
                    strArr = methodDescr;
                    attributeLayout = attributeLayout4;
                    i2 = i4;
                    i5 = i5;
                    i6 = i6;
                } else {
                    int i10 = i5;
                    int i11 = iArr3[i10];
                    int i12 = iArr2[i10];
                    if (!attributeLayout4.matches(j)) {
                        i12++;
                    }
                    int countInvokeInterfaceArgs = i12 + SegmentUtils.countInvokeInterfaceArgs(methodDescr[i4][i9]);
                    String[] cpClass = this.segment.getCpBands().getCpClass();
                    operandManager.setCurrentClass(cpClass[this.segment.getClassBands().getClassThisInts()[i4]]);
                    operandManager.setSuperClass(cpClass[this.segment.getClassBands().getClassSuperInts()[i4]]);
                    ArrayList arrayList = new ArrayList();
                    i = length;
                    if (codeHandlerCount != null) {
                        int i13 = 0;
                        while (i13 < codeHandlerCount[i10]) {
                            int i14 = codeHandlerClassRCN[i10][i13] - 1;
                            int i15 = i13;
                            arrayList.add(new ExceptionTableEntry(codeHandlerStartP[i10][i15], codeHandlerEndPO[i10][i15], codeHandlerCatchPO[i10][i15], i14 != -1 ? this.segment.getCpBands().cpClassValue(i14) : null));
                            i13 = i15 + 1;
                            methodAttributes = methodAttributes;
                            methodDescr = methodDescr;
                            attributeLayout4 = attributeLayout4;
                        }
                    }
                    r30 = methodAttributes;
                    strArr = methodDescr;
                    attributeLayout = attributeLayout4;
                    int i16 = i4;
                    i2 = i16;
                    int i17 = i6;
                    CodeAttribute codeAttribute = new CodeAttribute(i11, countInvokeInterfaceArgs, this.methodByteCodePacked[i16][i9], this.segment, operandManager, arrayList);
                    Attribute[] r5 = r30[i2][i9];
                    int i18 = 0;
                    for (Attribute attribute : r5) {
                        if (!(attribute instanceof NewAttribute) || ((NewAttribute) attribute).getLayoutIndex() >= 15) {
                            break;
                        } else {
                            i18++;
                        }
                    }
                    r5.add(i18, codeAttribute);
                    codeAttribute.renumber(codeAttribute.byteCodeOffsets);
                    if (hasAllCodeFlags) {
                        list = orderedCodeAttributes.get(i10);
                    } else if (codeHasAttributes[i10]) {
                        list = orderedCodeAttributes.get(i17);
                        i6 = i17 + 1;
                        for (Attribute attribute2 : list) {
                            codeAttribute.addAttribute(attribute2);
                            if (attribute2.hasBCIRenumbering()) {
                                ((BCIRenumberedAttribute) attribute2).renumber(codeAttribute.byteCodeOffsets);
                            }
                        }
                        i5 = i10 + 1;
                    } else {
                        list = Collections.EMPTY_LIST;
                    }
                    i6 = i17;
                    while (r3.hasNext()) {
                    }
                    i5 = i10 + 1;
                }
                i8 = i9 + 1;
                i4 = i2;
                codeMaxStack = iArr3;
                length = i;
                methodAttributes = r30;
                methodDescr = strArr;
                attributeLayout4 = attributeLayout;
            }
            i4++;
            classCount = i7;
            codeMaxNALocals = iArr2;
            codeMaxStack = codeMaxStack;
        }
    }
}
