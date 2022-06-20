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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.android.gbaservice.util.FastHex;

import org.junit.Before;
import org.junit.Test;

public class ByteArrayWriterTest {
    private final byte[] mItem = FastHex.toBytes("6236627ed06cef960777a6e7fd78eb87");

    ByteArrayWriter mByteArrayWriter;

    @Before
    public void setup() {
        int length = 16;
        mByteArrayWriter = new ByteArrayWriter(length);
    }

    @Test
    public void testGetResult() {
        mByteArrayWriter.write(mItem);
        byte[] result = mByteArrayWriter.getResult();
        String itemString = "6236627ed06cef960777a6e7fd78eb87";
        assertEquals(itemString, FastHex.toStrLo(result));
    }

    @Test
    public void testWriteExceptionCaseForNull() {
        assertThrows(IllegalArgumentException.class, () -> mByteArrayWriter.write(null));
    }

    @Test
    public void testWriteExceptionCaseForBufferOverflow() {
        int wrongLength = 5;
        ByteArrayWriter byteArrayWriter = new ByteArrayWriter(wrongLength);
        assertThrows(IllegalStateException.class, () -> byteArrayWriter.write(mItem));
    }
}
