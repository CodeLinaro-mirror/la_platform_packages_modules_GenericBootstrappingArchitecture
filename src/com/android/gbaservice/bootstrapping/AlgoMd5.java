package com.android.gbaservice.bootstrapping;

public enum AlgoMd5 {
    MD5("MD5"),
    MD5Sess("MD5Sess"),
    AKAv1_MD5("AKAv1-MD5");

    private final String mStrVal;

    AlgoMd5(final String strValue) {
        this.mStrVal = strValue;
    }

    public String stringValue() {
        return mStrVal;
    }

    @Override
    public String toString() {
        return "Algorithm{" + "strValue='" + mStrVal + '\'' + '}';
    }
}
