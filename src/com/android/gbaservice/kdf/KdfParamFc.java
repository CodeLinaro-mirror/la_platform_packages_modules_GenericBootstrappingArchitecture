package com.android.gbaservice.kdf;

public class KdfParamFc extends KdfParam {
    private final static byte[] sDEF_FC = new byte[] {
        0x01
    };

    /**
     * @param content - value for FC
     */
    private KdfParamFc(final byte[] content) {
        super(content);
    }

    /**
     * @return default instance of FC
     */
    public static KdfParamFc getDefaultFc() {
        final KdfParamFc kdfParamFc = new KdfParamFc(sDEF_FC);
        return kdfParamFc;
    }
}
