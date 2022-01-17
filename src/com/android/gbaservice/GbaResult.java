package com.android.gbaservice;

public class GbaResult {
    private NafSessKey mNafSessKey = null;
    private int mResponseCode;

    public GbaResult() {
        super();
    }

    public GbaResult(NafSessKey key, int responseCode) {
        super();
        mNafSessKey = key;
        mResponseCode = responseCode;
    }

    public void setNafSessKey(NafSessKey key) {
        mNafSessKey = key;
    }

    public NafSessKey getNafSessKey() {
        return mNafSessKey;
    }

    public void setResponseCode(int responseCode) {
        mResponseCode = responseCode;
    }

    public int getResponseCode() {
        return mResponseCode;
    }
}
