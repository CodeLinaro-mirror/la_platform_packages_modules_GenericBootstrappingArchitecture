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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.android.gbaservice.util.FastHex;

import org.junit.Before;
import org.junit.Test;

public class AkaMd5ResultTest {
    private static final String DUMMY_STRING = "6ed1bfdde22b442ce490003fff3f6ad4";

    private final byte[] mDigestBytes = FastHex.toBytes(DUMMY_STRING);

    private AkaMd5Result mAkaMd5Result;

    @Before
    public void setUp() {
        mAkaMd5Result = new AkaMd5Result(mDigestBytes);
    }

    @Test
    public void testGetBytesRepresentation() {
        assertEquals(mDigestBytes, mAkaMd5Result.getBytesRepresentation());
    }

    @Test
    public void testGetHexRepresentation() {
        assertEquals(DUMMY_STRING, mAkaMd5Result.getHexRepresentation());
    }

    @Test
    public void testAkaMd5ResultNullException() {
        assertThrows(IllegalArgumentException.class, () -> new AkaMd5Result(null));
    }

    @Test
    public void testAkaMd5ResultException() {
        String invalidString = "Authentication";
        byte[] digestBytesException = FastHex.toBytes(invalidString);
        assertThrows(IllegalArgumentException.class, () -> new AkaMd5Result(digestBytesException));
    }
}
