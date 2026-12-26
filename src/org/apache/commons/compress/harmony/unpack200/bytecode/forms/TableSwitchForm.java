package org.apache.commons.compress.harmony.unpack200.bytecode.forms;

import java.util.Arrays;
import java.util.function.IntUnaryOperator;
import org.apache.commons.compress.harmony.unpack200.bytecode.ByteCode;
import org.apache.commons.compress.harmony.unpack200.bytecode.OperandManager;

/* loaded from: classes3.dex */
public class TableSwitchForm extends SwitchForm {
    public TableSwitchForm(int i, String str) {
        super(i, str);
    }

    @Override // org.apache.commons.compress.harmony.unpack200.bytecode.forms.ByteCodeForm
    public void setByteCodeOperands(ByteCode byteCode, final OperandManager operandManager, int i) {
        int nextCaseCount = operandManager.nextCaseCount();
        int nextLabel = operandManager.nextLabel();
        int nextCaseValues = operandManager.nextCaseValues();
        int[] iArr = new int[nextCaseCount];
        Arrays.setAll(iArr, new IntUnaryOperator() { // from class: org.apache.commons.compress.harmony.unpack200.bytecode.forms.TableSwitchForm$$ExternalSyntheticLambda0
            @Override // java.util.function.IntUnaryOperator
            public final int applyAsInt(int i2) {
                int nextLabel2;
                nextLabel2 = OperandManager.this.nextLabel();
                return nextLabel2;
            }
        });
        int[] iArr2 = new int[nextCaseCount + 1];
        iArr2[0] = nextLabel;
        int i2 = 1;
        System.arraycopy(iArr, 0, iArr2, 1, nextCaseCount);
        byteCode.setByteCodeTargets(iArr2);
        int i3 = (nextCaseValues + nextCaseCount) - 1;
        int i4 = i % 4;
        int i5 = 3 - i4;
        int[] iArr3 = new int[(16 - i4) + (nextCaseCount * 4)];
        iArr3[0] = byteCode.getOpcode();
        int i6 = 0;
        while (i6 < i5) {
            iArr3[i2] = 0;
            i6++;
            i2++;
        }
        iArr3[i2] = -1;
        iArr3[i2 + 1] = -1;
        iArr3[i2 + 2] = -1;
        iArr3[i2 + 3] = -1;
        setRewrite4Bytes(nextCaseValues, i2 + 4, iArr3);
        setRewrite4Bytes(i3, i2 + 8, iArr3);
        int i7 = i2 + 12;
        for (int i8 = 0; i8 < nextCaseCount; i8++) {
            iArr3[i7] = -1;
            iArr3[i7 + 1] = -1;
            int i9 = i7 + 3;
            iArr3[i7 + 2] = -1;
            i7 += 4;
            iArr3[i9] = -1;
        }
        byteCode.setRewrite(iArr3);
    }
}
