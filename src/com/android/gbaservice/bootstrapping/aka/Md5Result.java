package com.android.gbaservice.bootstrapping.aka;
import com.android.gbaservice.util.FastHex;

public class Md5Result {
    private final static int sDEFAULT_DIGEST_LEN = 16;

    private byte[] mDigestBytes;

    /**
     * @param digestBytes - digest as bytes
     */
    public Md5Result(byte[] digestBytes) {
        super();
        if (digestBytes == null || digestBytes.length != sDEFAULT_DIGEST_LEN) {
            throw new IllegalArgumentException("Something wrong with digestBytes.");
        }
        this.mDigestBytes = digestBytes;
    }

    /**
     * @return bytes representation of digest
     */
    public byte[] getBytesRepresentation() {
        return mDigestBytes;
    }

    /**
     * @return hexadecimal representation of digest
     */
    public String getHexRepresentation() {
        final String result = FastHex.toStrLo(mDigestBytes);
        return result;
    }
}
