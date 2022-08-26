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

public class Nonce {
    private final byte[] mRAND;
    private final byte[] mAUTN;
    private final byte[] mSERVER_SPECIFIC_DATA;
    private final String mNONCE_STRING_VAL;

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
        this.mSERVER_SPECIFIC_DATA = serverSpecificData;
        this.mNONCE_STRING_VAL = valueStr;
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
        return mSERVER_SPECIFIC_DATA;
    }

    /**
     * @return original string
     */
    public String getValueStr() {
        return mNONCE_STRING_VAL;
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
        return sb.toString().toUpperCase();
    }

    @Override
    public String toString() {
        return "Nonce [rand=" + byteArrayToHexString(mRAND)
                + ", autn=" + byteArrayToHexString(mAUTN)
                + ", serverSpecificData=" + byteArrayToHexString(mSERVER_SPECIFIC_DATA)
                + ", valueStr=" + mNONCE_STRING_VAL + "]";
    }
}
