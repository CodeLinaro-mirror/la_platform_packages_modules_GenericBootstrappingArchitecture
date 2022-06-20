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

package com.android.gbaservice.bootstrapping;

import android.util.Base64;

import com.android.gbaservice.bootstrapping.wrappers.Nonce;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

public class DefaultNonceCoder implements INonceCoder {
    private static final String TAG = LogTag.getTag(DefaultNonceCoder.class);
    private static final int RAND_LEN = 16;
    private static final int AUTN_LEN = 16;
    private static final int BASE64_CODING_FLAGS = Base64.DEFAULT;

    /*
     * It decodes nonce from string
     */
    public Nonce decodeNonceString(final String nonceStr) {
        if (nonceStr == null || nonceStr.length() == 0) {
            throw new IllegalArgumentException("nonceStr must be not empty.");
        }

        GbaLog.d(TAG, "decodeNonceString()#started   nonceStr= " + nonceStr);
        GbaLog.d(TAG, "decodeNonceString()#started   nonceStr-length " + nonceStr.length());

        final byte[] decodedData = Base64.decode(nonceStr, BASE64_CODING_FLAGS);

        // displaying nonce by making it as string
        String decNonce = new String(decodedData);
        GbaLog.d(TAG, "Base64 decoded nonce length :<" + decodedData.length + ">");
        GbaLog.d(TAG, "Base64 decoded nonce in string-length: " + decNonce.length());

        if (decodedData.length < RAND_LEN + AUTN_LEN) {
            throw new IllegalStateException(
                    "The length of decoded content is less than required.");
        }

        final byte[] rand = new byte[RAND_LEN];
        final byte[] autn = new byte[AUTN_LEN];

        System.arraycopy(decodedData, 0, rand, 0, RAND_LEN);
        System.arraycopy(decodedData, RAND_LEN, autn, 0, AUTN_LEN);

        byte[] serverSpecificData = null;
        int serverSpecificDataLen = decodedData.length - (RAND_LEN + AUTN_LEN);

        // displaying rand by making it as string
        String decRand = new String(rand);
        GbaLog.d(TAG, "Base64 decoded rand length " + rand.length);
        GbaLog.d(TAG, "Base64 decoded rand in string-length " + decRand.length());

        // displaying autn by making it as string
        String decAutn = new String(autn);
        GbaLog.d(TAG, "Base64 decoded autn length " + autn.length);
        GbaLog.d(TAG, "Base64 decoded autn in string-length " + decAutn.length());

        if (serverSpecificDataLen > 0) {
            serverSpecificData = new byte[serverSpecificDataLen];
            System.arraycopy(decodedData, RAND_LEN + AUTN_LEN, serverSpecificData, 0,
                    serverSpecificDataLen);
        }

        Nonce nonce = new Nonce(rand, autn, serverSpecificData, nonceStr);
        GbaLog.d(TAG, "decodeNonceString()#finished   nonce=" + nonce);
        return nonce;
    }
}
