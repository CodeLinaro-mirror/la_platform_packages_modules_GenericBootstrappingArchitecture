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

public class Auts {
    private static final String TAG = LogTag.getTag(Auts.class);
    private final byte[] mAUTS_BYTES;
    private final String mAUTS_BASE64;

    public Auts(byte[] autsBin) {
        this.mAUTS_BYTES = autsBin;
        byte[] encoded = Base64.encode(mAUTS_BYTES, Base64.NO_WRAP);

        mAUTS_BASE64 = new String(encoded);

        GbaLog.i(TAG, "autsBase64=" + mAUTS_BASE64);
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
