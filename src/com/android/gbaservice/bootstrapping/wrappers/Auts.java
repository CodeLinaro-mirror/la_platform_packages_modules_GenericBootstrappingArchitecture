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

import android.util.Base64;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

/**
 * This class provides Base64 encoded value for Auts. It is then used to perform final HTTP request
 * for GBA Authentication
 */
public class Auts {
    private static final String TAG = LogTag.getTag(Auts.class);
    private final byte[] mAutsBytes;
    private final String mAutsBase64;

    public Auts(byte[] autsBin) {
        this.mAutsBytes = autsBin;
        byte[] encoded = Base64.encode(mAutsBytes, Base64.NO_WRAP);

        mAutsBase64 = new String(encoded);

        GbaLog.i(TAG, "autsBase64=" + mAutsBase64);
    }

    public byte[] getAutsBin() {
        return mAutsBytes;
    }

    /**
     * @return auts as base64
     */
    public String getAutsHeaderParameterBase64() {
        return mAutsBase64;
    }
}
