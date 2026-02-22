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

import com.android.gbaservice.bootstrapping.DefaultNcGenerator;
import com.android.gbaservice.bootstrapping.INcGenerator;

/**
 * This class is used to create Nc. It is then used to perform final HTTP request
 * for GBA Authentication
 */
public class Nc {
    private final String mNcValue;

    private Nc(String value) {
        this.mNcValue = value;
    }

    public String getValue() {
        return mNcValue;
    }

    /**
     * @return new instance of nc
     */
    public static Nc create(final String val) {
        final Nc nextNc = new Nc(val);
        return nextNc;
    }

    /**
     * @return new instance of nc
     */
    public static Nc createNext() {
        final INcGenerator ncGenerator = new DefaultNcGenerator();

        final String nCvalue = ncGenerator.getNextNc();

        final Nc nextNc = new Nc(nCvalue);
        return nextNc;
    }

    @Override
    public String toString() {
        return "Nc [value=" + mNcValue + "]";
    }
}
