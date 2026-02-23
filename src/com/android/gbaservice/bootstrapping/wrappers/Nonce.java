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

package com.android.gbaservice.bootstrapping.wrappers;

import java.util.Locale;

/**
 * This class is used to create Nonce. It is then used to perform final HTTP request
 * for GBA Authentication
 */
public class Nonce {
    private final byte[] mRAND;
    private final byte[] mAUTN;
    private final byte[] mServerSpecificData;
    private final String mNonceStringValue;

    /**
     * @param rand RAND from nonce
     * @param autn AUTN from nonce
     * @param serverSpecificData specific data from nonce
     * @param valueStr original nonce as string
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
        this.mServerSpecificData = serverSpecificData;
        this.mNonceStringValue = valueStr;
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
        return mServerSpecificData;
    }

    /**
     * @return original string
     */
    public String getValueStr() {
        return mNonceStringValue;
    }

    /**
     *
     */
    public static String byteArrayToHexString(byte[] b) {
        if (b == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte value : b) {
            int v = value & 0xff;
            if (v < 16) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(v));
        }
        return sb.toString().toUpperCase(Locale.US);
    }

    @Override
    public String toString() {
        return "Nonce [rand=" + byteArrayToHexString(mRAND)
                + ", autn=" + byteArrayToHexString(mAUTN)
                + ", serverSpecificData=" + byteArrayToHexString(mServerSpecificData)
                + ", valueStr=" + mNonceStringValue + "]";
    }
}
