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

package com.android.gbaservice.bootstrapping.aka;

/**
 * It returns the UserName which is used while performing the GBA authentication
 */
public class Username {
    private boolean mTmpiBased;
    private String mValue;

    /**
     * @param impi IMPI
     */
    public Username(final String impi) {
        super();
        reInitImpi(impi);
    }

    /**
     * re-initialization from IMPI
     *
     * @param impi IMPI
     */
    public void reInitImpi(final String impi) {
        mTmpiBased = false;
        mValue = impi;
    }

    /**
     * @return value
     */
    public String getValue() {
        return mValue;
    }

    @Override
    public String toString() {
        return "Username [tmpiBased=" + mTmpiBased + ", value=" + mValue + "]";
    }
}
