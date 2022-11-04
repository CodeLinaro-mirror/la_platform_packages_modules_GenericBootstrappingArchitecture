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

import com.android.gbaservice.bootstrapping.aka.DefaultMd5Calculator;
import com.android.gbaservice.bootstrapping.aka.IMd5Calculator;
import com.android.gbaservice.bootstrapping.aka.Md5Result;

import java.security.NoSuchAlgorithmException;
import java.util.Date;

/**
 * This class is used to create CNonce. It is then used to perform final HTTP request
 * for GBA Authentication
 */
@SuppressWarnings("JavaUtilDate")
public class CNonce {
    private final String mCnonceValue;

    private CNonce(String value) {
        this.mCnonceValue = value;
    }

    public String getValue() {
        return mCnonceValue;
    }

    /**
     * @return new instance of cnonce
     */
    public static CNonce create() throws NoSuchAlgorithmException {

        final String dataStr = "" + new Date().getTime();

        IMd5Calculator md5Calculator = new DefaultMd5Calculator();

        final Md5Result md5Result = md5Calculator.calculate(dataStr);

        final String hexVal = md5Result.getHexRepresentation();

        final CNonce cNonce = new CNonce(hexVal);
        return cNonce;
    }

    /**
     * @return new instance of cnonce
     */
    public static CNonce create(final String val) {
        final CNonce cNonce = new CNonce(val);
        return cNonce;
    }

    @Override
    public String toString() {
        return "CNonce [value=" + mCnonceValue + "]";
    }
}
