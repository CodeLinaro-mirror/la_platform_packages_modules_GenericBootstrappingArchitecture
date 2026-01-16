/*
 * Copyright (C) 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.gbaservice.kdf;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * It returns byte array as per HMAC-SHA-256(Key, S) algorithm for the keys provided
 */
public class HmacSha256Calculator {
    private static final String TAG = LogTag.getTag(HmacSha256Calculator.class);
    private static final String ALGORITHM_HMAC_SHA_256 = "HmacSHA256";
    private final byte[] mParamKeyInByte;
    private final byte[] mParamS;

    /**
     * @param paramKey - Ks KDF parameter
     * @param paramS   - S KDF parameter
     */
    public HmacSha256Calculator(final byte[] paramKey, final byte[] paramS) {
        this.mParamKeyInByte = paramKey;
        this.mParamS = paramS;
    }

    /**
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
