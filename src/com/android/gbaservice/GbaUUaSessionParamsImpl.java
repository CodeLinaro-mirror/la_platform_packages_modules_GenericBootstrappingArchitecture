package com.android.gbaservice;

import android.os.RemoteException;
import android.util.Log;

import com.android.gbaservice.GbaResult;
import com.android.gbaservice.NafSessKey;

public class GbaUUaSessionParamsImpl implements IGbaUUaSessionParams  {

    private static final String TAG = "IGbaUUaSessionParamsImpl";
    private NafSessKey nafSessKey;
    private int mResponseCode;

    public GbaUUaSessionParamsImpl(GbaResult gbaResult) {
        this.nafSessKey = gbaResult.getNafSessKey();
        this.mResponseCode = gbaResult.getResponseCode();
    }

    public String getBTid() {
        Log.i(TAG, "getBTid()");
        return nafSessKey.getBtid();
    }

    public byte[] getKsExtNaf() {
        Log.i(TAG, "getKey()");
        return nafSessKey.getKey();
    }

    public String getKeyLifeTime() {
        Log.i(TAG, "getKeylifetime()");
        return nafSessKey.getKeylifetime();
    }

    public int getResponseCode() {
        return mResponseCode;
    }
}
