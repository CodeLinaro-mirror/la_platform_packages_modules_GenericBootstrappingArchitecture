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
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class AuthInfoParserTest {

    String mAuthInfoLine = "rspauth=RSPATH, qop=auth-int, cnonce=CNONCE, nc=00000001";

    IAuthInfoHeaderParser mAuthInfoParser;

    @Before
    public void setUp() {
        mAuthInfoParser = new AuthInfoParser();
    }

    @Test
    public void testAuthInfoParse() {
        AuthInfoHeader authInfoParser = mAuthInfoParser.parse(mAuthInfoLine);
        assertNotNull(authInfoParser);
        assertTrue(authInfoParser instanceof AuthInfoHeader);
        assertEquals("RSPATH", authInfoParser.getRspauth());
        assertEquals("auth-int", authInfoParser.getQop());
        assertEquals("CNONCE", authInfoParser.getCnonce());
        assertEquals("00000001", authInfoParser.getNonceCount());
    }

    @Test
    public void testAuthInfoParseWithNull() {
        AuthInfoHeader authInfoParser = mAuthInfoParser.parse(null);
        assertNull(authInfoParser);
    }
}
