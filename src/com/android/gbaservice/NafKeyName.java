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

public enum NafKeyName {
    KS_NAF("Ks_NAF"),
    KS_EXT_NAF("Ks_ext_NAF");

    private final String mKeyName;

    /**
     * @param keyName - key type name
     */
    private NafKeyName(final String keyName) {
        this.mKeyName = keyName;
    }

    /**
     * @return key type name
     */
    public String getKeyName() {
        return mKeyName;
    }

    @Override
    public String toString() {
        return getKeyName();
    }
}
