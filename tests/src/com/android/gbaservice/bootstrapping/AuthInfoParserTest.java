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
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;

public class AuthInfoParserTest {
    IAuthInfoHeaderParser mAuthInfoParser;

    @Before
    public void setUp() {
        mAuthInfoParser = new AuthInfoParser();
    }

    @Test
    public void testAuthInfoParse() {
        String authInfo =
                "rspauth=RSPATH, nextnonce=NEXTNONCE, qop=auth-int, cnonce=CNONCE, nc=00000001";
        AuthInfoHeader authInfoParser = mAuthInfoParser.parse(authInfo);
        assertNotNull(authInfoParser);
        assertEquals("RSPATH", authInfoParser.getRspauth());
        assertEquals("NEXTNONCE", authInfoParser.getNonce());
        assertEquals("auth-int", authInfoParser.getQop());
        assertEquals("CNONCE", authInfoParser.getCnonce());
        assertEquals("00000001", authInfoParser.getNonceCount());
    }

    @Test
    public void testAuthInfoParseWithNonce() {
        String authInfo = "rspauth=RSPATH, nonce=NONCE, qop=auth, cnonce=CNONCE, nc=00000001";
        AuthInfoHeader authInfoParser = mAuthInfoParser.parse(authInfo);
        assertNotNull(authInfoParser);
        assertEquals("RSPATH", authInfoParser.getRspauth());
        assertEquals("NONCE", authInfoParser.getNonce());
        assertEquals("auth", authInfoParser.getQop());
        assertEquals("CNONCE", authInfoParser.getCnonce());
        assertEquals("00000001", authInfoParser.getNonceCount());
    }

    @Test
    public void testAuthInfoParseWithNull() {
        AuthInfoHeader authInfoParser = mAuthInfoParser.parse(null);
        assertNull(authInfoParser);
    }
}
