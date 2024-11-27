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

import com.android.gbaservice.util.FastHex;

/** This class is used to calculate the MD5 result based on the input provided */
public class AkaMd5Result {
    private static final int DEFAULT_DIGEST_LEN = 16;
    private final byte[] mDigestBytes;

    /**
     * @param digestBytes digest as bytes
     */
    public AkaMd5Result(byte[] digestBytes) {
        super();
        if (digestBytes == null || digestBytes.length != DEFAULT_DIGEST_LEN) {
            throw new IllegalArgumentException("Something wrong with digestBytes.");
        }
        this.mDigestBytes = digestBytes;
    }

    /**
     * @return bytes representation of digest
     */
    public byte[] getBytesRepresentation() {
        return mDigestBytes;
    }

    /**
     * @return hexadecimal representation of digest
     */
    public String getHexRepresentation() {
        final String result = FastHex.toStrLo(mDigestBytes);
        return result;
    }
}
