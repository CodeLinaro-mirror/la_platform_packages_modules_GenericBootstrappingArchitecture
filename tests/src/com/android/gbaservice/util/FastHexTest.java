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

package com.android.gbaservice.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FastHexTest {
    private final byte[] mTestDataByte = "Authentication".getBytes();

    private final String mTestDataString = "41757468656e7469636174696f6e";

    @Test
    public void testToStrUp() {
        String toStrUp = FastHex.toStrUp(mTestDataByte);
        assertEquals(mTestDataString, toStrUp);
    }

    @Test
    public void testToStrLo() {
        String toStrLo = FastHex.toStrLo(mTestDataByte);
        assertEquals(mTestDataString, toStrLo);
    }

    @Test
    public void testMethodToBytes() {
        byte[] toBytes = FastHex.toBytes(mTestDataString);
        assertEquals("Authentication", new String(toBytes));
    }
}
