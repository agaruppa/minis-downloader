package org.apache.commons.compress.harmony.pack200;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/* loaded from: classes3.dex */
public class MetadataBandGroup extends BandSet {
    public static final int CONTEXT_CLASS = 0;
    public static final int CONTEXT_FIELD = 1;
    public static final int CONTEXT_METHOD = 2;
    public List<String> T;
    public IntList anno_N;
    public List<CPConstant<?>> caseD_KD;
    public List<CPConstant<?>> caseF_KF;
    public List<CPConstant<?>> caseI_KI;
    public List<CPConstant<?>> caseJ_KJ;
    public IntList casearray_N;
    public List<CPSignature> casec_RS;
    public List<CPUTF8> caseec_RU;
    public List<CPSignature> caseet_RS;
    public List<CPUTF8> cases_RU;
    private final int context;
    private final CpBands cpBands;
    public List<CPUTF8> name_RU;
    public List<CPUTF8> nestname_RU;
    public IntList nestpair_N;
    public List<CPSignature> nesttype_RS;
    private int numBackwardsCalls;
    public IntList pair_N;
    public IntList param_NB;
    private final String type;
    public List<CPSignature> type_RS;

    public MetadataBandGroup(String str, int i, CpBands cpBands, SegmentHeader segmentHeader, int i2) {
        super(i2, segmentHeader);
        this.numBackwardsCalls = 0;
        this.param_NB = new IntList();
        this.anno_N = new IntList();
        this.type_RS = new ArrayList();
        this.pair_N = new IntList();
        this.name_RU = new ArrayList();
        this.T = new ArrayList();
        this.caseI_KI = new ArrayList();
        this.caseD_KD = new ArrayList();
        this.caseF_KF = new ArrayList();
        this.caseJ_KJ = new ArrayList();
        this.casec_RS = new ArrayList();
        this.caseet_RS = new ArrayList();
        this.caseec_RU = new ArrayList();
        this.cases_RU = new ArrayList();
        this.casearray_N = new IntList();
        this.nesttype_RS = new ArrayList();
        this.nestpair_N = new IntList();
        this.nestname_RU = new ArrayList();
        this.type = str;
        this.cpBands = cpBands;
        this.context = i;
    }

    public void addAnnotation(String str, List<String> list, List<String> list2, List<Object> list3, List<Integer> list4, List<String> list5, List<String> list6, List<Integer> list7) {
        this.type_RS.add(this.cpBands.getCPSignature(str));
        this.pair_N.add(list.size());
        list.forEach(new Consumer() { // from class: org.apache.commons.compress.harmony.pack200.MetadataBandGroup$$ExternalSyntheticLambda3
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MetadataBandGroup.this.m2162x38f307eb((String) obj);
            }
        });
        Iterator<Object> it = list3.iterator();
        for (String str2 : list2) {
            this.T.add(str2);
            str2.hashCode();
            switch (str2) {
                case "B":
                case "C":
                case "I":
                case "S":
                case "Z":
                    this.caseI_KI.add(this.cpBands.getConstant(it.next()));
                    break;
                case "D":
                    this.caseD_KD.add(this.cpBands.getConstant(it.next()));
                    break;
                case "F":
                    this.caseF_KF.add(this.cpBands.getConstant(it.next()));
                    break;
                case "J":
                    this.caseJ_KJ.add(this.cpBands.getConstant(it.next()));
                    break;
                case "c":
                    this.casec_RS.add(this.cpBands.getCPSignature(nextString(it)));
                    break;
                case "e":
                    this.caseet_RS.add(this.cpBands.getCPSignature(nextString(it)));
                    this.caseec_RU.add(this.cpBands.getCPUtf8(nextString(it)));
                    break;
                case "s":
                    this.cases_RU.add(this.cpBands.getCPUtf8(nextString(it)));
                    break;
            }
        }
        Iterator<Integer> it2 = list4.iterator();
        while (it2.hasNext()) {
            int intValue = it2.next().intValue();
            this.casearray_N.add(intValue);
            this.numBackwardsCalls += intValue;
        }
        list5.forEach(new Consumer() { // from class: org.apache.commons.compress.harmony.pack200.MetadataBandGroup$$ExternalSyntheticLambda4
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MetadataBandGroup.this.m2163x2c828c2c((String) obj);
            }
        });
        list6.forEach(new Consumer() { // from class: org.apache.commons.compress.harmony.pack200.MetadataBandGroup$$ExternalSyntheticLambda5
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MetadataBandGroup.this.m2164x2012106d((String) obj);
            }
        });
        for (Integer num : list7) {
            this.nestpair_N.add(num.intValue());
            this.numBackwardsCalls += num.intValue();
        }
    }

    /* renamed from: lambda$addAnnotation$0$org-apache-commons-compress-harmony-pack200-MetadataBandGroup, reason: not valid java name */
    /* synthetic */ void m2162x38f307eb(String str) {
        this.name_RU.add(this.cpBands.getCPUtf8(str));
    }

    /* renamed from: lambda$addAnnotation$1$org-apache-commons-compress-harmony-pack200-MetadataBandGroup, reason: not valid java name */
    /* synthetic */ void m2163x2c828c2c(String str) {
        this.nesttype_RS.add(this.cpBands.getCPSignature(str));
    }

    /* renamed from: lambda$addAnnotation$2$org-apache-commons-compress-harmony-pack200-MetadataBandGroup, reason: not valid java name */
    /* synthetic */ void m2164x2012106d(String str) {
        this.nestname_RU.add(this.cpBands.getCPUtf8(str));
    }

    public void addParameterAnnotation(int i, int[] iArr, IntList intList, List<String> list, List<String> list2, List<String> list3, List<Object> list4, List<Integer> list5, List<String> list6, List<String> list7, List<Integer> list8) {
        this.param_NB.add(i);
        for (int i2 : iArr) {
            this.anno_N.add(i2);
        }
        this.pair_N.addAll(intList);
        list.forEach(new Consumer() { // from class: org.apache.commons.compress.harmony.pack200.MetadataBandGroup$$ExternalSyntheticLambda6
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MetadataBandGroup.this.m2165x334022ef((String) obj);
            }
        });
        list2.forEach(new Consumer() { // from class: org.apache.commons.compress.harmony.pack200.MetadataBandGroup$$ExternalSyntheticLambda7
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MetadataBandGroup.this.m2166x26cfa730((String) obj);
            }
        });
        Iterator<Object> it = list4.iterator();
        for (String str : list3) {
            this.T.add(str);
            str.hashCode();
            switch (str) {
                case "B":
                case "C":
                case "I":
                case "S":
                case "Z":
                    this.caseI_KI.add(this.cpBands.getConstant(it.next()));
                    break;
                case "D":
                    this.caseD_KD.add(this.cpBands.getConstant(it.next()));
                    break;
                case "F":
                    this.caseF_KF.add(this.cpBands.getConstant(it.next()));
                    break;
                case "J":
                    this.caseJ_KJ.add(this.cpBands.getConstant(it.next()));
                    break;
                case "c":
                    this.casec_RS.add(this.cpBands.getCPSignature(nextString(it)));
                    break;
                case "e":
                    this.caseet_RS.add(this.cpBands.getCPSignature(nextString(it)));
                    this.caseec_RU.add(this.cpBands.getCPUtf8(nextString(it)));
                    break;
                case "s":
                    this.cases_RU.add(this.cpBands.getCPUtf8(nextString(it)));
                    break;
            }
        }
        Iterator<Integer> it2 = list5.iterator();
        while (it2.hasNext()) {
            int intValue = it2.next().intValue();
            this.casearray_N.add(intValue);
            this.numBackwardsCalls += intValue;
        }
        list6.forEach(new Consumer() { // from class: org.apache.commons.compress.harmony.pack200.MetadataBandGroup$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MetadataBandGroup.this.m2167x1a5f2b71((String) obj);
            }
        });
        list7.forEach(new Consumer() { // from class: org.apache.commons.compress.harmony.pack200.MetadataBandGroup$$ExternalSyntheticLambda1
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MetadataBandGroup.this.m2168xdeeafb2((String) obj);
            }
        });
        for (Integer num : list8) {
            this.nestpair_N.add(num.intValue());
            this.numBackwardsCalls += num.intValue();
        }
    }

    /* renamed from: lambda$addParameterAnnotation$3$org-apache-commons-compress-harmony-pack200-MetadataBandGroup, reason: not valid java name */
    /* synthetic */ void m2165x334022ef(String str) {
        this.type_RS.add(this.cpBands.getCPSignature(str));
    }

    /* renamed from: lambda$addParameterAnnotation$4$org-apache-commons-compress-harmony-pack200-MetadataBandGroup, reason: not valid java name */
    /* synthetic */ void m2166x26cfa730(String str) {
        this.name_RU.add(this.cpBands.getCPUtf8(str));
    }

    /* renamed from: lambda$addParameterAnnotation$5$org-apache-commons-compress-harmony-pack200-MetadataBandGroup, reason: not valid java name */
    /* synthetic */ void m2167x1a5f2b71(String str) {
        this.nesttype_RS.add(this.cpBands.getCPSignature(str));
    }

    /* renamed from: lambda$addParameterAnnotation$6$org-apache-commons-compress-harmony-pack200-MetadataBandGroup, reason: not valid java name */
    /* synthetic */ void m2168xdeeafb2(String str) {
        this.nestname_RU.add(this.cpBands.getCPUtf8(str));
    }

    public boolean hasContent() {
        return this.type_RS.size() > 0;
    }

    public void incrementAnnoN() {
        this.anno_N.increment(r0.size() - 1);
    }

    public void newEntryInAnnoN() {
        this.anno_N.add(1);
    }

    private String nextString(Iterator<Object> it) {
        return (String) it.next();
    }

    public int numBackwardsCalls() {
        return this.numBackwardsCalls;
    }

    @Override // org.apache.commons.compress.harmony.pack200.BandSet
    public void pack(OutputStream outputStream) throws IOException, Pack200Exception {
        String str;
        PackingUtils.log("Writing metadata band group...");
        if (hasContent()) {
            int i = this.context;
            if (i == 0) {
                str = "Class";
            } else if (i == 1) {
                str = "Field";
            } else {
                str = "Method";
            }
            if (!this.type.equals("AD")) {
                if (this.type.indexOf(80) != -1) {
                    byte[] encodeBandInt = encodeBandInt(str + "_" + this.type + " param_NB", this.param_NB.toArray(), Codec.BYTE1);
                    outputStream.write(encodeBandInt);
                    PackingUtils.log("Wrote " + encodeBandInt.length + " bytes from " + str + "_" + this.type + " anno_N[" + this.param_NB.size() + "]");
                }
                byte[] encodeBandInt2 = encodeBandInt(str + "_" + this.type + " anno_N", this.anno_N.toArray(), Codec.UNSIGNED5);
                outputStream.write(encodeBandInt2);
                PackingUtils.log("Wrote " + encodeBandInt2.length + " bytes from " + str + "_" + this.type + " anno_N[" + this.anno_N.size() + "]");
                StringBuilder sb = new StringBuilder();
                sb.append(str);
                sb.append("_");
                sb.append(this.type);
                sb.append(" type_RS");
                byte[] encodeBandInt3 = encodeBandInt(sb.toString(), cpEntryListToArray(this.type_RS), Codec.UNSIGNED5);
                outputStream.write(encodeBandInt3);
                PackingUtils.log("Wrote " + encodeBandInt3.length + " bytes from " + str + "_" + this.type + " type_RS[" + this.type_RS.size() + "]");
                StringBuilder sb2 = new StringBuilder();
                sb2.append(str);
                sb2.append("_");
                sb2.append(this.type);
                sb2.append(" pair_N");
                byte[] encodeBandInt4 = encodeBandInt(sb2.toString(), this.pair_N.toArray(), Codec.UNSIGNED5);
                outputStream.write(encodeBandInt4);
                PackingUtils.log("Wrote " + encodeBandInt4.length + " bytes from " + str + "_" + this.type + " pair_N[" + this.pair_N.size() + "]");
                StringBuilder sb3 = new StringBuilder();
                sb3.append(str);
                sb3.append("_");
                sb3.append(this.type);
                sb3.append(" name_RU");
                byte[] encodeBandInt5 = encodeBandInt(sb3.toString(), cpEntryListToArray(this.name_RU), Codec.UNSIGNED5);
                outputStream.write(encodeBandInt5);
                PackingUtils.log("Wrote " + encodeBandInt5.length + " bytes from " + str + "_" + this.type + " name_RU[" + this.name_RU.size() + "]");
            }
            byte[] encodeBandInt6 = encodeBandInt(str + "_" + this.type + " T", tagListToArray(this.T), Codec.BYTE1);
            outputStream.write(encodeBandInt6);
            PackingUtils.log("Wrote " + encodeBandInt6.length + " bytes from " + str + "_" + this.type + " T[" + this.T.size() + "]");
            StringBuilder sb4 = new StringBuilder();
            sb4.append(str);
            sb4.append("_");
            sb4.append(this.type);
            sb4.append(" caseI_KI");
            byte[] encodeBandInt7 = encodeBandInt(sb4.toString(), cpEntryListToArray(this.caseI_KI), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt7);
            PackingUtils.log("Wrote " + encodeBandInt7.length + " bytes from " + str + "_" + this.type + " caseI_KI[" + this.caseI_KI.size() + "]");
            StringBuilder sb5 = new StringBuilder();
            sb5.append(str);
            sb5.append("_");
            sb5.append(this.type);
            sb5.append(" caseD_KD");
            byte[] encodeBandInt8 = encodeBandInt(sb5.toString(), cpEntryListToArray(this.caseD_KD), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt8);
            PackingUtils.log("Wrote " + encodeBandInt8.length + " bytes from " + str + "_" + this.type + " caseD_KD[" + this.caseD_KD.size() + "]");
            StringBuilder sb6 = new StringBuilder();
            sb6.append(str);
            sb6.append("_");
            sb6.append(this.type);
            sb6.append(" caseF_KF");
            byte[] encodeBandInt9 = encodeBandInt(sb6.toString(), cpEntryListToArray(this.caseF_KF), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt9);
            PackingUtils.log("Wrote " + encodeBandInt9.length + " bytes from " + str + "_" + this.type + " caseF_KF[" + this.caseF_KF.size() + "]");
            StringBuilder sb7 = new StringBuilder();
            sb7.append(str);
            sb7.append("_");
            sb7.append(this.type);
            sb7.append(" caseJ_KJ");
            byte[] encodeBandInt10 = encodeBandInt(sb7.toString(), cpEntryListToArray(this.caseJ_KJ), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt10);
            PackingUtils.log("Wrote " + encodeBandInt10.length + " bytes from " + str + "_" + this.type + " caseJ_KJ[" + this.caseJ_KJ.size() + "]");
            StringBuilder sb8 = new StringBuilder();
            sb8.append(str);
            sb8.append("_");
            sb8.append(this.type);
            sb8.append(" casec_RS");
            byte[] encodeBandInt11 = encodeBandInt(sb8.toString(), cpEntryListToArray(this.casec_RS), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt11);
            PackingUtils.log("Wrote " + encodeBandInt11.length + " bytes from " + str + "_" + this.type + " casec_RS[" + this.casec_RS.size() + "]");
            StringBuilder sb9 = new StringBuilder();
            sb9.append(str);
            sb9.append("_");
            sb9.append(this.type);
            sb9.append(" caseet_RS");
            byte[] encodeBandInt12 = encodeBandInt(sb9.toString(), cpEntryListToArray(this.caseet_RS), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt12);
            PackingUtils.log("Wrote " + encodeBandInt12.length + " bytes from " + str + "_" + this.type + " caseet_RS[" + this.caseet_RS.size() + "]");
            StringBuilder sb10 = new StringBuilder();
            sb10.append(str);
            sb10.append("_");
            sb10.append(this.type);
            sb10.append(" caseec_RU");
            byte[] encodeBandInt13 = encodeBandInt(sb10.toString(), cpEntryListToArray(this.caseec_RU), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt13);
            PackingUtils.log("Wrote " + encodeBandInt13.length + " bytes from " + str + "_" + this.type + " caseec_RU[" + this.caseec_RU.size() + "]");
            StringBuilder sb11 = new StringBuilder();
            sb11.append(str);
            sb11.append("_");
            sb11.append(this.type);
            sb11.append(" cases_RU");
            byte[] encodeBandInt14 = encodeBandInt(sb11.toString(), cpEntryListToArray(this.cases_RU), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt14);
            PackingUtils.log("Wrote " + encodeBandInt14.length + " bytes from " + str + "_" + this.type + " cases_RU[" + this.cases_RU.size() + "]");
            StringBuilder sb12 = new StringBuilder();
            sb12.append(str);
            sb12.append("_");
            sb12.append(this.type);
            sb12.append(" casearray_N");
            byte[] encodeBandInt15 = encodeBandInt(sb12.toString(), this.casearray_N.toArray(), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt15);
            PackingUtils.log("Wrote " + encodeBandInt15.length + " bytes from " + str + "_" + this.type + " casearray_N[" + this.casearray_N.size() + "]");
            StringBuilder sb13 = new StringBuilder();
            sb13.append(str);
            sb13.append("_");
            sb13.append(this.type);
            sb13.append(" nesttype_RS");
            byte[] encodeBandInt16 = encodeBandInt(sb13.toString(), cpEntryListToArray(this.nesttype_RS), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt16);
            PackingUtils.log("Wrote " + encodeBandInt16.length + " bytes from " + str + "_" + this.type + " nesttype_RS[" + this.nesttype_RS.size() + "]");
            StringBuilder sb14 = new StringBuilder();
            sb14.append(str);
            sb14.append("_");
            sb14.append(this.type);
            sb14.append(" nestpair_N");
            byte[] encodeBandInt17 = encodeBandInt(sb14.toString(), this.nestpair_N.toArray(), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt17);
            PackingUtils.log("Wrote " + encodeBandInt17.length + " bytes from " + str + "_" + this.type + " nestpair_N[" + this.nestpair_N.size() + "]");
            StringBuilder sb15 = new StringBuilder();
            sb15.append(str);
            sb15.append("_");
            sb15.append(this.type);
            sb15.append(" nestname_RU");
            byte[] encodeBandInt18 = encodeBandInt(sb15.toString(), cpEntryListToArray(this.nestname_RU), Codec.UNSIGNED5);
            outputStream.write(encodeBandInt18);
            PackingUtils.log("Wrote " + encodeBandInt18.length + " bytes from " + str + "_" + this.type + " nestname_RU[" + this.nestname_RU.size() + "]");
        }
    }

    public void removeLatest() {
        int remove = this.anno_N.remove(r0.size() - 1);
        for (int i = 0; i < remove; i++) {
            this.type_RS.remove(r3.size() - 1);
            int remove2 = this.pair_N.remove(r3.size() - 1);
            for (int i2 = 0; i2 < remove2; i2++) {
                removeOnePair();
            }
        }
    }

    private void removeOnePair() {
        int i;
        List<String> list = this.T;
        String remove = list.remove(list.size() - 1);
        remove.hashCode();
        i = 0;
        switch (remove) {
            case "@":
                List<CPSignature> list2 = this.nesttype_RS;
                list2.remove(list2.size() - 1);
                IntList intList = this.nestpair_N;
                int remove2 = intList.remove(intList.size() - 1);
                this.numBackwardsCalls -= remove2;
                while (i < remove2) {
                    removeOnePair();
                    i++;
                }
                break;
            case "B":
            case "C":
            case "I":
            case "S":
            case "Z":
                List<CPConstant<?>> list3 = this.caseI_KI;
                list3.remove(list3.size() - 1);
                break;
            case "D":
                List<CPConstant<?>> list4 = this.caseD_KD;
                list4.remove(list4.size() - 1);
                break;
            case "F":
                List<CPConstant<?>> list5 = this.caseF_KF;
                list5.remove(list5.size() - 1);
                break;
            case "J":
                List<CPConstant<?>> list6 = this.caseJ_KJ;
                list6.remove(list6.size() - 1);
                break;
            case "[":
                IntList intList2 = this.casearray_N;
                int remove3 = intList2.remove(intList2.size() - 1);
                this.numBackwardsCalls -= remove3;
                while (i < remove3) {
                    removeOnePair();
                    i++;
                }
                break;
            case "e":
                List<CPSignature> list7 = this.caseet_RS;
                list7.remove(list7.size() - 1);
                this.caseec_RU.remove(this.caseet_RS.size() - 1);
                break;
            case "s":
                List<CPUTF8> list8 = this.cases_RU;
                list8.remove(list8.size() - 1);
                break;
        }
    }

    private int[] tagListToArray(List<String> list) {
        Stream stream;
        IntStream mapToInt;
        int[] array;
        stream = list.stream();
        mapToInt = stream.mapToInt(new ToIntFunction() { // from class: org.apache.commons.compress.harmony.pack200.MetadataBandGroup$$ExternalSyntheticLambda2
            @Override // java.util.function.ToIntFunction
            public final int applyAsInt(Object obj) {
                int charAt;
                charAt = ((String) obj).charAt(0);
                return charAt;
            }
        });
        array = mapToInt.toArray();
        return array;
    }
}
