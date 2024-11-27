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

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** It returns calculated MD5 byte array, if the GBA authentication uses MD5 algorithm */
public class AkaMd5CalculatorImpl implements IAkaMd5Calculator {
    private static final String ALGORITHM_MD5 = "MD5";
    private final MessageDigest mMessageDigest;

    public AkaMd5CalculatorImpl() throws NoSuchAlgorithmException {
        super();
        this.mMessageDigest = MessageDigest.getInstance(ALGORITHM_MD5);
    }

    @Override
    public AkaMd5Result calculate(final String dataStr) {
        return calculate(dataStr.getBytes());
    }

    @Override
    public AkaMd5Result calculate(final byte[] data) {

        mMessageDigest.reset();

        final byte[] digestRes = mMessageDigest.digest(data);

        return new AkaMd5Result(digestRes);
    }
}
