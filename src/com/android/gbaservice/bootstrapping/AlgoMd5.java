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

public enum AlgoMd5 {
    MD5("MD5"),
    MD5Sess("MD5Sess"),
    AKAv1_MD5("AKAv1-MD5");

    private final String mStrVal;

    AlgoMd5(final String strValue) {
        this.mStrVal = strValue;
    }

    /**
     * @return String value for Algorithm
     */
    public String stringValue() {
        return mStrVal;
    }

    @Override
    public String toString() {
        return "Algorithm{" + "strValue='" + mStrVal + '\'' + '}';
    }
}
