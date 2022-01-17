package com.android.gbaservice.kdf;

public class ByteArrayWriter {
    private final byte[] mBUFFER;

    private int mCurrPos = 0;

    /**
     * @param length - expected result sequence length
     */
    public ByteArrayWriter(final int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("The length must be greater than 0.");
        }
        this.mBUFFER = new byte[length];
    }

    /**
     * It writes current sequence to result
     *
     * @param item - current subsequence
     */
    public void write(final byte[] item) {
        if (item == null) {
            throw new IllegalArgumentException("The item must be not null.");
        }

        final int itemLen = item.length;

        if (mCurrPos + itemLen > mBUFFER.length) {
            throw new IllegalStateException("The buffer is overflowed.");
        }

        if (itemLen > 0) {
            System.arraycopy(item, 0, mBUFFER, mCurrPos, itemLen);
            mCurrPos += itemLen;
        }
    }

    /**
     * @return a sequence result
     */
    public byte[] getResult() {
        if (mCurrPos != mBUFFER.length) {
            throw new IllegalStateException("The result is not completed yet.");
        }
        return mBUFFER;
    }
}
