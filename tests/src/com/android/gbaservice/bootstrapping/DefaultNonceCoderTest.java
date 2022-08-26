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

package com.android.gbaservice.bootstrapping;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

import com.android.gbaservice.bootstrapping.wrappers.Nonce;

import org.junit.Before;
import org.junit.Test;

public class DefaultNonceCoderTest {

    INonceCoder mDefaultNonceCoder;

    @Before
    public void setUp() {
        mDefaultNonceCoder = new DefaultNonceCoder();
    }

    @Test
    public void testDecodeNonceString() {
        String nonceStr = "OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=";
        Nonce nonce = mDefaultNonceCoder.decodeNonceString(nonceStr);
        assertNotNull(nonce);
        assertEquals("3856F5822A901AD0C3758C13B4D6E718",
                Nonce.byteArrayToHexString(nonce.getRand()));
        assertEquals("395CC49B6A7A0000764D8343346B5EA0",
                Nonce.byteArrayToHexString(nonce.getAutn()));
        assertEquals("", Nonce.byteArrayToHexString(nonce.getServerSpecificData()));
        assertEquals(nonceStr, nonce.getValueStr());
    }

    @Test
    public void testDecodeNonceStringThrowsException() {
        String invalidStr = "StringToThrowException";
        assertThrows(IllegalStateException.class,
                () -> mDefaultNonceCoder.decodeNonceString(invalidStr));
    }

    @Test
    public void testDecodeNonceStringExceptionForNull() {
        assertThrows(IllegalArgumentException.class,
                () -> mDefaultNonceCoder.decodeNonceString(null));
    }
}
