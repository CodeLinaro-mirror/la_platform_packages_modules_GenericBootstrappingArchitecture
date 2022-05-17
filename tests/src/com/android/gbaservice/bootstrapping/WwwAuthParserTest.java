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

public class WwwAuthParserTest {

    IWwwAuthHeaderParser mWwwAuthParser;

    @Before
    public void setUp() {
        mWwwAuthParser = new WwwAuthParser();
    }

    @Test
    public void testWwwAuthParser() {
        String wwwAuthInfo =
                "Digest realm=\"bsf.ims.mnc861.mcc405.pub.3gppnetwork.org\","
                    + "nonce=\"OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=\","
                    + " algorithm=AKAv1-MD5, qop=\"auth-int\", opaque=\"OFb1giqQGtDDdYwTtNbnGA==";
        WwwAuthHeader wwwAuthParser = mWwwAuthParser.parse(wwwAuthInfo);
        assertNotNull(wwwAuthParser);
        assertTrue(wwwAuthParser instanceof WwwAuthHeader);
        assertEquals("bsf.ims.mnc861.mcc405.pub.3gppnetwork.org", wwwAuthParser.getRealm());
        assertEquals("OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=", wwwAuthParser.getNonce());
        assertEquals("AKAv1-MD5", wwwAuthParser.getAlgorithm());
        assertEquals("auth-int", wwwAuthParser.getQop());
        assertEquals("OFb1giqQGtDDdYwTtNbnGA==", wwwAuthParser.getOpaque());
    }

    @Test
    public void testWwwAuthParserWithNull() {
        WwwAuthHeader wwwAuthParser = mWwwAuthParser.parse(null);
        assertNull(wwwAuthParser);
    }

    @Test
    public void testWwwAuthParserWithUnsupportedQop() {
        String wwwAuthInfo =
                "Digest"
                        + " realm=\"bsf.ims.mnc861.mcc405.pub.3gppnetwork.org\","
                        + "nonce=\"OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=\","
                        + " algorithm=AKAv1-MD5, qop=\"\", opaque=\"OFb1giqQGtDDdYwTtNbnGA==";
        WwwAuthHeader wwwAuthParser = mWwwAuthParser.parse(wwwAuthInfo);
        assertNotNull(wwwAuthParser);
        assertTrue(wwwAuthParser instanceof WwwAuthHeader);
        assertEquals("bsf.ims.mnc861.mcc405.pub.3gppnetwork.org", wwwAuthParser.getRealm());
        assertEquals("OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=", wwwAuthParser.getNonce());
        assertEquals("AKAv1-MD5", wwwAuthParser.getAlgorithm());
        assertEquals(null, wwwAuthParser.getQop());
        assertEquals("OFb1giqQGtDDdYwTtNbnGA==", wwwAuthParser.getOpaque());
    }

    @Test
    public void testWwwAuthParserWithAlgoMd5() {
        String wwwAuthInfo =
                "Digest realm=\"bsf.ims.mnc861.mcc405.pub.3gppnetwork.org\","
                        + "nonce=\"OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=\", algorithm=MD5,"
                        + " qop=\"auth-int\", opaque=\"OFb1giqQGtDDdYwTtNbnGA==";
        WwwAuthHeader wwwAuthParser = mWwwAuthParser.parse(wwwAuthInfo);
        assertNotNull(wwwAuthParser);
        assertTrue(wwwAuthParser instanceof WwwAuthHeader);
        assertEquals("bsf.ims.mnc861.mcc405.pub.3gppnetwork.org", wwwAuthParser.getRealm());
        assertEquals("OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=", wwwAuthParser.getNonce());
        assertEquals("MD5", wwwAuthParser.getAlgorithm());
        assertEquals("auth-int", wwwAuthParser.getQop());
        assertEquals("OFb1giqQGtDDdYwTtNbnGA==", wwwAuthParser.getOpaque());
    }

    @Test
    public void testWwwAuthParserWithAlgoMd5Sess() {
        String wwwAuthInfo =
                "Digest"
                        + " realm=\"bsf.ims.mnc861.mcc405.pub.3gppnetwork.org\","
                        + "nonce=\"OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=\","
                        + " algorithm=MD5Sess, qop=\"auth-int\", opaque=\"OFb1giqQGtDDdYwTtNbnGA==";
        WwwAuthHeader wwwAuthParser = mWwwAuthParser.parse(wwwAuthInfo);
        assertNotNull(wwwAuthParser);
        assertTrue(wwwAuthParser instanceof WwwAuthHeader);
        assertEquals("bsf.ims.mnc861.mcc405.pub.3gppnetwork.org", wwwAuthParser.getRealm());
        assertEquals("OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=", wwwAuthParser.getNonce());
        assertEquals("MD5Sess", wwwAuthParser.getAlgorithm());
        assertEquals("auth-int", wwwAuthParser.getQop());
        assertEquals("OFb1giqQGtDDdYwTtNbnGA==", wwwAuthParser.getOpaque());
    }
}
