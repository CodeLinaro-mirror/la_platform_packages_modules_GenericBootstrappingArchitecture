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

package com.android.gbaservice.kdf;

import com.android.gbaservice.util.FastHex;

/**
 * Specifies parameters required to perform kdf calculation
 */
public abstract class KdfParam {
    protected final byte[] mContentInByte;

    protected final String mContentInHex;

    /**
     * @param content value for parameter
     */
    protected KdfParam(final byte[] content) {
        this.mContentInByte = content;
        this.mContentInHex = FastHex.toStrLo(content);
    }

    /**
     * @return length of content
     */
    public int getByteLength() {
        if (mContentInByte == null) {
            return 0;
        }
        return mContentInByte.length;
    }

    /**
     * @return content
     */
    public byte[] getByteContent() {
        return mContentInByte;
    }
}
