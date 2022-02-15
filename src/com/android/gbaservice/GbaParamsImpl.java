package com.android.gbaservice;

import android.os.RemoteException;
import android.util.Log;

import com.android.gbaservice.GbaResult;
import com.android.gbaservice.NafSessKey;
import com.android.gbaservice.util.LogTag;

public class GbaParamsImpl implements IGbaParams {
    //private static final String TAG = LogTag.getTag(IGbaParamsImpl.class);
    private static final String TAG = "GBAService";
    private int mResponseCode;
    private String mBTid;
    private byte[] mKsNaf;
    private String mGbaKeyLifeTime;

    public GbaParamsImpl(GbaResult gbaResult) {
        NafSessKey nafSessKey = gbaResult.getNafSessKey();
        this.mResponseCode = gbaResult.getResponseCode();
        if (nafSessKey != null) {
            this.mBTid = nafSessKey.getBtid();
            this.mKsNaf = nafSessKey.getKey();
            this.mGbaKeyLifeTime = nafSessKey.getKeylifetime();
        }
    }

    public GbaParamsImpl(int responseCode, String bTid, byte[] ksNaf, String gbaKeyLifeTimer) {
        this.mResponseCode = responseCode;
        this.mBTid = bTid;
        this.mKsNaf = ksNaf;
        this.mGbaKeyLifeTime = gbaKeyLifeTimer;
    }

    public String getBTid() {
        Log.i(TAG, "getBTid()");
        return mBTid;
    }

    public byte[] getKsNaf() {
        Log.i(TAG, "getKey()");
        return mKsNaf;
    }

    public String getKeyLifeTime() {
        Log.i(TAG, "getKeylifetime()");
        return mGbaKeyLifeTime;
    }

    public int getResponseCode() {
        return mResponseCode;
    }
}
