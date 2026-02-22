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

/**
 * This class is used to return the GBA result containing Naf Session Key and Response code.
 */
public class GbaResult {
    private NafSessKey mNafSessKey = null;
    private final int mResponseCode;

    public GbaResult(NafSessKey key, int responseCode) {
        mNafSessKey = key;
        mResponseCode = responseCode;
    }

    public NafSessKey getNafSessKey() {
        return mNafSessKey;
    }

    public int getResponseCode() {
        return mResponseCode;
    }
}
