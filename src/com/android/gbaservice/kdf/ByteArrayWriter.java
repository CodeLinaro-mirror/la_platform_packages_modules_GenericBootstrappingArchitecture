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

/**
 * This class is used to write the current byte array to the specified bytes
 */
public class ByteArrayWriter {
    private final byte[] mBUFFER;
    private int mCurrPos = 0;

    /**
     * @param length - expected result sequence length
     */
    public ByteArrayWriter(final int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("The length must be greater than 0.");
        }
        this.mBUFFER = new byte[length];
    }

    /**
     * It writes current sequence to result
     *
     * @param item - current subsequence
     */
    public void write(final byte[] item) {
        if (item == null) {
            throw new IllegalArgumentException("The item must be not null.");
        }

        final int itemLen = item.length;

        if (mCurrPos + itemLen > mBUFFER.length) {
            throw new IllegalStateException("The buffer is overflowed.");
        }

        if (itemLen > 0) {
            System.arraycopy(item, 0, mBUFFER, mCurrPos, itemLen);
            mCurrPos += itemLen;
        }
    }

    /**
     * @return a sequence result
     */
    public byte[] getResult() {
        if (mCurrPos != mBUFFER.length) {
            throw new IllegalStateException("The result is not completed yet.");
        }
        return mBUFFER;
    }
}
