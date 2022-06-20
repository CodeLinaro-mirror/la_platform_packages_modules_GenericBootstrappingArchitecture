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

package com.android.gbaservice;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

public class GbaParamsImpl implements IGbaParams {
    private static final String TAG = LogTag.getTag(GbaParamsImpl.class);
    private final int mResponseCode;
    private String mBTid;
    private byte[] mKsNaf;
    private String mGbaKeyLifeTime;

    public GbaParamsImpl(GbaResult gbaResult) {
        NafSessKey nafSessKey = gbaResult.getNafSessKey();
        this.mResponseCode = gbaResult.getResponseCode();
        if (nafSessKey != null) {
            this.mBTid = nafSessKey.getBtid();
            this.mKsNaf = nafSessKey.getKey();
            this.mGbaKeyLifeTime = nafSessKey.getKeyLifeTime();
        }
    }

    public GbaParamsImpl(int responseCode, String bTid, byte[] ksNaf, String gbaKeyLifeTimer) {
        this.mResponseCode = responseCode;
        this.mBTid = bTid;
        this.mKsNaf = ksNaf;
        this.mGbaKeyLifeTime = gbaKeyLifeTimer;
    }

    public String getBTid() {
        GbaLog.i(TAG, "getBTid()");
        return mBTid;
    }

    public byte[] getKsNaf() {
        GbaLog.i(TAG, "getKey()");
        return mKsNaf;
    }

    public String getKeyLifeTime() {
        GbaLog.i(TAG, "getKeyLifeTime()");
        return mGbaKeyLifeTime;
    }

    public int getResponseCode() {
        return mResponseCode;
    }
}
