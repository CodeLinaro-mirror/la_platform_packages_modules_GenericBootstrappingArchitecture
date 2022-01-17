package com.android.gbaservice.bootstrapping.wrappers;

import android.util.Log;
import android.util.Base64;

import com.android.gbaservice.util.LogTag;

public class Auts {
    private final static String TAG = LogTag.getTag(Auts.class);

    private final byte[] mAUTS_BYTES;

    private final String mAUTS_BASE64;

    public Auts(byte[] autsBin) {
        super();
        this.mAUTS_BYTES = autsBin;
        byte[] encoded = Base64.encode(mAUTS_BYTES, Base64.NO_WRAP);

        mAUTS_BASE64 = new String(encoded);

        Log.i(TAG, "autsBase64=" + mAUTS_BASE64);
    }

    public byte[] getAutsBin() {
        return mAUTS_BYTES;
    }

    /**
     * @return auts as base64
     */
    public String getAutsHeaderParameterBase64() {
        return mAUTS_BASE64;
    }
}
