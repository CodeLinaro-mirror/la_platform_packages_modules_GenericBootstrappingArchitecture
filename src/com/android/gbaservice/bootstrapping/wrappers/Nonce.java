package com.android.gbaservice.bootstrapping.wrappers;

import java.util.Arrays;

public class Nonce {
    private final byte[] mRAND;

    private final byte[] mAUTN;

    private final byte[] mSERVER_SPECIFIC_DATA;

    private final String mNONCE_STRING_VAL;

    /**
     * @param rand - RAND from nonce
     * @param autn - AUTN from nonce
     * @param serverSpecificData - specific data from nonce
     * @param valueStr - original nonce as string
     */
    public Nonce(final byte[] rand, final byte[] autn, final byte[] serverSpecificData,
            final String valueStr) {
        super();
        if (rand == null) {
            throw new IllegalArgumentException("rand must be not null.");
        }
        if (autn == null) {
            throw new IllegalArgumentException("autn must be not null.");
        }
        this.mRAND = rand;
        this.mAUTN = autn;
        this.mSERVER_SPECIFIC_DATA = serverSpecificData;
        this.mNONCE_STRING_VAL = valueStr;
    }

    /**
     * @return RAND
     */
    public byte[] getRand() {
        return mRAND;
    }

    /**
     * @return AUTN
     */
    public byte[] getAutn() {
        return mAUTN;
    }

    /**
     * @return specific data
     */
    public byte[] getServerSpecificData() {
        return mSERVER_SPECIFIC_DATA;
    }

    /**
     * @return original string
     */
    public String getValueStr() {
        return mNONCE_STRING_VAL;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Arrays.hashCode(mAUTN);
        result = prime * result + Arrays.hashCode(mRAND);
        result = prime * result + Arrays.hashCode(mSERVER_SPECIFIC_DATA);
        result = prime * result + ((mNONCE_STRING_VAL == null) ? 0 : mNONCE_STRING_VAL.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Nonce other = (Nonce) obj;
        if (!Arrays.equals(mAUTN, other.mAUTN)) {
            return false;
        }
        if (!Arrays.equals(mRAND, other.mRAND)) {
            return false;
        }
        if (!Arrays.equals(mSERVER_SPECIFIC_DATA, other.mSERVER_SPECIFIC_DATA)) {
            return false;
        }
        if (mNONCE_STRING_VAL == null) {
            if (other.mNONCE_STRING_VAL != null) {
                return false;
            }
        } else if (!mNONCE_STRING_VAL.equals(other.mNONCE_STRING_VAL)) {
            return false;
        }
        return true;
    }

    /**
     * @param b
     * @return
     */
    public static String byteArrayToHexString(byte[] b) {
        if (b == null) {
            return "";
        }
        StringBuffer sb = new StringBuffer(b.length * 2);
        for (int i = 0; i < b.length; i++) {
            int v = b[i] & 0xff;
            if (v < 16) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(v));
        }
        return sb.toString().toUpperCase();
    }

    @Override
    public String toString() {
        return "Nonce [rand=" + byteArrayToHexString(mRAND)
                + ", autn=" + byteArrayToHexString(mAUTN)
                + ", serverSpecificData=" + byteArrayToHexString(mSERVER_SPECIFIC_DATA)
                + ", valueStr=" + mNONCE_STRING_VAL + "]";
    }
}
