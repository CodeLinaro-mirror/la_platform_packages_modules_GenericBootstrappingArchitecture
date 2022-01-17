package com.android.gbaservice.kdf;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class HmacSha256Calculator {
    private static final String TAG = LogTag.getTag(HmacSha256Calculator.class);

    private static final String ALGORITHM_HMAC_SHA_256 = "HmacSHA256";

    private final byte[] mParamKeyInByte;

    private final byte[] mParamS;

    /**
     * @param paramKey - Ks KDF parameter
     * @param paramS - S KDF parameter
     */
    public HmacSha256Calculator(final byte[] paramKey, final byte[] paramS) {
        this.mParamKeyInByte = paramKey;
        this.mParamS = paramS;
    }

    /*
     * It calculates HMAC-SHA-256(Key, S)
     */
    public byte[] calculate() {

        if (mParamKeyInByte == null || mParamKeyInByte.length == 0) {
            throw new IllegalStateException("paramKey must be initialized");
        }
        if (mParamS == null || mParamS.length == 0) {
            throw new IllegalStateException("paramS must be initialized");
        }

        Mac mac = null;

        try {
            mac = Mac.getInstance(ALGORITHM_HMAC_SHA_256);
        } catch (NoSuchAlgorithmException e) {
            GbaLog.e(TAG, e.getMessage(), e);
        }

        if (mac == null) {
            return null;
        }

        try {
            mac.init(new SecretKeySpec(mParamKeyInByte, mac.getAlgorithm()));
        } catch (InvalidKeyException e) {
            GbaLog.e(TAG, e.getMessage(), e);
        }

        mac.update(mParamS);

        final byte[] res = mac.doFinal();
        return res;
    }
}
