package com.android.gbaservice.kdf;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.io.UnsupportedEncodingException;

public class KdfParamUtf8Encoder {
    private final static String TAG = LogTag.getTag(KdfParamUtf8Encoder.class);

    private final static String sUTF8 = "UTF-8";

    public byte[] getUtf8Bytes(String str) {

        byte[] utf8Bytes = null;
        try {
            utf8Bytes = str.getBytes(sUTF8);
        } catch (UnsupportedEncodingException e) {
            GbaLog.e(TAG, e.getMessage(), e);
            throw new IllegalStateException(e);
        }

        return utf8Bytes;
    }
}
