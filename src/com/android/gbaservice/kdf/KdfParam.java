package com.android.gbaservice.kdf;

import com.android.gbaservice.util.FastHex;

public abstract class KdfParam {
    protected final byte[] mContentInByte;

    protected final String mContentInHex;

    /**
     * @param content - value for parameter
     */
    protected KdfParam(final byte[] content) {
        this.mContentInByte = content;
        this.mContentInHex = FastHex.toStrLo(content);
    }

    /**
     * @return length of content
     */
    public int getByteLength() {
        if (mContentInByte == null) {
            return 0;
        }
        return mContentInByte.length;
    }

    /**
     * @return content
     */
    public byte[] getByteContent() {
        return mContentInByte;
    }

    /**
     * @return hexadecimal representation
     */
    public String getByteContentHex() {
        return mContentInHex;
    }
}
