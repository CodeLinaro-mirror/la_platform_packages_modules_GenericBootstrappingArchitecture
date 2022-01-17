package com.android.gbaservice.kdf;

public class KdfParamLi extends KdfParam {
    private static final int MIN_VALUE = 1;

    private static final int MAX_VALUE = 65535;

    private static final int TRANSFER_BASE = 256;

    public KdfParamLi(final byte[] content) {
        super(content);
    }

    public static KdfParamLi create(final int value) {
        if (value < MIN_VALUE) {
            throw new IllegalArgumentException("The value must be greater than 0.");
        }
        if (value > MAX_VALUE) {
            throw new IllegalArgumentException("The value must be less than 65536.");
        }

        final byte[] content = new byte[2];
        content[1] = (byte) (value % TRANSFER_BASE);
        content[0] = (byte) (value / TRANSFER_BASE);

        final KdfParamLi res = new KdfParamLi(content);
        return res;
    }
}
