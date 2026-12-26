package org.apache.commons.compress.harmony.unpack200;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.compress.archivers.zip.ZipSplitReadOnlySeekableByteChannel$$ExternalSyntheticLambda5;
import org.apache.commons.compress.harmony.pack200.Codec;
import org.apache.commons.compress.harmony.pack200.Pack200Exception;
import org.apache.commons.compress.harmony.unpack200.bytecode.Attribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.CPClass;
import org.apache.commons.compress.harmony.unpack200.bytecode.CPUTF8;
import org.apache.commons.compress.harmony.unpack200.bytecode.ClassFileEntry;
import org.apache.commons.compress.harmony.unpack200.bytecode.ConstantValueAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.DeprecatedAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.EnclosingMethodAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.ExceptionsAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.LineNumberTableAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.LocalVariableTableAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.LocalVariableTypeTableAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.SignatureAttribute;
import org.apache.commons.compress.harmony.unpack200.bytecode.SourceFileAttribute;

/* loaded from: classes3.dex */
public class ClassBands extends BandSet {
    private final AttributeLayoutMap attrMap;
    private long[] classAccessFlags;
    private ArrayList<Attribute>[] classAttributes;
    private final int classCount;
    private int[] classFieldCount;
    private long[] classFlags;
    private int[][] classInterfacesInts;
    private int[] classMethodCount;
    private int[] classSuperInts;
    private String[] classThis;
    private int[] classThisInts;
    private int[] classVersionMajor;
    private int[] classVersionMinor;
    private List<Attribute>[] codeAttributes;
    private int[][] codeHandlerCatchPO;
    private int[][] codeHandlerClassRCN;
    private int[] codeHandlerCount;
    private int[][] codeHandlerEndPO;
    private int[][] codeHandlerStartP;
    private boolean[] codeHasAttributes;
    private int[] codeMaxNALocals;
    private int[] codeMaxStack;
    private final CpBands cpBands;
    private long[][] fieldAccessFlags;
    private ArrayList<Attribute>[][] fieldAttributes;
    private String[][] fieldDescr;
    private int[][] fieldDescrInts;
    private long[][] fieldFlags;
    private IcTuple[][] icLocal;
    private long[][] methodAccessFlags;
    private int[] methodAttrCalls;
    private ArrayList<Attribute>[][] methodAttributes;
    private String[][] methodDescr;
    private int[][] methodDescrInts;
    private long[][] methodFlags;
    private final SegmentOptions options;

    @Override // org.apache.commons.compress.harmony.unpack200.BandSet
    public void unpack() {
    }

    public ClassBands(Segment segment) {
        super(segment);
        this.attrMap = segment.getAttrDefinitionBands().getAttributeDefinitionMap();
        this.cpBands = segment.getCpBands();
        this.classCount = this.header.getClassCount();
        this.options = this.header.getOptions();
    }

    private int getCallCount(int[][] iArr, long[][] jArr, int i) {
        int i2 = 0;
        for (int[] iArr2 : iArr) {
            for (int i3 : iArr2) {
                i2 += this.attrMap.getAttributeLayout(i3, i).numBackwardsCallables();
            }
        }
        int i4 = 0;
        for (long[] jArr2 : jArr) {
            for (long j : jArr2) {
                i4 = (int) (j | i4);
            }
        }
        for (int i5 = 0; i5 < 26; i5++) {
            if (((1 << i5) & i4) != 0) {
                i2 += this.attrMap.getAttributeLayout(i5, i).numBackwardsCallables();
            }
        }
        return i2;
    }

    public ArrayList<Attribute>[] getClassAttributes() {
        return this.classAttributes;
    }

    public int[] getClassFieldCount() {
        return this.classFieldCount;
    }

    public long[] getClassFlags() {
        if (this.classAccessFlags == null) {
            int i = 0;
            long j = 32767;
            for (int i2 = 0; i2 < 16; i2++) {
                AttributeLayout attributeLayout = this.attrMap.getAttributeLayout(i2, 0);
                if (attributeLayout != null && !attributeLayout.isDefaultLayout()) {
                    j &= ~(1 << i2);
                }
            }
            this.classAccessFlags = new long[this.classFlags.length];
            while (true) {
                long[] jArr = this.classFlags;
                if (i >= jArr.length) {
                    break;
                }
                this.classAccessFlags[i] = jArr[i] & j;
                i++;
            }
        }
        return this.classAccessFlags;
    }

    public int[][] getClassInterfacesInts() {
        return this.classInterfacesInts;
    }

    public int[] getClassMethodCount() {
        return this.classMethodCount;
    }

    public int[] getClassSuperInts() {
        return this.classSuperInts;
    }

    public int[] getClassThisInts() {
        return this.classThisInts;
    }

    public int[] getClassVersionMajor() {
        return this.classVersionMajor;
    }

    public int[] getClassVersionMinor() {
        return this.classVersionMinor;
    }

    public int[][] getCodeHandlerCatchPO() {
        return this.codeHandlerCatchPO;
    }

    public int[][] getCodeHandlerClassRCN() {
        return this.codeHandlerClassRCN;
    }

    public int[] getCodeHandlerCount() {
        return this.codeHandlerCount;
    }

    public int[][] getCodeHandlerEndPO() {
        return this.codeHandlerEndPO;
    }

    public int[][] getCodeHandlerStartP() {
        return this.codeHandlerStartP;
    }

    public boolean[] getCodeHasAttributes() {
        return this.codeHasAttributes;
    }

    public int[] getCodeMaxNALocals() {
        return this.codeMaxNALocals;
    }

    public int[] getCodeMaxStack() {
        return this.codeMaxStack;
    }

    public ArrayList<Attribute>[][] getFieldAttributes() {
        return this.fieldAttributes;
    }

    public int[][] getFieldDescrInts() {
        return this.fieldDescrInts;
    }

    public long[][] getFieldFlags() {
        if (this.fieldAccessFlags == null) {
            long j = 32767;
            for (int i = 0; i < 16; i++) {
                AttributeLayout attributeLayout = this.attrMap.getAttributeLayout(i, 1);
                if (attributeLayout != null && !attributeLayout.isDefaultLayout()) {
                    j &= ~(1 << i);
                }
            }
            this.fieldAccessFlags = new long[this.fieldFlags.length][];
            int i2 = 0;
            while (true) {
                long[][] jArr = this.fieldFlags;
                if (i2 >= jArr.length) {
                    break;
                }
                this.fieldAccessFlags[i2] = new long[jArr[i2].length];
                int i3 = 0;
                while (true) {
                    long[] jArr2 = this.fieldFlags[i2];
                    if (i3 < jArr2.length) {
                        this.fieldAccessFlags[i2][i3] = jArr2[i3] & j;
                        i3++;
                    }
                }
                i2++;
            }
        }
        return this.fieldAccessFlags;
    }

    public IcTuple[][] getIcLocal() {
        return this.icLocal;
    }

    public ArrayList<Attribute>[][] getMethodAttributes() {
        return this.methodAttributes;
    }

    public String[][] getMethodDescr() {
        return this.methodDescr;
    }

    public int[][] getMethodDescrInts() {
        return this.methodDescrInts;
    }

    public long[][] getMethodFlags() {
        if (this.methodAccessFlags == null) {
            long j = 32767;
            for (int i = 0; i < 16; i++) {
                AttributeLayout attributeLayout = this.attrMap.getAttributeLayout(i, 2);
                if (attributeLayout != null && !attributeLayout.isDefaultLayout()) {
                    j &= ~(1 << i);
                }
            }
            this.methodAccessFlags = new long[this.methodFlags.length][];
            int i2 = 0;
            while (true) {
                long[][] jArr = this.methodFlags;
                if (i2 >= jArr.length) {
                    break;
                }
                this.methodAccessFlags[i2] = new long[jArr[i2].length];
                int i3 = 0;
                while (true) {
                    long[] jArr2 = this.methodFlags[i2];
                    if (i3 < jArr2.length) {
                        this.methodAccessFlags[i2][i3] = jArr2[i3] & j;
                        i3++;
                    }
                }
                i2++;
            }
        }
        return this.methodAccessFlags;
    }

    public ArrayList<List<Attribute>> getOrderedCodeAttributes() {
        Stream of;
        Stream map;
        Collector collection;
        Object collect;
        of = Stream.of((Object[]) this.codeAttributes);
        map = of.map(new Function() { // from class: org.apache.commons.compress.harmony.unpack200.ClassBands$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return new ArrayList((List) obj);
            }
        });
        collection = Collectors.toCollection(new ZipSplitReadOnlySeekableByteChannel$$ExternalSyntheticLambda5());
        collect = map.collect(collection);
        return (ArrayList) collect;
    }

    public long[] getRawClassFlags() {
        return this.classFlags;
    }

    private void parseClassAttrBands(InputStream inputStream) throws IOException, Pack200Exception {
        int i;
        AttributeLayout attributeLayout;
        AttributeLayout attributeLayout2;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        String str;
        String str2;
        int i11;
        int i12;
        int i13;
        ClassBands classBands = this;
        String[] cpUTF8 = classBands.cpBands.getCpUTF8();
        String[] cpClass = classBands.cpBands.getCpClass();
        ArrayList<Attribute>[] arrayListArr = new ArrayList[classBands.classCount];
        classBands.classAttributes = arrayListArr;
        Arrays.setAll(arrayListArr, new IntFunction() { // from class: org.apache.commons.compress.harmony.unpack200.ClassBands$$ExternalSyntheticLambda0
            @Override // java.util.function.IntFunction
            public final Object apply(int i14) {
                return ClassBands.lambda$parseClassAttrBands$0(i14);
            }
        });
        InputStream inputStream2 = inputStream;
        long[] parseFlags = classBands.parseFlags("class_flags", inputStream2, classBands.classCount, Codec.UNSIGNED5, classBands.options.hasClassFlagsHi());
        classBands.classFlags = parseFlags;
        int[] decodeBandInt = classBands.decodeBandInt("class_attr_calls", inputStream2, Codec.UNSIGNED5, classBands.getCallCount(classBands.decodeBandInt("class_attr_indexes", inputStream2, Codec.UNSIGNED5, classBands.decodeBandInt("class_attr_count", inputStream2, Codec.UNSIGNED5, SegmentUtils.countBit16(parseFlags))), new long[][]{classBands.classFlags}, 0));
        AttributeLayout attributeLayout3 = classBands.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_DEPRECATED, 0);
        AttributeLayout attributeLayout4 = classBands.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_SOURCE_FILE, 0);
        int[] decodeBandInt2 = classBands.decodeBandInt("class_SourceFile_RUN", inputStream2, Codec.UNSIGNED5, SegmentUtils.countMatches(classBands.classFlags, attributeLayout4));
        AttributeLayout attributeLayout5 = classBands.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_ENCLOSING_METHOD, 0);
        int countMatches = SegmentUtils.countMatches(classBands.classFlags, attributeLayout5);
        int[] decodeBandInt3 = classBands.decodeBandInt("class_EnclosingMethod_RC", inputStream2, Codec.UNSIGNED5, countMatches);
        int[] decodeBandInt4 = classBands.decodeBandInt("class_EnclosingMethod_RDN", inputStream2, Codec.UNSIGNED5, countMatches);
        AttributeLayout attributeLayout6 = classBands.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_SIGNATURE, 0);
        int[] decodeBandInt5 = classBands.decodeBandInt("class_Signature_RS", inputStream2, Codec.UNSIGNED5, SegmentUtils.countMatches(classBands.classFlags, attributeLayout6));
        int parseClassMetadataBands = classBands.parseClassMetadataBands(inputStream2, decodeBandInt);
        AttributeLayout attributeLayout7 = classBands.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_INNER_CLASSES, 0);
        int[] decodeBandInt6 = classBands.decodeBandInt("class_InnerClasses_N", inputStream2, Codec.UNSIGNED5, SegmentUtils.countMatches(classBands.classFlags, attributeLayout7));
        int[][] decodeBandInt7 = classBands.decodeBandInt("class_InnerClasses_RC", inputStream2, Codec.UNSIGNED5, decodeBandInt6);
        int[][] decodeBandInt8 = classBands.decodeBandInt("class_InnerClasses_F", inputStream2, Codec.UNSIGNED5, decodeBandInt6);
        int length = decodeBandInt8.length;
        int i14 = 0;
        int i15 = 0;
        while (i14 < length) {
            int i16 = i14;
            int[][] iArr = decodeBandInt7;
            for (int i17 : decodeBandInt8[i16]) {
                if (i17 != 0) {
                    i15++;
                }
            }
            i14 = i16 + 1;
            decodeBandInt7 = iArr;
        }
        int[][] iArr2 = decodeBandInt7;
        int[] decodeBandInt9 = classBands.decodeBandInt("class_InnerClasses_outer_RCN", inputStream2, Codec.UNSIGNED5, i15);
        int[] decodeBandInt10 = classBands.decodeBandInt("class_InnerClasses_name_RUN", inputStream2, Codec.UNSIGNED5, i15);
        AttributeLayout attributeLayout8 = classBands.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_CLASS_FILE_VERSION, 0);
        int countMatches2 = SegmentUtils.countMatches(classBands.classFlags, attributeLayout8);
        int[] decodeBandInt11 = classBands.decodeBandInt("class_file_version_minor_H", inputStream2, Codec.UNSIGNED5, countMatches2);
        int[] decodeBandInt12 = classBands.decodeBandInt("class_file_version_major_H", inputStream2, Codec.UNSIGNED5, countMatches2);
        if (countMatches2 > 0) {
            int i18 = classBands.classCount;
            classBands.classVersionMajor = new int[i18];
            classBands.classVersionMinor = new int[i18];
        }
        int defaultClassMajorVersion = classBands.header.getDefaultClassMajorVersion();
        int defaultClassMinorVersion = classBands.header.getDefaultClassMinorVersion();
        int i19 = classBands.options.hasClassFlagsHi() ? 62 : 31;
        int i20 = i19 + 1;
        AttributeLayout[] attributeLayoutArr = new AttributeLayout[i20];
        int[] iArr3 = new int[i20];
        List[] listArr = new List[i20];
        int i21 = 0;
        while (i21 < i19) {
            int i22 = i19;
            int[] iArr4 = decodeBandInt4;
            AttributeLayout attributeLayout9 = classBands.attrMap.getAttributeLayout(i21, 0);
            if (attributeLayout9 != null && !attributeLayout9.isDefaultLayout()) {
                attributeLayoutArr[i21] = attributeLayout9;
                iArr3[i21] = SegmentUtils.countMatches(classBands.classFlags, attributeLayout9);
            }
            i21++;
            i19 = i22;
            decodeBandInt4 = iArr4;
        }
        int[] iArr5 = decodeBandInt4;
        int i23 = 0;
        while (i23 < i20) {
            if (iArr3[i23] > 0) {
                NewAttributeBands attributeBands = classBands.attrMap.getAttributeBands(attributeLayoutArr[i23]);
                listArr[i23] = attributeBands.parseAttributes(inputStream2, iArr3[i23]);
                int numBackwardsCallables = attributeLayoutArr[i23].numBackwardsCallables();
                if (numBackwardsCallables > 0) {
                    int[] iArr6 = new int[numBackwardsCallables];
                    i13 = i23;
                    System.arraycopy(decodeBandInt, parseClassMetadataBands, iArr6, 0, numBackwardsCallables);
                    attributeBands.setBackwardsCalls(iArr6);
                    parseClassMetadataBands += numBackwardsCallables;
                    i23 = i13 + 1;
                    inputStream2 = inputStream;
                }
            }
            i13 = i23;
            i23 = i13 + 1;
            inputStream2 = inputStream;
        }
        classBands.icLocal = new IcTuple[classBands.classCount][];
        int i24 = 0;
        int i25 = 0;
        int i26 = 0;
        int i27 = 0;
        int i28 = 0;
        int i29 = 0;
        int i30 = 0;
        while (i26 < classBands.classCount) {
            int i31 = i28;
            int[] iArr7 = decodeBandInt3;
            long j = classBands.classFlags[i26];
            if (attributeLayout3.matches(j)) {
                i = i25;
                classBands.classAttributes[i26].add(new DeprecatedAttribute());
            } else {
                i = i25;
            }
            if (attributeLayout4.matches(j)) {
                attributeLayout = attributeLayout3;
                ClassFileEntry value = attributeLayout4.getValue(decodeBandInt2[i24], classBands.cpBands.getConstantPool());
                if (value == null) {
                    String str3 = classBands.classThis[i26];
                    String substring = str3.substring(str3.lastIndexOf(47) + 1);
                    String substring2 = substring.substring(substring.lastIndexOf(46) + 1);
                    char[] charArray = substring2.toCharArray();
                    attributeLayout2 = attributeLayout4;
                    int i32 = 0;
                    while (true) {
                        if (i32 >= charArray.length) {
                            i32 = -1;
                            break;
                        }
                        char[] cArr = charArray;
                        if (charArray[i32] <= '-') {
                            break;
                        }
                        i32++;
                        charArray = cArr;
                    }
                    if (i32 > -1) {
                        substring2 = substring2.substring(0, i32);
                    }
                    value = classBands.cpBands.cpUTF8Value(substring2 + ".java", true);
                } else {
                    attributeLayout2 = attributeLayout4;
                }
                classBands.classAttributes[i26].add(new SourceFileAttribute((CPUTF8) value));
                i2 = i24 + 1;
            } else {
                attributeLayout = attributeLayout3;
                attributeLayout2 = attributeLayout4;
                i2 = i24;
            }
            if (attributeLayout5.matches(j)) {
                CPClass cpClassValue = classBands.cpBands.cpClassValue(iArr7[i]);
                int i33 = iArr5[i];
                i3 = i2;
                classBands.classAttributes[i26].add(new EnclosingMethodAttribute(cpClassValue, i33 != 0 ? classBands.cpBands.cpNameAndTypeValue(i33 - 1) : null));
                i4 = i + 1;
            } else {
                i3 = i2;
                i4 = i;
            }
            if (attributeLayout6.matches(j)) {
                i5 = i4;
                classBands.classAttributes[i26].add(new SignatureAttribute((CPUTF8) attributeLayout6.getValue(decodeBandInt5[i27], classBands.cpBands.getConstantPool())));
                i27++;
            } else {
                i5 = i4;
            }
            if (attributeLayout7.matches(j)) {
                classBands.icLocal[i26] = new IcTuple[decodeBandInt6[i31]];
                int i34 = 0;
                while (i34 < classBands.icLocal[i26].length) {
                    int i35 = iArr2[i31][i34];
                    String str4 = cpClass[i35];
                    int i36 = decodeBandInt8[i31][i34];
                    if (i36 != 0) {
                        int i37 = decodeBandInt9[i30];
                        int i38 = decodeBandInt10[i30];
                        i30++;
                        i8 = i34;
                        i11 = i37;
                        i12 = i38;
                        str = cpClass[i37];
                        str2 = cpUTF8[i38];
                        i9 = i5;
                    } else {
                        i8 = i34;
                        IcTuple[] icTuples = classBands.segment.getIcBands().getIcTuples();
                        i9 = i5;
                        int length2 = icTuples.length;
                        int i39 = 0;
                        while (i39 < length2) {
                            IcTuple icTuple = icTuples[i39];
                            int i40 = i39;
                            if (icTuple.getC().equals(str4)) {
                                i36 = icTuple.getF();
                                str = icTuple.getC2();
                                str2 = icTuple.getN();
                                i11 = -1;
                                i12 = -1;
                            } else {
                                i39 = i40 + 1;
                            }
                        }
                        i10 = i36;
                        str = null;
                        str2 = null;
                        i11 = -1;
                        i12 = -1;
                        classBands.icLocal[i26][i8] = new IcTuple(str4, i10, str, str2, i35, i11, i12, i8);
                        i34 = i8 + 1;
                        i5 = i9;
                    }
                    i10 = i36;
                    classBands.icLocal[i26][i8] = new IcTuple(str4, i10, str, str2, i35, i11, i12, i8);
                    i34 = i8 + 1;
                    i5 = i9;
                }
                i6 = i5;
                i7 = i31 + 1;
            } else {
                i6 = i5;
                i7 = i31;
            }
            if (attributeLayout8.matches(j)) {
                classBands.classVersionMajor[i26] = decodeBandInt12[i29];
                classBands.classVersionMinor[i26] = decodeBandInt11[i29];
                i29++;
            } else {
                int[] iArr8 = classBands.classVersionMajor;
                if (iArr8 != null) {
                    iArr8[i26] = defaultClassMajorVersion;
                    classBands.classVersionMinor[i26] = defaultClassMinorVersion;
                }
            }
            int i41 = 0;
            while (i41 < i20) {
                AttributeLayout attributeLayout10 = attributeLayoutArr[i41];
                if (attributeLayout10 != null && attributeLayout10.matches(j)) {
                    classBands.classAttributes[i26].add(listArr[i41].get(0));
                    listArr[i41].remove(0);
                }
                i41++;
                classBands = this;
            }
            i26++;
            classBands = this;
            i28 = i7;
            decodeBandInt3 = iArr7;
            i25 = i6;
            attributeLayout3 = attributeLayout;
            attributeLayout4 = attributeLayout2;
            i24 = i3;
        }
    }

    static /* synthetic */ ArrayList lambda$parseClassAttrBands$0(int i) {
        return new ArrayList();
    }

    private int parseClassMetadataBands(InputStream inputStream, int[] iArr) throws Pack200Exception, IOException {
        int i;
        String[] strArr = {"RVA", "RIA"};
        int i2 = 0;
        AttributeLayout attributeLayout = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_RUNTIME_VISIBLE_ANNOTATIONS, 0);
        AttributeLayout attributeLayout2 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_RUNTIME_INVISIBLE_ANNOTATIONS, 0);
        int countMatches = SegmentUtils.countMatches(this.classFlags, attributeLayout);
        int countMatches2 = SegmentUtils.countMatches(this.classFlags, attributeLayout2);
        int[] iArr2 = {countMatches, countMatches2};
        int[] iArr3 = {0, 0};
        if (countMatches > 0) {
            iArr3[0] = iArr[0];
            if (countMatches2 > 0) {
                iArr3[1] = iArr[1];
                i = 2;
            }
            i = 1;
        } else if (countMatches2 > 0) {
            iArr3[1] = iArr[0];
            i = 1;
        } else {
            i = 0;
        }
        MetadataBandGroup[] parseMetadata = parseMetadata(inputStream, strArr, iArr2, iArr3, "class");
        List<Attribute> attributes = parseMetadata[0].getAttributes();
        List<Attribute> attributes2 = parseMetadata[1].getAttributes();
        int i3 = 0;
        int i4 = 0;
        while (true) {
            long[] jArr = this.classFlags;
            if (i2 >= jArr.length) {
                return i;
            }
            if (attributeLayout.matches(jArr[i2])) {
                this.classAttributes[i2].add(attributes.get(i3));
                i3++;
            }
            if (attributeLayout2.matches(this.classFlags[i2])) {
                this.classAttributes[i2].add(attributes2.get(i4));
                i4++;
            }
            i2++;
        }
    }

    private void parseCodeAttrBands(InputStream inputStream, int i) throws IOException, Pack200Exception {
        int i2;
        int i3;
        int i4;
        long[] jArr;
        InputStream inputStream2 = inputStream;
        long[] parseFlags = parseFlags("code_flags", inputStream2, i, Codec.UNSIGNED5, this.segment.getSegmentHeader().getOptions().hasCodeFlagsHi());
        int i5 = 0;
        for (int[] iArr : decodeBandInt("code_attr_indexes", inputStream2, Codec.UNSIGNED5, decodeBandInt("code_attr_count", inputStream2, Codec.UNSIGNED5, SegmentUtils.countBit16(parseFlags)))) {
            for (int i6 : iArr) {
                i5 += this.attrMap.getAttributeLayout(i6, 3).numBackwardsCallables();
            }
        }
        int[] decodeBandInt = decodeBandInt("code_attr_calls", inputStream2, Codec.UNSIGNED5, i5);
        AttributeLayout attributeLayout = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_LINE_NUMBER_TABLE, 3);
        int[] decodeBandInt2 = decodeBandInt("code_LineNumberTable_N", inputStream2, Codec.UNSIGNED5, SegmentUtils.countMatches(parseFlags, attributeLayout));
        int[][] decodeBandInt3 = decodeBandInt("code_LineNumberTable_bci_P", inputStream2, Codec.BCI5, decodeBandInt2);
        int[][] decodeBandInt4 = decodeBandInt("code_LineNumberTable_line", inputStream2, Codec.UNSIGNED5, decodeBandInt2);
        AttributeLayout attributeLayout2 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_LOCAL_VARIABLE_TABLE, 3);
        AttributeLayout attributeLayout3 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_LOCAL_VARIABLE_TYPE_TABLE, 3);
        int[] decodeBandInt5 = decodeBandInt("code_LocalVariableTable_N", inputStream2, Codec.UNSIGNED5, SegmentUtils.countMatches(parseFlags, attributeLayout2));
        int[][] decodeBandInt6 = decodeBandInt("code_LocalVariableTable_bci_P", inputStream2, Codec.BCI5, decodeBandInt5);
        int[][] decodeBandInt7 = decodeBandInt("code_LocalVariableTable_span_O", inputStream2, Codec.BRANCH5, decodeBandInt5);
        CPUTF8[][] parseCPUTF8References = parseCPUTF8References("code_LocalVariableTable_name_RU", inputStream2, Codec.UNSIGNED5, decodeBandInt5);
        CPUTF8[][] parseCPSignatureReferences = parseCPSignatureReferences("code_LocalVariableTable_type_RS", inputStream2, Codec.UNSIGNED5, decodeBandInt5);
        int[][] decodeBandInt8 = decodeBandInt("code_LocalVariableTable_slot", inputStream2, Codec.UNSIGNED5, decodeBandInt5);
        int[] decodeBandInt9 = decodeBandInt("code_LocalVariableTypeTable_N", inputStream2, Codec.UNSIGNED5, SegmentUtils.countMatches(parseFlags, attributeLayout3));
        int[][] decodeBandInt10 = decodeBandInt("code_LocalVariableTypeTable_bci_P", inputStream2, Codec.BCI5, decodeBandInt9);
        int[][] decodeBandInt11 = decodeBandInt("code_LocalVariableTypeTable_span_O", inputStream2, Codec.BRANCH5, decodeBandInt9);
        CPUTF8[][] parseCPUTF8References2 = parseCPUTF8References("code_LocalVariableTypeTable_name_RU", inputStream2, Codec.UNSIGNED5, decodeBandInt9);
        CPUTF8[][] parseCPSignatureReferences2 = parseCPSignatureReferences("code_LocalVariableTypeTable_type_RS", inputStream2, Codec.UNSIGNED5, decodeBandInt9);
        int[][] decodeBandInt12 = decodeBandInt("code_LocalVariableTypeTable_slot", inputStream2, Codec.UNSIGNED5, decodeBandInt9);
        int i7 = this.options.hasCodeFlagsHi() ? 62 : 31;
        int i8 = i7 + 1;
        AttributeLayout[] attributeLayoutArr = new AttributeLayout[i8];
        int[] iArr2 = new int[i8];
        List[] listArr = new List[i8];
        int i9 = 0;
        while (i9 < i7) {
            int[][] iArr3 = decodeBandInt3;
            CPUTF8[][] cputf8Arr = parseCPSignatureReferences;
            AttributeLayout attributeLayout4 = this.attrMap.getAttributeLayout(i9, 3);
            if (attributeLayout4 != null && !attributeLayout4.isDefaultLayout()) {
                attributeLayoutArr[i9] = attributeLayout4;
                iArr2[i9] = SegmentUtils.countMatches(parseFlags, attributeLayout4);
            }
            i9++;
            decodeBandInt3 = iArr3;
            parseCPSignatureReferences = cputf8Arr;
        }
        int[][] iArr4 = decodeBandInt3;
        CPUTF8[][] cputf8Arr2 = parseCPSignatureReferences;
        int i10 = 0;
        int i11 = 0;
        while (i10 < i8) {
            if (iArr2[i10] > 0) {
                NewAttributeBands attributeBands = this.attrMap.getAttributeBands(attributeLayoutArr[i10]);
                listArr[i10] = attributeBands.parseAttributes(inputStream2, iArr2[i10]);
                int numBackwardsCallables = attributeLayoutArr[i10].numBackwardsCallables();
                if (numBackwardsCallables > 0) {
                    jArr = parseFlags;
                    int[] iArr5 = new int[numBackwardsCallables];
                    System.arraycopy(decodeBandInt, i11, iArr5, 0, numBackwardsCallables);
                    attributeBands.setBackwardsCalls(iArr5);
                    i11 += numBackwardsCallables;
                    i10++;
                    inputStream2 = inputStream;
                    parseFlags = jArr;
                }
            }
            jArr = parseFlags;
            i10++;
            inputStream2 = inputStream;
            parseFlags = jArr;
        }
        long[] jArr2 = parseFlags;
        int i12 = 0;
        int i13 = 0;
        int i14 = 0;
        int i15 = 0;
        while (i13 < i) {
            int i16 = i12;
            int i17 = i13;
            if (attributeLayout.matches(jArr2[i17])) {
                i2 = i14;
                this.codeAttributes[i17].add(new LineNumberTableAttribute(decodeBandInt2[i16], iArr4[i16], decodeBandInt4[i16]));
                i3 = i16 + 1;
            } else {
                i2 = i14;
                i3 = i16;
            }
            if (attributeLayout2.matches(jArr2[i17])) {
                i4 = i2 + 1;
                this.codeAttributes[i17].add(new LocalVariableTableAttribute(decodeBandInt5[i2], decodeBandInt6[i2], decodeBandInt7[i2], parseCPUTF8References[i2], cputf8Arr2[i2], decodeBandInt8[i2]));
            } else {
                i4 = i2;
            }
            int i18 = i3;
            if (attributeLayout3.matches(jArr2[i17])) {
                LocalVariableTypeTableAttribute localVariableTypeTableAttribute = new LocalVariableTypeTableAttribute(decodeBandInt9[i15], decodeBandInt10[i15], decodeBandInt11[i15], parseCPUTF8References2[i15], parseCPSignatureReferences2[i15], decodeBandInt12[i15]);
                i15++;
                this.codeAttributes[i17].add(localVariableTypeTableAttribute);
            }
            int i19 = 0;
            while (i19 < i8) {
                AttributeLayout attributeLayout5 = attributeLayoutArr[i19];
                int i20 = i19;
                int i21 = i4;
                if (attributeLayout5 != null && attributeLayout5.matches(jArr2[i17])) {
                    this.codeAttributes[i17].add(listArr[i20].get(0));
                    listArr[i20].remove(0);
                }
                i19 = i20 + 1;
                i4 = i21;
            }
            i13 = i17 + 1;
            i12 = i18;
            i14 = i4;
        }
    }

    private void parseCodeBands(InputStream inputStream) throws Pack200Exception, IOException {
        int countMatches = SegmentUtils.countMatches(this.methodFlags, this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_CODE, 2));
        int[] decodeBandInt = decodeBandInt("code_headers", inputStream, Codec.BYTE1, countMatches);
        boolean hasAllCodeFlags = this.segment.getSegmentHeader().getOptions().hasAllCodeFlags();
        if (!hasAllCodeFlags) {
            this.codeHasAttributes = new boolean[countMatches];
        }
        int i = 0;
        for (int i2 = 0; i2 < countMatches; i2++) {
            if (decodeBandInt[i2] == 0) {
                i++;
                if (!hasAllCodeFlags) {
                    this.codeHasAttributes[i2] = true;
                }
            }
        }
        int[] decodeBandInt2 = decodeBandInt("code_max_stack", inputStream, Codec.UNSIGNED5, i);
        int[] decodeBandInt3 = decodeBandInt("code_max_na_locals", inputStream, Codec.UNSIGNED5, i);
        int[] decodeBandInt4 = decodeBandInt("code_handler_count", inputStream, Codec.UNSIGNED5, i);
        this.codeMaxStack = new int[countMatches];
        this.codeMaxNALocals = new int[countMatches];
        this.codeHandlerCount = new int[countMatches];
        int i3 = 0;
        for (int i4 = 0; i4 < countMatches; i4++) {
            int i5 = decodeBandInt[i4] & 255;
            if (i5 < 0) {
                throw new IllegalStateException("Shouldn't get here");
            }
            if (i5 == 0) {
                this.codeMaxStack[i4] = decodeBandInt2[i3];
                this.codeMaxNALocals[i4] = decodeBandInt3[i3];
                this.codeHandlerCount[i4] = decodeBandInt4[i3];
                i3++;
            } else if (i5 <= 144) {
                int i6 = i5 - 1;
                this.codeMaxStack[i4] = i6 % 12;
                this.codeMaxNALocals[i4] = i6 / 12;
                this.codeHandlerCount[i4] = 0;
            } else if (i5 <= 208) {
                int i7 = i5 - 145;
                this.codeMaxStack[i4] = i7 % 8;
                this.codeMaxNALocals[i4] = i7 / 8;
                this.codeHandlerCount[i4] = 1;
            } else if (i5 <= 255) {
                int i8 = i5 - 209;
                this.codeMaxStack[i4] = i8 % 7;
                this.codeMaxNALocals[i4] = i8 / 7;
                this.codeHandlerCount[i4] = 2;
            } else {
                throw new IllegalStateException("Shouldn't get here either");
            }
        }
        this.codeHandlerStartP = decodeBandInt("code_handler_start_P", inputStream, Codec.BCI5, this.codeHandlerCount);
        this.codeHandlerEndPO = decodeBandInt("code_handler_end_PO", inputStream, Codec.BRANCH5, this.codeHandlerCount);
        this.codeHandlerCatchPO = decodeBandInt("code_handler_catch_PO", inputStream, Codec.BRANCH5, this.codeHandlerCount);
        this.codeHandlerClassRCN = decodeBandInt("code_handler_class_RCN", inputStream, Codec.UNSIGNED5, this.codeHandlerCount);
        if (!hasAllCodeFlags) {
            countMatches = i;
        }
        List<Attribute>[] listArr = new List[countMatches];
        this.codeAttributes = listArr;
        Arrays.setAll(listArr, new IntFunction() { // from class: org.apache.commons.compress.harmony.unpack200.ClassBands$$ExternalSyntheticLambda1
            @Override // java.util.function.IntFunction
            public final Object apply(int i9) {
                return ClassBands.lambda$parseCodeBands$1(i9);
            }
        });
        parseCodeAttrBands(inputStream, countMatches);
    }

    static /* synthetic */ List lambda$parseCodeBands$1(int i) {
        return new ArrayList();
    }

    private void parseFieldAttrBands(InputStream inputStream) throws IOException, Pack200Exception {
        int i;
        int[] iArr;
        AttributeLayout attributeLayout;
        long[][] parseFlags = parseFlags("field_flags", inputStream, this.classFieldCount, Codec.UNSIGNED5, this.options.hasFieldFlagsHi());
        this.fieldFlags = parseFlags;
        int[] decodeBandInt = decodeBandInt("field_attr_calls", inputStream, Codec.UNSIGNED5, getCallCount(decodeBandInt("field_attr_indexes", inputStream, Codec.UNSIGNED5, decodeBandInt("field_attr_count", inputStream, Codec.UNSIGNED5, SegmentUtils.countBit16(parseFlags))), this.fieldFlags, 1));
        this.fieldAttributes = new ArrayList[this.classCount][];
        for (int i2 = 0; i2 < this.classCount; i2++) {
            this.fieldAttributes[i2] = new ArrayList[this.fieldFlags[i2].length];
            for (int i3 = 0; i3 < this.fieldFlags[i2].length; i3++) {
                this.fieldAttributes[i2][i3] = new ArrayList<>();
            }
        }
        AttributeLayout attributeLayout2 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_CONSTANT_VALUE, 1);
        int[] decodeBandInt2 = decodeBandInt("field_ConstantValue_KQ", inputStream, Codec.UNSIGNED5, SegmentUtils.countMatches(this.fieldFlags, attributeLayout2));
        AttributeLayout attributeLayout3 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_SIGNATURE, 1);
        int[] decodeBandInt3 = decodeBandInt("field_Signature_RS", inputStream, Codec.UNSIGNED5, SegmentUtils.countMatches(this.fieldFlags, attributeLayout3));
        AttributeLayout attributeLayout4 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_DEPRECATED, 1);
        int i4 = 0;
        int i5 = 0;
        for (int i6 = 0; i6 < this.classCount; i6++) {
            int i7 = 0;
            while (true) {
                long[] jArr = this.fieldFlags[i6];
                if (i7 < jArr.length) {
                    long j = jArr[i7];
                    if (attributeLayout4.matches(j)) {
                        this.fieldAttributes[i6][i7].add(new DeprecatedAttribute());
                    }
                    if (attributeLayout2.matches(j)) {
                        iArr = decodeBandInt3;
                        attributeLayout = attributeLayout4;
                        long j2 = decodeBandInt2[i4];
                        String str = this.fieldDescr[i6][i7];
                        String substring = str.substring(str.indexOf(58) + 1);
                        if (substring.equals("B") || substring.equals("S") || substring.equals("C") || substring.equals("Z")) {
                            substring = "I";
                        }
                        this.fieldAttributes[i6][i7].add(new ConstantValueAttribute(attributeLayout2.getValue(j2, substring, this.cpBands.getConstantPool())));
                        i4++;
                    } else {
                        iArr = decodeBandInt3;
                        attributeLayout = attributeLayout4;
                    }
                    if (attributeLayout3.matches(j)) {
                        long j3 = iArr[i5];
                        String str2 = this.fieldDescr[i6][i7];
                        this.fieldAttributes[i6][i7].add(new SignatureAttribute((CPUTF8) attributeLayout3.getValue(j3, str2.substring(str2.indexOf(58) + 1), this.cpBands.getConstantPool())));
                        i5++;
                    }
                    i7++;
                    decodeBandInt3 = iArr;
                    attributeLayout4 = attributeLayout;
                }
            }
        }
        int parseFieldMetadataBands = parseFieldMetadataBands(inputStream, decodeBandInt);
        int i8 = this.options.hasFieldFlagsHi() ? 62 : 31;
        int i9 = i8 + 1;
        AttributeLayout[] attributeLayoutArr = new AttributeLayout[i9];
        int[] iArr2 = new int[i9];
        List[] listArr = new List[i9];
        for (int i10 = 0; i10 < i8; i10++) {
            AttributeLayout attributeLayout5 = this.attrMap.getAttributeLayout(i10, 1);
            if (attributeLayout5 != null && !attributeLayout5.isDefaultLayout()) {
                attributeLayoutArr[i10] = attributeLayout5;
                iArr2[i10] = SegmentUtils.countMatches(this.fieldFlags, attributeLayout5);
            }
        }
        for (int i11 = 0; i11 < i9; i11++) {
            if (iArr2[i11] > 0) {
                NewAttributeBands attributeBands = this.attrMap.getAttributeBands(attributeLayoutArr[i11]);
                listArr[i11] = attributeBands.parseAttributes(inputStream, iArr2[i11]);
                int numBackwardsCallables = attributeLayoutArr[i11].numBackwardsCallables();
                if (numBackwardsCallables > 0) {
                    int[] iArr3 = new int[numBackwardsCallables];
                    System.arraycopy(decodeBandInt, parseFieldMetadataBands, iArr3, 0, numBackwardsCallables);
                    attributeBands.setBackwardsCalls(iArr3);
                    parseFieldMetadataBands += numBackwardsCallables;
                }
            }
        }
        for (int i12 = 0; i12 < this.classCount; i12++) {
            int i13 = 0;
            while (true) {
                long[] jArr2 = this.fieldFlags[i12];
                if (i13 < jArr2.length) {
                    long j4 = jArr2[i13];
                    int i14 = 0;
                    for (int i15 = 0; i15 < i9; i15++) {
                        AttributeLayout attributeLayout6 = attributeLayoutArr[i15];
                        if (attributeLayout6 != null && attributeLayout6.matches(j4)) {
                            if (attributeLayoutArr[i15].getIndex() < 15) {
                                i = 0;
                                this.fieldAttributes[i12][i13].add(i14, listArr[i15].get(0));
                                i14++;
                            } else {
                                i = 0;
                                this.fieldAttributes[i12][i13].add(listArr[i15].get(0));
                            }
                            listArr[i15].remove(i);
                        }
                    }
                    i13++;
                }
            }
        }
    }

    private void parseFieldBands(InputStream inputStream) throws IOException, Pack200Exception {
        int[][] decodeBandInt = decodeBandInt("field_descr", inputStream, Codec.DELTA5, this.classFieldCount);
        this.fieldDescrInts = decodeBandInt;
        this.fieldDescr = getReferences(decodeBandInt, this.cpBands.getCpDescriptor());
        parseFieldAttrBands(inputStream);
    }

    private int parseFieldMetadataBands(InputStream inputStream, int[] iArr) throws Pack200Exception, IOException {
        int i;
        String[] strArr = {"RVA", "RIA"};
        AttributeLayout attributeLayout = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_RUNTIME_VISIBLE_ANNOTATIONS, 1);
        AttributeLayout attributeLayout2 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_RUNTIME_INVISIBLE_ANNOTATIONS, 1);
        int countMatches = SegmentUtils.countMatches(this.fieldFlags, attributeLayout);
        int countMatches2 = SegmentUtils.countMatches(this.fieldFlags, attributeLayout2);
        int[] iArr2 = {countMatches, countMatches2};
        int[] iArr3 = {0, 0};
        if (countMatches > 0) {
            iArr3[0] = iArr[0];
            if (countMatches2 > 0) {
                iArr3[1] = iArr[1];
                i = 2;
            }
            i = 1;
        } else if (countMatches2 > 0) {
            iArr3[1] = iArr[0];
            i = 1;
        } else {
            i = 0;
        }
        MetadataBandGroup[] parseMetadata = parseMetadata(inputStream, strArr, iArr2, iArr3, "field");
        List<Attribute> attributes = parseMetadata[0].getAttributes();
        List<Attribute> attributes2 = parseMetadata[1].getAttributes();
        int i2 = 0;
        int i3 = 0;
        for (int i4 = 0; i4 < this.fieldFlags.length; i4++) {
            int i5 = 0;
            while (true) {
                long[] jArr = this.fieldFlags[i4];
                if (i5 < jArr.length) {
                    if (attributeLayout.matches(jArr[i5])) {
                        this.fieldAttributes[i4][i5].add(attributes.get(i2));
                        i2++;
                    }
                    if (attributeLayout2.matches(this.fieldFlags[i4][i5])) {
                        this.fieldAttributes[i4][i5].add(attributes2.get(i3));
                        i3++;
                    }
                    i5++;
                }
            }
        }
        return i;
    }

    private MetadataBandGroup[] parseMetadata(InputStream inputStream, String[] strArr, int[] iArr, int[] iArr2, String str) throws IOException, Pack200Exception {
        int i;
        InputStream inputStream2 = inputStream;
        String[] strArr2 = strArr;
        MetadataBandGroup[] metadataBandGroupArr = new MetadataBandGroup[strArr2.length];
        int i2 = 0;
        while (i2 < strArr2.length) {
            metadataBandGroupArr[i2] = new MetadataBandGroup(strArr2[i2], this.cpBands);
            String str2 = strArr2[i2];
            if (str2.indexOf(80) >= 0) {
                metadataBandGroupArr[i2].param_NB = decodeBandInt(str + "_" + str2 + "_param_NB", inputStream2, Codec.BYTE1, iArr[i2]);
            }
            if (!str2.equals("AD")) {
                metadataBandGroupArr[i2].anno_N = decodeBandInt(str + "_" + str2 + "_anno_N", inputStream2, Codec.UNSIGNED5, iArr[i2]);
                metadataBandGroupArr[i2].type_RS = parseCPSignatureReferences(str + "_" + str2 + "_type_RS", inputStream2, Codec.UNSIGNED5, metadataBandGroupArr[i2].anno_N);
                metadataBandGroupArr[i2].pair_N = decodeBandInt(str + "_" + str2 + "_pair_N", inputStream2, Codec.UNSIGNED5, metadataBandGroupArr[i2].anno_N);
                i = 0;
                for (int[] iArr3 : metadataBandGroupArr[i2].pair_N) {
                    for (int i3 : iArr3) {
                        i += i3;
                    }
                }
                metadataBandGroupArr[i2].name_RU = parseCPUTF8References(str + "_" + str2 + "_name_RU", inputStream2, Codec.UNSIGNED5, i);
            } else {
                i = iArr[i2];
            }
            metadataBandGroupArr[i2].T = decodeBandInt(str + "_" + str2 + "_T", inputStream2, Codec.BYTE1, i + iArr2[i2]);
            int[] iArr4 = metadataBandGroupArr[i2].T;
            int length = iArr4.length;
            MetadataBandGroup[] metadataBandGroupArr2 = metadataBandGroupArr;
            int i4 = i2;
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
            while (i5 < length) {
                int[] iArr5 = iArr4;
                char c = (char) iArr5[i5];
                int i15 = length;
                if (c == '@') {
                    i10++;
                } else if (c != 'F') {
                    if (c != 'S') {
                        if (c == 'c') {
                            i9++;
                        } else if (c == 'e') {
                            i14++;
                        } else if (c == 's') {
                            i7++;
                        } else if (c != 'I') {
                            if (c == 'J') {
                                i13++;
                            } else if (c != 'Z') {
                                if (c != '[') {
                                    switch (c) {
                                        case 'D':
                                            i11++;
                                            break;
                                    }
                                } else {
                                    i8++;
                                }
                            }
                        }
                    }
                    i6++;
                } else {
                    i12++;
                }
                i5++;
                iArr4 = iArr5;
                length = i15;
            }
            metadataBandGroupArr2[i4].caseI_KI = parseCPIntReferences(str + "_" + str2 + "_caseI_KI", inputStream2, Codec.UNSIGNED5, i6);
            metadataBandGroupArr2[i4].caseD_KD = parseCPDoubleReferences(str + "_" + str2 + "_caseD_KD", inputStream2, Codec.UNSIGNED5, i11);
            metadataBandGroupArr2[i4].caseF_KF = parseCPFloatReferences(str + "_" + str2 + "_caseF_KF", inputStream2, Codec.UNSIGNED5, i12);
            metadataBandGroupArr2[i4].caseJ_KJ = parseCPLongReferences(str + "_" + str2 + "_caseJ_KJ", inputStream2, Codec.UNSIGNED5, i13);
            metadataBandGroupArr2[i4].casec_RS = parseCPSignatureReferences(str + "_" + str2 + "_casec_RS", inputStream2, Codec.UNSIGNED5, i9);
            int i16 = i14;
            metadataBandGroupArr2[i4].caseet_RS = parseReferences(str + "_" + str2 + "_caseet_RS", inputStream2, Codec.UNSIGNED5, i16, this.cpBands.getCpSignature());
            inputStream2 = inputStream;
            metadataBandGroupArr2[i4].caseec_RU = parseReferences(str + "_" + str2 + "_caseec_RU", inputStream2, Codec.UNSIGNED5, i16, this.cpBands.getCpUTF8());
            metadataBandGroupArr2[i4].cases_RU = parseCPUTF8References(str + "_" + str2 + "_cases_RU", inputStream2, Codec.UNSIGNED5, i7);
            metadataBandGroupArr2[i4].casearray_N = decodeBandInt(str + "_" + str2 + "_casearray_N", inputStream2, Codec.UNSIGNED5, i8);
            metadataBandGroupArr2[i4].nesttype_RS = parseCPUTF8References(str + "_" + str2 + "_nesttype_RS", inputStream2, Codec.UNSIGNED5, i10);
            metadataBandGroupArr2[i4].nestpair_N = decodeBandInt(str + "_" + str2 + "_nestpair_N", inputStream2, Codec.UNSIGNED5, i10);
            int i17 = 0;
            for (int i18 : metadataBandGroupArr2[i4].nestpair_N) {
                i17 += i18;
            }
            metadataBandGroupArr2[i4].nestname_RU = parseCPUTF8References(str + "_" + str2 + "_nestname_RU", inputStream2, Codec.UNSIGNED5, i17);
            i2 = i4 + 1;
            strArr2 = strArr;
            metadataBandGroupArr = metadataBandGroupArr2;
        }
        return metadataBandGroupArr;
    }

    private void parseMethodAttrBands(InputStream inputStream) throws IOException, Pack200Exception {
        int i;
        AttributeLayout attributeLayout;
        long[][] parseFlags = parseFlags("method_flags", inputStream, this.classMethodCount, Codec.UNSIGNED5, this.options.hasMethodFlagsHi());
        this.methodFlags = parseFlags;
        this.methodAttrCalls = decodeBandInt("method_attr_calls", inputStream, Codec.UNSIGNED5, getCallCount(decodeBandInt("method_attr_indexes", inputStream, Codec.UNSIGNED5, decodeBandInt("method_attr_count", inputStream, Codec.UNSIGNED5, SegmentUtils.countBit16(parseFlags))), this.methodFlags, 2));
        this.methodAttributes = new ArrayList[this.classCount][];
        for (int i2 = 0; i2 < this.classCount; i2++) {
            this.methodAttributes[i2] = new ArrayList[this.methodFlags[i2].length];
            for (int i3 = 0; i3 < this.methodFlags[i2].length; i3++) {
                this.methodAttributes[i2][i3] = new ArrayList<>();
            }
        }
        AttributeLayout attributeLayout2 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_EXCEPTIONS, 2);
        int[] decodeBandInt = decodeBandInt("method_Exceptions_n", inputStream, Codec.UNSIGNED5, SegmentUtils.countMatches(this.methodFlags, attributeLayout2));
        int[][] decodeBandInt2 = decodeBandInt("method_Exceptions_RC", inputStream, Codec.UNSIGNED5, decodeBandInt);
        AttributeLayout attributeLayout3 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_SIGNATURE, 2);
        int[] decodeBandInt3 = decodeBandInt("method_signature_RS", inputStream, Codec.UNSIGNED5, SegmentUtils.countMatches(this.methodFlags, attributeLayout3));
        AttributeLayout attributeLayout4 = this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_DEPRECATED, 2);
        int i4 = 0;
        int i5 = 0;
        for (int i6 = 0; i6 < this.methodAttributes.length; i6++) {
            int i7 = 0;
            while (i7 < this.methodAttributes[i6].length) {
                int[] iArr = decodeBandInt;
                long j = this.methodFlags[i6][i7];
                if (attributeLayout2.matches(j)) {
                    int i8 = iArr[i4];
                    int[] iArr2 = decodeBandInt2[i4];
                    CPClass[] cPClassArr = new CPClass[i8];
                    int i9 = 0;
                    while (i9 < i8) {
                        int i10 = i9;
                        cPClassArr[i10] = this.cpBands.cpClassValue(iArr2[i10]);
                        i9 = i10 + 1;
                        attributeLayout2 = attributeLayout2;
                    }
                    attributeLayout = attributeLayout2;
                    this.methodAttributes[i6][i7].add(new ExceptionsAttribute(cPClassArr));
                    i4++;
                } else {
                    attributeLayout = attributeLayout2;
                }
                if (attributeLayout3.matches(j)) {
                    long j2 = decodeBandInt3[i5];
                    String str = this.methodDescr[i6][i7];
                    String substring = str.substring(str.indexOf(58) + 1);
                    if (substring.equals("B") || substring.equals("H")) {
                        substring = "I";
                    }
                    this.methodAttributes[i6][i7].add(new SignatureAttribute((CPUTF8) attributeLayout3.getValue(j2, substring, this.cpBands.getConstantPool())));
                    i5++;
                }
                if (attributeLayout4.matches(j)) {
                    this.methodAttributes[i6][i7].add(new DeprecatedAttribute());
                }
                i7++;
                decodeBandInt = iArr;
                attributeLayout2 = attributeLayout;
            }
        }
        int parseMethodMetadataBands = parseMethodMetadataBands(inputStream, this.methodAttrCalls);
        int i11 = this.options.hasMethodFlagsHi() ? 62 : 31;
        int i12 = i11 + 1;
        AttributeLayout[] attributeLayoutArr = new AttributeLayout[i12];
        int[] iArr3 = new int[i12];
        for (int i13 = 0; i13 < i11; i13++) {
            AttributeLayout attributeLayout5 = this.attrMap.getAttributeLayout(i13, 2);
            if (attributeLayout5 != null && !attributeLayout5.isDefaultLayout()) {
                attributeLayoutArr[i13] = attributeLayout5;
                iArr3[i13] = SegmentUtils.countMatches(this.methodFlags, attributeLayout5);
            }
        }
        List[] listArr = new List[i12];
        for (int i14 = 0; i14 < i12; i14++) {
            if (iArr3[i14] > 0) {
                NewAttributeBands attributeBands = this.attrMap.getAttributeBands(attributeLayoutArr[i14]);
                listArr[i14] = attributeBands.parseAttributes(inputStream, iArr3[i14]);
                int numBackwardsCallables = attributeLayoutArr[i14].numBackwardsCallables();
                if (numBackwardsCallables > 0) {
                    int[] iArr4 = new int[numBackwardsCallables];
                    System.arraycopy(this.methodAttrCalls, parseMethodMetadataBands, iArr4, 0, numBackwardsCallables);
                    attributeBands.setBackwardsCalls(iArr4);
                    parseMethodMetadataBands += numBackwardsCallables;
                }
            }
        }
        for (int i15 = 0; i15 < this.methodAttributes.length; i15++) {
            for (int i16 = 0; i16 < this.methodAttributes[i15].length; i16++) {
                long j3 = this.methodFlags[i15][i16];
                int i17 = 0;
                for (int i18 = 0; i18 < i12; i18++) {
                    AttributeLayout attributeLayout6 = attributeLayoutArr[i18];
                    if (attributeLayout6 != null && attributeLayout6.matches(j3)) {
                        if (attributeLayoutArr[i18].getIndex() < 15) {
                            i = 0;
                            this.methodAttributes[i15][i16].add(i17, listArr[i18].get(0));
                            i17++;
                        } else {
                            i = 0;
                            this.methodAttributes[i15][i16].add(listArr[i18].get(0));
                        }
                        listArr[i18].remove(i);
                    }
                }
            }
        }
    }

    private void parseMethodBands(InputStream inputStream) throws IOException, Pack200Exception {
        int[][] decodeBandInt = decodeBandInt("method_descr", inputStream, Codec.MDELTA5, this.classMethodCount);
        this.methodDescrInts = decodeBandInt;
        this.methodDescr = getReferences(decodeBandInt, this.cpBands.getCpDescriptor());
        parseMethodAttrBands(inputStream);
    }

    private int parseMethodMetadataBands(InputStream inputStream, int[] iArr) throws Pack200Exception, IOException {
        String[] strArr = {"RVA", "RIA", "RVPA", "RIPA", "AD"};
        int[] iArr2 = {0, 0, 0, 0, 0};
        final AttributeLayout[] attributeLayoutArr = {this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_RUNTIME_VISIBLE_ANNOTATIONS, 2), this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_RUNTIME_INVISIBLE_ANNOTATIONS, 2), this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_RUNTIME_VISIBLE_PARAMETER_ANNOTATIONS, 2), this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_RUNTIME_INVISIBLE_PARAMETER_ANNOTATIONS, 2), this.attrMap.getAttributeLayout(AttributeLayout.ATTRIBUTE_ANNOTATION_DEFAULT, 2)};
        Arrays.setAll(iArr2, new IntUnaryOperator() { // from class: org.apache.commons.compress.harmony.unpack200.ClassBands$$ExternalSyntheticLambda3
            @Override // java.util.function.IntUnaryOperator
            public final int applyAsInt(int i) {
                return ClassBands.this.m2169xf85b1228(attributeLayoutArr, i);
            }
        });
        int[] iArr3 = new int[5];
        int i = 0;
        int i2 = 0;
        for (int i3 = 0; i3 < 5; i3++) {
            if (iArr2[i3] > 0) {
                i++;
                iArr3[i3] = iArr[i2];
                i2++;
            } else {
                iArr3[i3] = 0;
            }
        }
        MetadataBandGroup[] parseMetadata = parseMetadata(inputStream, strArr, iArr2, iArr3, "method");
        List[] listArr = new List[5];
        int[] iArr4 = new int[5];
        for (int i4 = 0; i4 < parseMetadata.length; i4++) {
            listArr[i4] = parseMetadata[i4].getAttributes();
            iArr4[i4] = 0;
        }
        for (int i5 = 0; i5 < this.methodFlags.length; i5++) {
            for (int i6 = 0; i6 < this.methodFlags[i5].length; i6++) {
                for (int i7 = 0; i7 < 5; i7++) {
                    if (attributeLayoutArr[i7].matches(this.methodFlags[i5][i6])) {
                        ArrayList arrayList = this.methodAttributes[i5][i6];
                        List list = listArr[i7];
                        int i8 = iArr4[i7];
                        iArr4[i7] = i8 + 1;
                        arrayList.add(list.get(i8));
                    }
                }
            }
        }
        return i;
    }

    /* renamed from: lambda$parseMethodMetadataBands$2$org-apache-commons-compress-harmony-unpack200-ClassBands, reason: not valid java name */
    /* synthetic */ int m2169xf85b1228(AttributeLayout[] attributeLayoutArr, int i) {
        return SegmentUtils.countMatches(this.methodFlags, attributeLayoutArr[i]);
    }

    @Override // org.apache.commons.compress.harmony.unpack200.BandSet
    public void read(InputStream inputStream) throws IOException, Pack200Exception {
        int classCount = this.header.getClassCount();
        int[] decodeBandInt = decodeBandInt("class_this", inputStream, Codec.DELTA5, classCount);
        this.classThisInts = decodeBandInt;
        this.classThis = getReferences(decodeBandInt, this.cpBands.getCpClass());
        this.classSuperInts = decodeBandInt("class_super", inputStream, Codec.DELTA5, classCount);
        this.classInterfacesInts = decodeBandInt("class_interface", inputStream, Codec.DELTA5, decodeBandInt("class_interface_count", inputStream, Codec.DELTA5, classCount));
        this.classFieldCount = decodeBandInt("class_field_count", inputStream, Codec.DELTA5, classCount);
        this.classMethodCount = decodeBandInt("class_method_count", inputStream, Codec.DELTA5, classCount);
        parseFieldBands(inputStream);
        parseMethodBands(inputStream);
        parseClassAttrBands(inputStream);
        parseCodeBands(inputStream);
    }
}
